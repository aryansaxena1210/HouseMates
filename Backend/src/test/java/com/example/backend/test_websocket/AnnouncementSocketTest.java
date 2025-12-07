package com.example.backend.test_websocket;

import com.example.backend.model.announcement.Announcement;
import com.example.backend.service.AnnouncementService;
import com.example.backend.websocket.AnnouncementSocket;
import jakarta.websocket.RemoteEndpoint;
import jakarta.websocket.Session;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;

import java.io.IOException;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AnnouncementSocketTest {

    private AnnouncementSocket announcementSocket;

    @Mock
    private AnnouncementService announcementService;

    @Mock
    private Session session;

    @Mock
    private RemoteEndpoint.Basic remote;

    @BeforeEach
    void setup() {
        MockitoAnnotations.openMocks(this);

        announcementSocket = new AnnouncementSocket();

        // Inject mock into static field via instance setter
        announcementSocket.setAnnouncementService(announcementService);

        AnnouncementSocket.houseSessions.clear();
        when(session.getBasicRemote()).thenReturn(remote);
    }

    @Test
    void testOnOpen_registersSessionAndSendsMessage() throws IOException {
        String houseId = "123";
        announcementSocket.onOpen(session, houseId);

        assertTrue(AnnouncementSocket.houseSessions.containsKey(houseId));
        assertTrue(AnnouncementSocket.houseSessions.get(houseId).contains(session));
        verify(remote).sendText("connection established");
    }

    @Test
    void testOnClose_removesSession() {
        String houseId = "123";
        Set<Session> sessions = new HashSet<>();
        sessions.add(session);
        AnnouncementSocket.houseSessions.put(houseId, sessions);

        announcementSocket.onClose(session, houseId);

        assertFalse(AnnouncementSocket.houseSessions.containsKey(houseId));
        assertTrue(sessions.isEmpty());
    }

    @Test
    void testOnMessage_callsServiceWithProperParams() throws Exception {
        String payload = "{\"message\":\"Hello\",\"user_id\":1,\"attachments\":[10,20]}";
        Long houseId = 100L;

        Announcement mockAnnouncement = new Announcement();
        when(announcementService.createAndBroadcastAnnouncement(
                eq("Hello"), eq(houseId), eq(1L), eq(Arrays.asList(10L, 20L))
        )).thenReturn(mockAnnouncement);

        announcementSocket.onMessage(payload, houseId);

        verify(announcementService).createAndBroadcastAnnouncement(
                "Hello", houseId, 1L, Arrays.asList(10L, 20L)
        );
    }

    @Test
    void testOnMessage_handlesEmptyPayloadGracefully() throws Exception {
        String payload = "{}";
        Long houseId = 100L;

        Announcement mockAnnouncement = new Announcement();
        when(announcementService.createAndBroadcastAnnouncement(
                eq(""), eq(houseId), isNull(), eq(Collections.emptyList())
        )).thenReturn(mockAnnouncement);

        announcementSocket.onMessage(payload, houseId);

        verify(announcementService).createAndBroadcastAnnouncement(
                "", houseId, null, Collections.emptyList()
        );
    }
}
