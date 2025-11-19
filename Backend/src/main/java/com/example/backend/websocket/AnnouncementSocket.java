package com.example.backend.websocket;

import com.example.backend.model.announcement.Announcement;
import com.example.backend.service.AnnouncementService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.websocket.OnClose;
import jakarta.websocket.OnMessage;
import jakarta.websocket.OnOpen;
import jakarta.websocket.Session;
import jakarta.websocket.server.PathParam;
import jakarta.websocket.server.ServerEndpoint;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@ServerEndpoint("/announcements/{houseId}")
@Component
public class AnnouncementSocket {

    public static final Map<String, Set<Session>> houseSessions = new ConcurrentHashMap<>();
    private static AnnouncementService announcementService;

    @Autowired
    public void setAnnouncementService(AnnouncementService service) {
        AnnouncementSocket.announcementService = service;
    }

    @OnOpen
    public void onOpen(Session session, @PathParam("houseId") String houseId) throws IOException {
        houseSessions.computeIfAbsent(houseId, k -> ConcurrentHashMap.newKeySet()).add(session);
        session.getBasicRemote().sendText("connection established");
    }

    @OnClose
    public void onClose(Session session, @PathParam("houseId") String houseId) {
        Set<Session> sessions = houseSessions.get(houseId);
        if (sessions != null) {
            sessions.remove(session);
            if (sessions.isEmpty()) {
                houseSessions.remove(houseId);
            }
        }
    }

    @OnMessage
    public void onMessage(String payload, @PathParam("houseId") Long houseId) throws IOException {
        try {
            ObjectMapper mapper = new ObjectMapper();
            JsonNode json = mapper.readTree(payload);

            String message = json.has("message") ? json.get("message").asText() : "";
            Long userId = json.has("user_id") ? json.get("user_id").asLong() : null;

            List<Long> attachmentIds = new ArrayList<>();
            if (json.has("attachments")) {
                for (JsonNode node : json.get("attachments")) {
                    attachmentIds.add(node.asLong());
                }
            }

            // Create and broadcast announcement
            Announcement announcement = announcementService.createAndBroadcastAnnouncement(
                    message, houseId, userId, attachmentIds
            );

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
