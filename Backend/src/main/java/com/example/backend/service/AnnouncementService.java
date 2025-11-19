package com.example.backend.service;

import com.example.backend.model.announcement.Announcement;
import com.example.backend.model.attachment.Attachment;
import com.example.backend.model.user.User;
import com.example.backend.repository.AnnouncementRepository;
import com.example.backend.repository.AttachmentRepository;
import com.example.backend.repository.UserRepository;
import com.example.backend.websocket.AnnouncementSocket;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.websocket.Session;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.*;

@Service
public class AnnouncementService {

    private final AnnouncementRepository announcementRepository;
    private final UserRepository userRepository;
    private final AttachmentRepository attachmentRepository;

    @Autowired
    public AnnouncementService(AnnouncementRepository announcementRepository,
                               UserRepository userRepository,
                               AttachmentRepository attachmentRepository) {
        this.announcementRepository = announcementRepository;
        this.userRepository = userRepository;
        this.attachmentRepository = attachmentRepository;
    }

    /**
     * Broadcasts a message to all connected users in a house.
     */
    private void broadcastToHouse(String houseId, String message) throws IOException {
        Set<Session> sessions = AnnouncementSocket.houseSessions.get(houseId);
        if (sessions != null) {
            Set<Session> sessionsCopy = new HashSet<>(sessions);
            for (Session session : sessionsCopy) {
                if (session.isOpen()) {
                    try {
                        session.getBasicRemote().sendText(message);
                    } catch (IOException e) {
                        sessions.remove(session);
                    }
                }
            }
        }
    }

    /**
     * Formats announcement as JSON for frontend (includes attachments as metadata only).
     */
    private String formatAnnouncementForBroadcast(Announcement announcement) {
        try {
            ObjectMapper mapper = new ObjectMapper();

            Map<String, Object> response = new HashMap<>();
            response.put("id", announcement.getId());
            response.put("message", announcement.getMessage());
            response.put("senderId", announcement.getSender().getId());
            response.put("senderName", announcement.getSender().getName());
            response.put("timestamp", announcement.getTimestamp().toString());
            response.put("houseId", announcement.getHouseId());

            if (announcement.getAttachments() != null && !announcement.getAttachments().isEmpty()) {
                List<Map<String, Object>> attachments = new ArrayList<>();
                for (Attachment a : announcement.getAttachments()) {
                    Map<String, Object> attachData = new HashMap<>();
                    attachData.put("id", a.getId());
                    attachData.put("fileName", a.getFileName());
                    attachData.put("fileType", a.getFileType());
                    attachData.put("downloadUrl", "/attachments/" + a.getId());
                    attachments.add(attachData);
                }
                response.put("attachments", attachments);
            }

            return mapper.writeValueAsString(response);
        } catch (Exception e) {
            throw new RuntimeException("Failed to format announcement", e);
        }
    }

    /**
     * Creates an announcement with optional attachments and broadcasts it.
     */
    public Announcement createAndBroadcastAnnouncement(String message, Long houseId, Long userId, List<Long> attachmentIds) throws IOException {
        // 1. Fetch sender
        User sender = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // 2. Create announcement
        Announcement announcement = new Announcement();
        announcement.setMessage(message);
        announcement.setHouseId(houseId);
        announcement.setSender(sender);
        announcement.setTimestamp(LocalDateTime.now());

        // 3. Add attachments if any
        if (attachmentIds != null && !attachmentIds.isEmpty()) {
            List<Attachment> attachments = attachmentRepository.findAllById(attachmentIds);
            announcement.setAttachments(attachments);
        }

        // 4. Save announcement
        announcement = announcementRepository.save(announcement);

        // 5. Broadcast to all clients
        String broadcastMessage = formatAnnouncementForBroadcast(announcement);
        broadcastToHouse(String.valueOf(houseId), broadcastMessage);

        return announcement;
    }

    /**
     * Get all announcements for a house (history).
     */
    public List<Announcement> getAnnouncementsByHouse(Long houseId) {
        return announcementRepository.findByHouseIdOrderByTimestampDesc(houseId);
    }

    /**
     * Delete announcement.
     */
    public void deleteAnnouncement(Long id) {
        announcementRepository.removeAnnouncementsById(id);
    }
}
