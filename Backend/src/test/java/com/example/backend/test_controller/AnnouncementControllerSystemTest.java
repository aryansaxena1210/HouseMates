package com.example.backend.test_controller;

import com.example.backend.model.announcement.Announcement;
import com.example.backend.model.house.House;
import com.example.backend.model.user.User;
import com.example.backend.model.user.Role;
import com.example.backend.model.user_permission.UserPermission;
import com.example.backend.repository.AnnouncementRepository;
import com.example.backend.repository.HouseRepository;
import com.example.backend.repository.TaskRepository;
import com.example.backend.repository.UserPermissionsRepository;
import com.example.backend.repository.UserRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class AnnouncementControllerSystemTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private AnnouncementRepository announcementRepository;

    @Autowired
    private HouseRepository houseRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private TaskRepository taskRepository;

    @Autowired
    private UserPermissionsRepository userPermissionsRepository;

    private House testHouse1;
    private House testHouse2;
    private User testUser;

    @BeforeEach
    void setUp() {
        // Clean up database in proper order
        announcementRepository.deleteAll();
        taskRepository.deleteAll();
        userRepository.deleteAll();
        userPermissionsRepository.deleteAll();
        houseRepository.deleteAll();

        // Create test houses
        testHouse1 = new House();
        testHouse1.setName("Test House 1");
        testHouse1.setAddress("123 Test St");
        testHouse1.setGreek(false);
        testHouse1 = houseRepository.save(testHouse1);

        testHouse2 = new House();
        testHouse2.setName("Test House 2");
        testHouse2.setAddress("456 Test Ave");
        testHouse2.setGreek(true);
        testHouse2 = houseRepository.save(testHouse2);

        // Create test user
        testUser = new User();
        testUser.setEmail("testuser@test.com");
        testUser.setName("Test User");
        testUser.setPasswordHash("hash");
        testUser.setHouse(testHouse1);
        testUser.setRole(Role.MEMBER);
        UserPermission permission = new UserPermission();
        permission = userPermissionsRepository.save(permission);
        testUser.setPermissions(permission);
        testUser = userRepository.save(testUser);
    }

    @Test
    void testGetAnnouncementsByHouse_WithAnnouncements_ReturnsAnnouncements() throws Exception {
        // Given - create announcements for house 1
        Announcement announcement1 = new Announcement();
        announcement1.setMessage("Important meeting tonight at 8pm");
        announcement1.setHouseId(testHouse1.getId());
        announcement1.setSender(testUser);
        announcement1.setTimestamp(LocalDateTime.now());
        announcementRepository.save(announcement1);

        Announcement announcement2 = new Announcement();
        announcement2.setMessage("Reminder: Pay rent by Friday");
        announcement2.setHouseId(testHouse1.getId());
        announcement2.setSender(testUser);
        announcement2.setTimestamp(LocalDateTime.now().plusMinutes(5));
        announcementRepository.save(announcement2);

        // Create announcement for house 2 (should not be returned)
        Announcement announcement3 = new Announcement();
        announcement3.setMessage("House 2 announcement");
        announcement3.setHouseId(testHouse2.getId());
        announcement3.setSender(testUser);
        announcement3.setTimestamp(LocalDateTime.now());
        announcementRepository.save(announcement3);

        // When & Then
        mockMvc.perform(get("/announcements/" + testHouse1.getId())
                        .param("houseId", testHouse1.getId().toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].message").exists())
                .andExpect(jsonPath("$[1].message").exists());
    }

    @Test
    void testGetAnnouncementsByHouse_NoAnnouncements_ReturnsEmptyList() throws Exception {
        // When & Then
        mockMvc.perform(get("/announcements/" + testHouse1.getId())
                        .param("houseId", testHouse1.getId().toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void testGetAnnouncementsByHouse_MultipleHouses_ReturnsOnlyRelevantAnnouncements() throws Exception {
        // Given - create announcements for both houses
        Announcement house1Ann1 = new Announcement();
        house1Ann1.setMessage("House 1 - Announcement 1");
        house1Ann1.setHouseId(testHouse1.getId());
        house1Ann1.setSender(testUser);
        house1Ann1.setTimestamp(LocalDateTime.now());
        announcementRepository.save(house1Ann1);

        Announcement house1Ann2 = new Announcement();
        house1Ann2.setMessage("House 1 - Announcement 2");
        house1Ann2.setHouseId(testHouse1.getId());
        house1Ann2.setSender(testUser);
        house1Ann2.setTimestamp(LocalDateTime.now());
        announcementRepository.save(house1Ann2);

        Announcement house2Ann1 = new Announcement();
        house2Ann1.setMessage("House 2 - Announcement 1");
        house2Ann1.setHouseId(testHouse2.getId());
        house2Ann1.setSender(testUser);
        house2Ann1.setTimestamp(LocalDateTime.now());
        announcementRepository.save(house2Ann1);

        Announcement house2Ann2 = new Announcement();
        house2Ann2.setMessage("House 2 - Announcement 2");
        house2Ann2.setHouseId(testHouse2.getId());
        house2Ann2.setSender(testUser);
        house2Ann2.setTimestamp(LocalDateTime.now());
        announcementRepository.save(house2Ann2);

        Announcement house2Ann3 = new Announcement();
        house2Ann3.setMessage("House 2 - Announcement 3");
        house2Ann3.setHouseId(testHouse2.getId());
        house2Ann3.setSender(testUser);
        house2Ann3.setTimestamp(LocalDateTime.now());
        announcementRepository.save(house2Ann3);

        // When & Then - Get house 1 announcements
        mockMvc.perform(get("/announcements/" + testHouse1.getId())
                        .param("houseId", testHouse1.getId().toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));

        // When & Then - Get house 2 announcements
        mockMvc.perform(get("/announcements/" + testHouse2.getId())
                        .param("houseId", testHouse2.getId().toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(3));
    }

    @Test
    void testDeleteAnnouncement_ExistingAnnouncement_Success() throws Exception {
        // Given
        Announcement announcement = new Announcement();
        announcement.setMessage("Announcement to be deleted");
        announcement.setHouseId(testHouse1.getId());
        announcement.setSender(testUser);
        announcement.setTimestamp(LocalDateTime.now());
        announcement = announcementRepository.save(announcement);

        Long announcementId = announcement.getId();

        // Verify it exists
        assertThat(announcementRepository.findById(announcementId)).isPresent();

        // When & Then
        mockMvc.perform(delete("/announcements/" + testHouse1.getId() + "/" + announcementId))
                .andExpect(status().isOk());

        // Verify it's deleted
        assertThat(announcementRepository.findById(announcementId)).isEmpty();
    }

    @Test
    void testDeleteAnnouncement_DeleteOneOfMany_OnlyDeletesSpecificOne() throws Exception {
        // Given - create multiple announcements
        Announcement ann1 = new Announcement();
        ann1.setMessage("First announcement");
        ann1.setHouseId(testHouse1.getId());
        ann1.setSender(testUser);
        ann1.setTimestamp(LocalDateTime.now());
        ann1 = announcementRepository.save(ann1);

        Announcement ann2 = new Announcement();
        ann2.setMessage("Second announcement - to be deleted");
        ann2.setHouseId(testHouse1.getId());
        ann2.setSender(testUser);
        ann2.setTimestamp(LocalDateTime.now());
        ann2 = announcementRepository.save(ann2);

        Announcement ann3 = new Announcement();
        ann3.setMessage("Third announcement");
        ann3.setHouseId(testHouse1.getId());
        ann3.setSender(testUser);
        ann3.setTimestamp(LocalDateTime.now());
        ann3 = announcementRepository.save(ann3);

        // When - delete ann2
        mockMvc.perform(delete("/announcements/" + testHouse1.getId() + "/" + ann2.getId()))
                .andExpect(status().isOk());

        // Then - verify only ann2 is deleted
        assertThat(announcementRepository.findById(ann1.getId())).isPresent();
        assertThat(announcementRepository.findById(ann2.getId())).isEmpty();
        assertThat(announcementRepository.findById(ann3.getId())).isPresent();

        // Verify count
        assertThat(announcementRepository.findAll()).hasSize(2);
    }

    @Test
    void testDeleteAnnouncement_NonExistentAnnouncement_DoesNotThrowError() throws Exception {
        // When & Then - deleting non-existent announcement
        mockMvc.perform(delete("/announcements/" + testHouse1.getId() + "/99999"))
                .andExpect(status().isOk());
    }

    @Test
    void testAnnouncementLifecycle_CreateReadDelete() throws Exception {
        // 1. Create announcement directly in database
        Announcement announcement = new Announcement();
        announcement.setMessage("Testing full lifecycle of announcements");
        announcement.setHouseId(testHouse1.getId());
        announcement.setSender(testUser);
        announcement.setTimestamp(LocalDateTime.now());
        announcement = announcementRepository.save(announcement);

        Long announcementId = announcement.getId();

        // 2. Verify it can be retrieved
        mockMvc.perform(get("/announcements/" + testHouse1.getId())
                        .param("houseId", testHouse1.getId().toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].message").value("Testing full lifecycle of announcements"));

        // 3. Delete it
        mockMvc.perform(delete("/announcements/" + testHouse1.getId() + "/" + announcementId))
                .andExpect(status().isOk());

        // 4. Verify it's gone
        mockMvc.perform(get("/announcements/" + testHouse1.getId())
                        .param("houseId", testHouse1.getId().toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void testGetAnnouncementsByHouse_DifferentHouseIds_IsolatesCorrectly() throws Exception {
        // Given - create 3 announcements for house 1, 2 for house 2
        for (int i = 1; i <= 3; i++) {
            Announcement ann = new Announcement();
            ann.setMessage("House 1 Announcement number " + i);
            ann.setHouseId(testHouse1.getId());
            ann.setSender(testUser);
            ann.setTimestamp(LocalDateTime.now().plusMinutes(i));
            announcementRepository.save(ann);
        }

        for (int i = 1; i <= 2; i++) {
            Announcement ann = new Announcement();
            ann.setMessage("House 2 Announcement number " + i);
            ann.setHouseId(testHouse2.getId());
            ann.setSender(testUser);
            ann.setTimestamp(LocalDateTime.now().plusMinutes(i));
            announcementRepository.save(ann);
        }

        // When & Then - Verify house 1 has exactly 3
        mockMvc.perform(get("/announcements/" + testHouse1.getId())
                        .param("houseId", testHouse1.getId().toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(3));

        // When & Then - Verify house 2 has exactly 2
        mockMvc.perform(get("/announcements/" + testHouse2.getId())
                        .param("houseId", testHouse2.getId().toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));

        // Verify total in database
        assertThat(announcementRepository.findAll()).hasSize(5);
    }

    @Test
    void testDeleteAnnouncement_FromDifferentHouse_StillDeletes() throws Exception {
        // Given - create announcements in both houses
        Announcement house1Ann = new Announcement();
        house1Ann.setMessage("House 1 announcement");
        house1Ann.setHouseId(testHouse1.getId());
        house1Ann.setSender(testUser);
        house1Ann.setTimestamp(LocalDateTime.now());
        house1Ann = announcementRepository.save(house1Ann);

        Announcement house2Ann = new Announcement();
        house2Ann.setMessage("House 2 announcement");
        house2Ann.setHouseId(testHouse2.getId());
        house2Ann.setSender(testUser);
        house2Ann.setTimestamp(LocalDateTime.now());
        house2Ann = announcementRepository.save(house2Ann);

        // When - Delete house 1 announcement using house 1 path
        mockMvc.perform(delete("/announcements/" + testHouse1.getId() + "/" + house1Ann.getId()))
                .andExpect(status().isOk());

        // Then - Verify house 1 announcement is deleted, house 2 is not
        assertThat(announcementRepository.findById(house1Ann.getId())).isEmpty();
        assertThat(announcementRepository.findById(house2Ann.getId())).isPresent();
    }

    @Test
    void testGetAnnouncementsByHouse_WithNullHouseId_HandlesGracefully() throws Exception {
        // Given - create announcement with null houseId
        Announcement announcement = new Announcement();
        announcement.setMessage("Announcement with no house");
        announcement.setHouseId(null);
        announcement.setSender(testUser);
        announcement.setTimestamp(LocalDateTime.now());
        announcementRepository.save(announcement);

        // When & Then - Get announcements for testHouse1 (should not include null houseId)
        mockMvc.perform(get("/announcements/" + testHouse1.getId())
                        .param("houseId", testHouse1.getId().toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void testGetAnnouncementsByHouse_WithSenderInformation_ReturnsSender() throws Exception {
        // Given
        Announcement announcement = new Announcement();
        announcement.setMessage("Check out who sent this");
        announcement.setHouseId(testHouse1.getId());
        announcement.setSender(testUser);
        announcement.setTimestamp(LocalDateTime.now());
        announcementRepository.save(announcement);

        // When & Then
        mockMvc.perform(get("/announcements/" + testHouse1.getId())
                        .param("houseId", testHouse1.getId().toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].message").value("Check out who sent this"))
                .andExpect(jsonPath("$[0].sender").exists());
    }

    @Test
    void testGetAnnouncementsByHouse_WithTimestamp_ReturnsTimestamp() throws Exception {
        // Given
        LocalDateTime specificTime = LocalDateTime.of(2025, 12, 8, 14, 30);
        Announcement announcement = new Announcement();
        announcement.setMessage("Time-specific announcement");
        announcement.setHouseId(testHouse1.getId());
        announcement.setSender(testUser);
        announcement.setTimestamp(specificTime);
        announcementRepository.save(announcement);

        // When & Then
        mockMvc.perform(get("/announcements/" + testHouse1.getId())
                        .param("houseId", testHouse1.getId().toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].timestamp").exists());
    }
}