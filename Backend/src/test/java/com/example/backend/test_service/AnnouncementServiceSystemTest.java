package com.example.backend.test_service;

import com.example.backend.model.announcement.Announcement;
import com.example.backend.model.attachment.Attachment;
import com.example.backend.model.house.House;
import com.example.backend.model.user.User;
import com.example.backend.model.user.Role;
import com.example.backend.model.user_permission.UserPermission;
import com.example.backend.repository.AnnouncementRepository;
import com.example.backend.repository.AttachmentRepository;
import com.example.backend.repository.HouseRepository;
import com.example.backend.repository.UserPermissionsRepository;
import com.example.backend.repository.UserRepository;
import com.example.backend.service.AnnouncementService;
import com.example.backend.websocket.AnnouncementSocket;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
public class AnnouncementServiceSystemTest {

    @Autowired
    private AnnouncementService announcementService;

    @Autowired
    private AnnouncementRepository announcementRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private HouseRepository houseRepository;

    @Autowired
    private AttachmentRepository attachmentRepository;

    @Autowired
    private UserPermissionsRepository userPermissionsRepository;

    private House testHouse;
    private User testUser;

    @BeforeEach
    void setUp() {
        // Clean up database
        announcementRepository.deleteAll();
        attachmentRepository.deleteAll();
        userRepository.deleteAll();
        userPermissionsRepository.deleteAll();
        houseRepository.deleteAll();

        // Reset websocket tracking between tests
        AnnouncementSocket.houseSessions.clear();

        // Create test house
        testHouse = new House();
        testHouse.setName("Test House");
        testHouse.setAddress("123 Test St");
        testHouse.setGreek(false);
        testHouse = houseRepository.save(testHouse);

        // Create test user
        testUser = new User();
        testUser.setEmail("testuser@test.com");
        testUser.setName("Alice");
        testUser.setPasswordHash("hash");
        testUser.setHouse(testHouse);
        testUser.setRole(Role.MEMBER);
        UserPermission permission = new UserPermission();
        permission = userPermissionsRepository.save(permission);
        testUser.setPermissions(permission);
        testUser = userRepository.save(testUser);
    }

    // ---------- createAndBroadcastAnnouncement (no attachments) ----------

    @Test
    void createAndBroadcastAnnouncement_noAttachments_createsAnnouncement() throws IOException {
        // When
        Announcement result = announcementService.createAndBroadcastAnnouncement(
                "Hello world", testHouse.getId(), testUser.getId(), null
        );

        // Then
        assertNotNull(result);
        assertNotNull(result.getId());
        assertEquals("Hello world", result.getMessage());
        assertEquals(testHouse.getId(), result.getHouseId());
        assertEquals(testUser.getId(), result.getSender().getId());
        assertNotNull(result.getTimestamp());

        // Verify in database
        Announcement savedAnnouncement = announcementRepository.findById(result.getId()).orElseThrow();
        assertEquals("Hello world", savedAnnouncement.getMessage());
        assertEquals(testHouse.getId(), savedAnnouncement.getHouseId());
    }

    // ---------- createAndBroadcastAnnouncement (with attachments) ----------

//    @Test
//    void createAndBroadcastAnnouncement_withAttachments_linksAttachments() throws IOException {
//        // Given - create attachments
//        Attachment att1 = new Attachment();
//        att1.setFileName("document.pdf");
//        att1.setFileType("application/pdf");
//        att1 = attachmentRepository.save(att1);
//
//        Attachment att2 = new Attachment();
//        att2.setFileName("image.png");
//        att2.setFileType("image/png");
//        att2 = attachmentRepository.save(att2);
//
//        List<Long> attachmentIds = Arrays.asList(att1.getId(), att2.getId());
//
//        // When
//        Announcement result = announcementService.createAndBroadcastAnnouncement(
//                "Important update with files", testHouse.getId(), testUser.getId(), attachmentIds
//        );
//
//        // Then
//        assertNotNull(result);
//        assertEquals("Important update with files", result.getMessage());
//        assertNotNull(result.getAttachments());
//        assertEquals(2, result.getAttachments().size());
//
//        // Verify attachments are linked
//        List<Long> resultAttachmentIds = result.getAttachments().stream()
//                .map(Attachment::getId)
//                .toList();
//        assertTrue(resultAttachmentIds.contains(att1.getId()));
//        assertTrue(resultAttachmentIds.contains(att2.getId()));
//
//        // Verify in database
//        Announcement savedAnnouncement = announcementRepository.findById(result.getId()).orElseThrow();
//        assertEquals(2, savedAnnouncement.getAttachments().size());
//    }

