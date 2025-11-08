package com.example.backend.websocket;

import com.example.backend.model.channel.Channel;
import com.example.backend.model.user.User;
import com.example.backend.repository.ChannelRepository;
import com.example.backend.repository.MessageRepository;
import com.example.backend.repository.UserRepository;
import com.example.backend.service.ChatService;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.websocket.*;
import jakarta.websocket.server.PathParam;
import jakarta.websocket.server.ServerEndpoint;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * App-wide system events. Clients should keep this socket open app-wide.
 * Connect to: ws://<host>:<port>/system/1
 */
@ServerEndpoint("/ws/channels/{channelId}/user/{userId}")
@Component
public class SystemEndpoint {

    private static final Logger log = LoggerFactory.getLogger(SystemEndpoint.class);
    private static final Map<Long, Set<Session>> CHANNEL_SESSIONS = new ConcurrentHashMap<>();
    private static final Map<String, Long> SESSION_USER = new ConcurrentHashMap<>();
    private static final Map<String, Long> SESSION_CHANNEL = new ConcurrentHashMap<>();

    private MessageRepository messageRepository;
    private ChannelRepository channelRepository;
    private UserRepository userRepository;

    private final ChatService chatService = new ChatService(messageRepository, channelRepository, userRepository );

    @OnOpen
    public void onOpen(Session session, @PathParam("channelId") Long channelId, @PathParam("userId") Long userId) throws IOException {
        SESSION_USER.put(session.getId(), userId);
        SESSION_CHANNEL.put(session.getId(), channelId);
        CHANNEL_SESSIONS.computeIfAbsent(channelId, c -> ConcurrentHashMap.newKeySet()).add(session);

        log.info("[User: "+userId+" joined session: "+session.getId()+"]");

        try {
            var history = chatService.findByUserAndChannel(userId, channelId);
            for (var m : history) {
                session.getBasicRemote().sendText(new ObjectMapper().writeValueAsString(m));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

    }

    @OnClose
    public void onClose(Session session) {
        Long userId = SESSION_USER.remove(session.getId());
        Long channelId = SESSION_CHANNEL.remove(session.getId());
        if (channelId != null) CHANNEL_SESSIONS.getOrDefault(channelId, Set.of()).remove(session);

        log.info("[system:onClose] {}", session.getId());
    }

    @OnError
    public void onError(Session session, Throwable t) {
        log.warn("[system:onError] {} {}", session != null ? session.getId() : "-", t.getMessage());
    }

    @OnMessage
    public void onMessage(Session session, String payload, @PathParam("channelId") Long channelId, @PathParam("userId") Long userId) {
        try {
            var in = new ObjectMapper().readValue(payload, Inbound.class); // { "body": "hi" }

            // Save message via ChatService
            var out = chatService.sendMessage(userId, channelId, in.body());
            var json = new ObjectMapper().writeValueAsString(out);

            // Broadcast to everyone in the same channel only
            for (Session peer : CHANNEL_SESSIONS.getOrDefault(channelId, Set.of())) {
                peer.getBasicRemote().sendText(json);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /** Convenience single-session send (optional). */
    private static void send(Session s, String json) {
        try { s.getBasicRemote().sendText(json); } catch (IOException ignored) {}
    }
    // DTOs
    public record Inbound(String body) {}
}
