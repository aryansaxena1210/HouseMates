package com.example.backend.websocket;

import com.example.backend.model.announcement.Announcement;
import com.example.backend.repository.AnnouncementRepository;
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
import org.springframework.web.bind.annotation.DeleteMapping;

import java.io.IOException;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@ServerEndpoint("/announcements/{houseId}")
@Component
public class AnnouncementSocket {

    public static final Map<String, Set<Session>> houseSessions = new ConcurrentHashMap<>();


    private static AnnouncementService announcementService;
    private AnnouncementRepository announcementRepository;

    @Autowired
    public void setAnnouncementService(AnnouncementService announcementService){
        AnnouncementSocket.announcementService = announcementService;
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
    public void onMessage(String payload, @PathParam("houseId") String houseId) throws IOException {
        try {
            // Parse the incoming JSON payload
            ObjectMapper mapper = new ObjectMapper();
            JsonNode json = mapper.readTree(payload);

            String message = json.get("message").asText();
            Long userId = json.get("userId").asLong();

            // Delegate to service to handle business logic
            Announcement announcement = announcementService.createAndBroadcastAnnouncement(message, houseId, userId);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @DeleteMapping("/{annoucementId}")
    public void deleteAnnouncement(@PathParam("announcementId") Long annoucementId){
        announcementService.deleteAnnouncement(annoucementId);
    }
}