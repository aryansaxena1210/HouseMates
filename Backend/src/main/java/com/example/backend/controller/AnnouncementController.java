package com.example.backend.controller;

import com.example.backend.model.announcement.Announcement;
import com.example.backend.service.AnnouncementService;
import jakarta.transaction.Transactional;
import jakarta.websocket.server.PathParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/announcements/{houseId}")
public class AnnouncementController {


    private final AnnouncementService announcementService;

    public AnnouncementController(AnnouncementService announcementService) {
        this.announcementService = announcementService;
    }

    @Transactional
    @DeleteMapping("/{announcementId}")
    public void deleteAnnouncement(@PathVariable Long announcementId) {
        announcementService.deleteAnnouncement(announcementId);
    }

    @GetMapping
    public List<Announcement> getAnnouncementsByHouse(@PathVariable("houseId") Long houseId){

        return announcementService.getAnnouncementsByHouse(houseId);

    }
}