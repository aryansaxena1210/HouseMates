package com.example.backend.service;

import com.example.backend.model.announcement.Announcement;
import com.example.backend.model.user.User;
import com.example.backend.repository.AnnouncementRepository;
import com.example.backend.repository.UserRepository;
import com.example.backend.websocket.AnnouncementSocket;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import jakarta.websocket.Session;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.*;

@Service
public class AnnouncementService {

    private final AnnouncementRepository announcementRepository;
    private final UserRepository userRepository; // You'll need this

    @Autowired
    public AnnouncementService(AnnouncementRepository announcementRepository,
                               UserRepository userRepository) {
        this.announcementRepository = announcementRepository;
        this.userRepository = userRepository;
    }



    /**
     * Broadcasts a message to all connected users in a house
     */
    private void broadcastToHouse(String houseId, String message) throws IOException {
        Set<Session> sessions = AnnouncementSocket.houseSessions.get(houseId);
        if (sessions != null) {
            // Create a copy to avoid ConcurrentModificationException
            Set<Session> sessionsCopy = new HashSet<>(sessions);
            for (Session session : sessionsCopy) {
                if (session.isOpen()) {
                    try {
                        session.getBasicRemote().sendText(message);
                    } catch (IOException e) {
                        // If sending fails, remove the session
                        sessions.remove(session);
                    }
                }
            }
        }
    }

    /**
     * Formats announcement as JSON for frontend
     */
    private String formatAnnouncementForBroadcast(Announcement announcement) {
        try {
            ObjectMapper mapper = new ObjectMapper();
//            mapper.registerModule(new JavaTimeModule());

            Map<String, Object> response = new HashMap<>();
            response.put("id", announcement.getId());
            response.put("message", announcement.getMessage());
            response.put("senderId", announcement.getSender().getId());
            response.put("senderName", announcement.getSender().getName());
            response.put("timestamp", announcement.getTimestamp().toString());
            response.put("houseId", announcement.getHouseId());

            return mapper.writeValueAsString(response);
        } catch (Exception e) {
            throw new RuntimeException("Failed to format announcement", e);
        }
    }


    /**
     * Creates an announcement and broadcasts it to all users in the house
     */
    public Announcement createAndBroadcastAnnouncement(String message, String houseId, Long userId) throws IOException {
        // 1. Fetch the user (sender)
        User sender = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // TODO 2. Validate that user belongs to this house
//         if (!sender.getHouseId().equals(houseId)) {
//             throw new UnauthorizedException("User doesn't belong to this house");
//         }

        // 3. Create and save the announcement
        Announcement announcement = new Announcement();
        announcement.setMessage(message);
        announcement.setHouseId(houseId);
        announcement.setSender(sender);
        announcement.setTimestamp(LocalDateTime.now());

        announcement = announcementRepository.save(announcement);

        // 4. Format the announcement for broadcasting
        String broadcastMessage = formatAnnouncementForBroadcast(announcement);

        // 5. Broadcast to all users in the house
        broadcastToHouse(houseId, broadcastMessage);

        return announcement;
    }

    @Autowired
    public void setAnnouncementService(AnnouncementService announcementService) {
        AnnouncementSocket.setAnnouncementService(announcementService);
    }


    /**
     * Get all announcements for a house (for history)
     */
    public List<Announcement> getAnnouncementsByHouse(String houseId) {
        return announcementRepository.findByHouseIdOrderByTimestampDesc(houseId);
    }





}