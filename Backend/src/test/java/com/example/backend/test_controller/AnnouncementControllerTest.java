package com.example.backend.test_controller;

import com.example.backend.controller.AnnouncementController;
import com.example.backend.model.announcement.Announcement;
import com.example.backend.service.AnnouncementService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class AnnouncementControllerTest {

    @Mock
    private AnnouncementService announcementService;

    @InjectMocks
    private AnnouncementController announcementController;

    @BeforeEach
    void init() {
        MockitoAnnotations.openMocks(this);
    }

    // ---------------- DELETE ANNOUNCEMENT ----------------

    @Test
    void deleteAnnouncement_callsService() {
        Long announcementId = 10L;

        // Act
        announcementController.deleteAnnouncement(announcementId);

        // Assert
        verify(announcementService).deleteAnnouncement(announcementId);
    }

    @Test
    void deleteAnnouncement_serviceThrows_propagatesException() {
        Long announcementId = 99L;

        doThrow(new RuntimeException("Delete failed"))
                .when(announcementService)
                .deleteAnnouncement(announcementId);

        RuntimeException ex = assertThrows(
                RuntimeException.class,
                () -> announcementController.deleteAnnouncement(announcementId)
        );

        assertEquals("Delete failed", ex.getMessage());
        verify(announcementService).deleteAnnouncement(announcementId);
    }

    // ---------------- GET ANNOUNCEMENTS BY HOUSE ----------------

    @Test
    void getAnnouncementsByHouse_returnsList() {
        Long houseId = 5L;

        Announcement a1 = new Announcement();
        a1.setId(1L);
        Announcement a2 = new Announcement();
        a2.setId(2L);

        when(announcementService.getAnnouncementsByHouse(houseId))
                .thenReturn(Arrays.asList(a1, a2));

        List<Announcement> result = announcementController.getAnnouncementsByHouse(houseId);

        assertEquals(2, result.size());
        assertEquals(1L, result.get(0).getId());
        assertEquals(2L, result.get(1).getId());

        verify(announcementService).getAnnouncementsByHouse(houseId);
    }

    @Test
    void getAnnouncementsByHouse_serviceThrows_propagatesException() {
        Long houseId = 123L;

        when(announcementService.getAnnouncementsByHouse(houseId))
                .thenThrow(new RuntimeException("House not found"));

        RuntimeException ex = assertThrows(
                RuntimeException.class,
                () -> announcementController.getAnnouncementsByHouse(houseId)
        );

        assertEquals("House not found", ex.getMessage());
        verify(announcementService).getAnnouncementsByHouse(houseId);
    }
}
