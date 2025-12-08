package com.example.backend.test_service;

import com.example.backend.model.announcement.Announcement;
import com.example.backend.model.attachment.Attachment;
import com.example.backend.model.user.User;
import com.example.backend.repository.AnnouncementRepository;
import com.example.backend.repository.AttachmentRepository;
import com.example.backend.repository.UserRepository;
import com.example.backend.service.AnnouncementService;
import com.example.backend.websocket.AnnouncementSocket;
import jakarta.websocket.RemoteEndpoint;
import jakarta.websocket.Session;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class AnnouncementServiceTest {

    @Mock
    private AnnouncementRepository announcementRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private AttachmentRepository attachmentRepository;

    @InjectMocks
    private AnnouncementService announcementService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        // reset websocket tracking between tests
        AnnouncementSocket.houseSessions.clear();
    }

    // ---------- createAndBroadcastAnnouncement (no attachments, no sessions) ----------

    @Test
    void createAndBroadcastAnnouncement_noAttachments_noSessions() throws Exception {
        Long houseId = 1L;
        Long userId = 10L;

        User sender = new User();
        sender.setId(userId);
        sender.setName("Alice");

        when(userRepository.findById(userId)).thenReturn(Optional.of(sender));
        when(announcementRepository.save(any(Announcement.class)))
                .thenAnswer(inv -> {
                    Announcement a = inv.getArgument(0);
                    a.setId(99L);
                    return a;
                });

        Announcement result = announcementService.createAndBroadcastAnnouncement(
                "Hello world", houseId, userId, null
        );

        assertNotNull(result);
        assertEquals(99L, result.getId());
        assertEquals("Hello world", result.getMessage());
        assertEquals(houseId, result.getHouseId());
        assertEquals(sender, result.getSender());
        assertNotNull(result.getTimestamp());

        // no attachments
        assertNull(result.getAttachments());

        verify(userRepository).findById(userId);
        verify(announcementRepository).save(any(Announcement.class));
        verify(attachmentRepository, never()).findAllById(anyList());
        // No sessions => no exception thrown by broadcast
    }

    // ---------- createAndBroadcastAnnouncement (attachments + working session) ----------

    @Test
    void createAndBroadcastAnnouncement_withAttachments_andOpenSession_broadcasts() throws Exception {
        Long houseId = 2L;
        Long userId = 20L;
        List<Long> attachmentIds = Arrays.asList(5L, 6L);

        User sender = new User();
        sender.setId(userId);
        sender.setName("Bob");

        Attachment att1 = new Attachment();
        att1.setId(5L);
        att1.setFileName("a.pdf");
        att1.setFileType("application/pdf");

        Attachment att2 = new Attachment();
        att2.setId(6L);
        att2.setFileName("b.png");
        att2.setFileType("image/png");

        when(userRepository.findById(userId)).thenReturn(Optional.of(sender));
        when(attachmentRepository.findAllById(attachmentIds))
                .thenReturn(Arrays.asList(att1, att2));
        when(announcementRepository.save(any(Announcement.class)))
                .thenAnswer(inv -> {
                    Announcement a = inv.getArgument(0);
                    a.setId(100L);
                    return a;
                });

        // Prepare a mock websocket session for this house
        Session session = mock(Session.class);
        RemoteEndpoint.Basic basic = mock(RemoteEndpoint.Basic.class);
        when(session.isOpen()).thenReturn(true);
        when(session.getBasicRemote()).thenReturn(basic);

        Set<Session> sessions = new HashSet<>();
        sessions.add(session);
        AnnouncementSocket.houseSessions.put(String.valueOf(houseId), sessions);

        Announcement result = announcementService.createAndBroadcastAnnouncement(
                "Important update", houseId, userId, attachmentIds
        );

        // Check fields
        assertEquals(100L, result.getId());
        assertEquals("Important update", result.getMessage());
        assertEquals(houseId, result.getHouseId());
        assertEquals(sender, result.getSender());
        assertNotNull(result.getAttachments());
        assertEquals(2, result.getAttachments().size());

        // Broadcast should have happened once
        verify(basic, times(1)).sendText(anyString());
        verify(attachmentRepository).findAllById(attachmentIds);
        verify(announcementRepository).save(any(Announcement.class));
    }

    // ---------- createAndBroadcastAnnouncement (IOException during send → session removed) ----------

    @Test
    void createAndBroadcastAnnouncement_broadcastIOException_removesSessionFromSet() throws Exception {
        Long houseId = 3L;
        Long userId = 30L;

        User sender = new User();
        sender.setId(userId);
        sender.setName("Charlie");

        when(userRepository.findById(userId)).thenReturn(Optional.of(sender));
        when(announcementRepository.save(any(Announcement.class)))
                .thenAnswer(inv -> {
                    Announcement a = inv.getArgument(0);
                    a.setId(200L);
                    return a;
                });

        // Mock session that throws IOException on send
        Session badSession = mock(Session.class);
        RemoteEndpoint.Basic badBasic = mock(RemoteEndpoint.Basic.class);
        when(badSession.isOpen()).thenReturn(true);
        when(badSession.getBasicRemote()).thenReturn(badBasic);
        doThrow(new IOException("send failed")).when(badBasic).sendText(anyString());

        Set<Session> sessions = new HashSet<>();
        sessions.add(badSession);
        AnnouncementSocket.houseSessions.put(String.valueOf(houseId), sessions);

        Announcement result = announcementService.createAndBroadcastAnnouncement(
                "Will fail broadcast", houseId, userId, Collections.emptyList()
        );

        assertEquals(200L, result.getId());
        // After IOException, session should be removed from original set
        assertFalse(sessions.contains(badSession));
        assertEquals(0, sessions.size());

        verify(badBasic).sendText(anyString());
    }

    // ---------- createAndBroadcastAnnouncement (user not found) ----------

    @Test
    void createAndBroadcastAnnouncement_userNotFound_throws() {
        Long houseId = 4L;
        Long userId = 40L;

        when(userRepository.findById(userId)).thenReturn(Optional.empty());

        RuntimeException ex = assertThrows(
                RuntimeException.class,
                () -> announcementService.createAndBroadcastAnnouncement(
                        "msg", houseId, userId, null
                )
        );

        assertEquals("User not found", ex.getMessage());
        verify(announcementRepository, never()).save(any());
        verify(attachmentRepository, never()).findAllById(anyList());
    }

    // ---------- getAnnouncementsByHouse ----------

    @Test
    void getAnnouncementsByHouse_returnsList() {
        Long houseId = 10L;
        Announcement a1 = new Announcement();
        a1.setId(1L);
        a1.setTimestamp(LocalDateTime.now());
        Announcement a2 = new Announcement();
        a2.setId(2L);
        a2.setTimestamp(LocalDateTime.now().minusHours(1));

        List<Announcement> list = Arrays.asList(a1, a2);

        when(announcementRepository.findByHouseIdOrderByTimestampDesc(houseId))
                .thenReturn(list);

        List<Announcement> result = announcementService.getAnnouncementsByHouse(houseId);

        assertEquals(2, result.size());
        assertEquals(a1, result.get(0));
        assertEquals(a2, result.get(1));

        verify(announcementRepository).findByHouseIdOrderByTimestampDesc(houseId);
    }

    // ---------- deleteAnnouncement ----------

    @Test
    void deleteAnnouncement_callsRepository() {
        Long id = 5L;

        announcementService.deleteAnnouncement(id);

        verify(announcementRepository).removeAnnouncementsById(id);
    }
}