    // ---------- createAndBroadcastAnnouncement (empty attachment list) ----------

    @Test
    void createAndBroadcastAnnouncement_emptyAttachmentList_createsWithoutAttachments() throws IOException {
        // When
        Announcement result = announcementService.createAndBroadcastAnnouncement(
                "No attachments here", testHouse.getId(), testUser.getId(), Arrays.asList()
        );

        // Then
        assertNotNull(result);
        assertEquals("No attachments here", result.getMessage());
        // Empty list should not set attachments
        assertTrue(result.getAttachments() == null || result.getAttachments().isEmpty());
    }

    // ---------- createAndBroadcastAnnouncement (user not found) ----------

    @Test
    void createAndBroadcastAnnouncement_userNotFound_throwsException() {
        // When & Then
        RuntimeException ex = assertThrows(
                RuntimeException.class,
                () -> announcementService.createAndBroadcastAnnouncement(
                        "Test message", testHouse.getId(), 99999L, null
                )
        );

        assertEquals("User not found", ex.getMessage());

        // Verify no announcement was created
        List<Announcement> allAnnouncements = announcementRepository.findAll();
        assertTrue(allAnnouncements.isEmpty());
    }

    // ---------- createAndBroadcastAnnouncement (invalid attachment IDs) ----------

    @Test
    void createAndBroadcastAnnouncement_invalidAttachmentIds_createsWithoutThoseAttachments() throws IOException {
        // Given - only one valid attachment
        Attachment validAtt = new Attachment();
        validAtt.setFileName("valid.pdf");
        validAtt.setFileType("application/pdf");
        validAtt = attachmentRepository.save(validAtt);

        List<Long> attachmentIds = Arrays.asList(validAtt.getId(), 99999L); // One valid, one invalid

        // When
        Announcement result = announcementService.createAndBroadcastAnnouncement(
                "Mixed attachment IDs", testHouse.getId(), testUser.getId(), attachmentIds
        );

        // Then - only valid attachment should be linked
        assertNotNull(result);
        assertNotNull(result.getAttachments());
        assertEquals(1, result.getAttachments().size());
        assertEquals(validAtt.getId(), result.getAttachments().get(0).getId());
    }

    // ---------- getAnnouncementsByHouse ----------

    @Test
    void getAnnouncementsByHouse_returnsOrderedList() {
        // Given - create announcements with different timestamps
        Announcement ann1 = new Announcement();
        ann1.setMessage("First announcement");
        ann1.setHouseId(testHouse.getId());
        ann1.setSender(testUser);
        ann1.setTimestamp(LocalDateTime.now().minusHours(2));
        announcementRepository.save(ann1);

        Announcement ann2 = new Announcement();
        ann2.setMessage("Second announcement");
        ann2.setHouseId(testHouse.getId());
        ann2.setSender(testUser);
        ann2.setTimestamp(LocalDateTime.now().minusHours(1));
        announcementRepository.save(ann2);

        Announcement ann3 = new Announcement();
        ann3.setMessage("Third announcement");
        ann3.setHouseId(testHouse.getId());
        ann3.setSender(testUser);
        ann3.setTimestamp(LocalDateTime.now());
        announcementRepository.save(ann3);

        // When
        List<Announcement> result = announcementService.getAnnouncementsByHouse(testHouse.getId());

        // Then - should be ordered by timestamp descending (newest first)
        assertEquals(3, result.size());
        assertEquals("Third announcement", result.get(0).getMessage());
        assertEquals("Second announcement", result.get(1).getMessage());
        assertEquals("First announcement", result.get(2).getMessage());
    }

    // ---------- getAnnouncementsByHouse (empty list) ----------

