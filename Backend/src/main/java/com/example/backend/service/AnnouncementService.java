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


}