    @Test
    void getAnnouncementsByHouse_noAnnouncements_returnsEmptyList() {
        // When
        List<Announcement> result = announcementService.getAnnouncementsByHouse(testHouse.getId());

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    // ---------- getAnnouncementsByHouse (multiple houses) ----------

    @Test
    void getAnnouncementsByHouse_multipleHouses_returnsOnlyRelevantAnnouncements() {
        // Given - create second house
        House house2 = new House();
        house2.setName("House 2");
        house2.setAddress("456 Other St");
        house2.setGreek(true);
        house2 = houseRepository.save(house2);

        // Create announcements for both houses
        Announcement ann1 = new Announcement();
        ann1.setMessage("House 1 announcement");
        ann1.setHouseId(testHouse.getId());
        ann1.setSender(testUser);
        ann1.setTimestamp(LocalDateTime.now());
        announcementRepository.save(ann1);

        Announcement ann2 = new Announcement();
        ann2.setMessage("House 2 announcement");
        ann2.setHouseId(house2.getId());
        ann2.setSender(testUser);
        ann2.setTimestamp(LocalDateTime.now());
        announcementRepository.save(ann2);

        // When
        List<Announcement> house1Results = announcementService.getAnnouncementsByHouse(testHouse.getId());
        List<Announcement> house2Results = announcementService.getAnnouncementsByHouse(house2.getId());

        // Then
        assertEquals(1, house1Results.size());
        assertEquals("House 1 announcement", house1Results.get(0).getMessage());

        assertEquals(1, house2Results.size());
        assertEquals("House 2 announcement", house2Results.get(0).getMessage());
    }

    // ---------- deleteAnnouncement ----------

//    @Test
//    void deleteAnnouncement_existingAnnouncement_deletesSuccessfully() {
//        // Given
//        Announcement announcement = new Announcement();
//        announcement.setMessage("To be deleted");
//        announcement.setHouseId(testHouse.getId());
//        announcement.setSender(testUser);
//        announcement.setTimestamp(LocalDateTime.now());
//        announcement = announcementRepository.save(announcement);
//
//        Long announcementId = announcement.getId();
//
//        // Verify it exists
//        assertTrue(announcementRepository.findById(announcementId).isPresent());
//
//        // When
//        announcementService.deleteAnnouncement(announcementId);
//
//        // Then - verify it's deleted
//        assertFalse(announcementRepository.findById(announcementId).isPresent());
//    }

    // ---------- deleteAnnouncement (non-existent) ----------

    @Test
    void deleteAnnouncement_nonExistentAnnouncement_doesNotThrowError() {
        // When & Then - should not throw exception
        assertDoesNotThrow(() -> announcementService.deleteAnnouncement(99999L));
    }

    // ---------- Integration test: Create, Read, Delete ----------

//    @Test
//    void announcementLifecycle_createReadDelete() throws IOException {
//        // 1. Create announcement
//        Announcement created = announcementService.createAndBroadcastAnnouncement(
//                "Lifecycle test announcement", testHouse.getId(), testUser.getId(), null
//        );
//
//        assertNotNull(created.getId());
//
//        // 2. Read announcements
//        List<Announcement> announcements = announcementService.getAnnouncementsByHouse(testHouse.getId());
//        assertEquals(1, announcements.size());
//        assertEquals("Lifecycle test announcement", announcements.get(0).getMessage());
//
//        // 3. Delete announcement
//        announcementService.deleteAnnouncement(created.getId());
//
//        // 4. Verify deletion
//        List<Announcement> afterDelete = announcementService.getAnnouncementsByHouse(testHouse.getId());
//        assertTrue(afterDelete.isEmpty());
//    }

    // ---------- Test with multiple users ----------

    @Test
    void createAnnouncement_differentUsers_tracksSenderCorrectly() throws IOException {
        // Given - create second user
        User user2 = new User();
        user2.setEmail("user2@test.com");
        user2.setName("Bob");
        user2.setPasswordHash("hash");
        user2.setHouse(testHouse);
        user2.setRole(Role.MEMBER);
        UserPermission perm2 = userPermissionsRepository.save(new UserPermission());
        user2.setPermissions(perm2);
        user2 = userRepository.save(user2);

        // When - create announcements from different users
        Announcement ann1 = announcementService.createAndBroadcastAnnouncement(
                "From Alice", testHouse.getId(), testUser.getId(), null
        );

        Announcement ann2 = announcementService.createAndBroadcastAnnouncement(
                "From Bob", testHouse.getId(), user2.getId(), null
        );

        // Then
        assertEquals(testUser.getId(), ann1.getSender().getId());
        assertEquals("Alice", ann1.getSender().getName());

        assertEquals(user2.getId(), ann2.getSender().getId());
        assertEquals("Bob", ann2.getSender().getName());

        // Verify both exist
        List<Announcement> all = announcementService.getAnnouncementsByHouse(testHouse.getId());
        assertEquals(2, all.size());
    }

    // ---------- Test timestamp is set automatically ----------

    @Test
    void createAnnouncement_setsTimestampAutomatically() throws InterruptedException, IOException {
        // Given
        LocalDateTime beforeCreation = LocalDateTime.now();

        // Small delay to ensure timestamp difference
        Thread.sleep(10);

        // When
        Announcement announcement = announcementService.createAndBroadcastAnnouncement(
                "Timestamp test", testHouse.getId(), testUser.getId(), null
        );

        // Then
        assertNotNull(announcement.getTimestamp());
        assertTrue(announcement.getTimestamp().isAfter(beforeCreation) ||
                announcement.getTimestamp().isEqual(beforeCreation));
    }
}