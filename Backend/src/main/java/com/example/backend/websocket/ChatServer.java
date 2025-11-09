package com.example.backend.websocket;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Hashtable;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import com.example.backend.model.channel.Channel;
import com.example.backend.model.channel.ChannelMembership;
import com.example.backend.model.message.Message;
import com.example.backend.model.user.User;
import com.example.backend.repository.ChannelMembershipRepository;
import com.example.backend.repository.ChannelRepository;
import com.example.backend.repository.MessageRepository;
import com.example.backend.repository.UserRepository;
import jakarta.websocket.*;
import jakarta.websocket.server.PathParam;
import jakarta.websocket.server.ServerEndpoint;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * Represents a WebSocket chat server for handling real-time communication
 * between users. Each user connects to the server using their unique
 * username.
 *
 * This class is annotated with Spring's `@ServerEndpoint` and `@Component`
 * annotations, making it a WebSocket endpoint that can handle WebSocket
 * connections at the "/chat/{username}" endpoint.
 *
 * Example URL: ws://localhost:8080/chat/username
 *
 * The server provides functionality for broadcasting messages to all connected
 * users and sending messages to specific users.
 */
@ServerEndpoint("/chat/{channelId}/{userId}")
@Component
public class ChatServer {
    private static final Logger logger = LoggerFactory.getLogger(ChatServer.class);

    // Make these concurrent-safe
    private static final Map<Session, Long> sessionUserMap = new ConcurrentHashMap<>();
    private static final Map<Long, Session> userSessionMap = new ConcurrentHashMap<>();
    private static final Map<Session, Long> sessionChannelMap = new ConcurrentHashMap<>();
    private static final Map<Long, Session> channelSessionMap = new ConcurrentHashMap<>();

    private UserRepository userRepository;
    private ChannelRepository channelRepository;
    private ChannelMembershipRepository channelMembershipRepository;
    private MessageRepository messageRepository;

    public ChatServer(){

    }

    @OnOpen
    public void onOpen(Session session, @PathParam("channelId") Long channelId, @PathParam("userId") Long userId) throws IOException {
        // Reject new connections during maintenance
        MaintenanceState ms = SpringContext.getBean(MaintenanceState.class);
        if (ms.isOn()) {
            try { session.getBasicRemote().sendText("Maintenance is currently on, please try again later."); } catch (IOException ignore) {}
            session.close(new CloseReason(CloseReason.CloseCodes.SERVICE_RESTART, "Maintenance"));
            return;
        }

        if (this.userRepository == null) {
            this.userRepository = SpringContext.getBean(UserRepository.class);
            this.channelRepository = SpringContext.getBean(ChannelRepository.class);
            this.channelMembershipRepository = SpringContext.getBean(ChannelMembershipRepository.class);
            this.messageRepository = SpringContext.getBean(MessageRepository.class);
        }

        //if user is already connected
        if (userSessionMap.containsKey(userId)) {
            session.getBasicRemote().sendText("Username already exists");
            session.close();
            return;
        }

        sessionUserMap.put(session, userId);
        userSessionMap.put(userId, session);

        sessionChannelMap.put(session, channelId);
        channelSessionMap.put(channelId, session);

        ChannelMembership channelMembership = channelMembershipRepository.findByChannelIdAndUserId(channelId, userId).orElse(null);
        if (channelMembership == null) {
            session.close();
            return;
        }

        channelMembership.setLastReadMessage(LocalDateTime.now());

        User user = userRepository.findById(userId).orElse(null);

        var chat = SpringContext.getBean(ChatService.class);

        var lines = chat.loadLines(channelId);   // already materialized DTOs
        for (var line : lines) {
            sendMessageToPArticularUser(userId, line.userName() + " " + line.body());
        }

        sendMessageToPArticularUser(userId, "Welcome " + user.getName());
    }

    @OnMessage
    public void onMessage(Session session, String message) throws IOException {
        // If maintenance toggled ON after connection, refuse chat
        if (SpringContext.getBean(MaintenanceState.class).isOn()) {
            session.close(new CloseReason(
                    CloseReason.CloseCodes.SERVICE_RESTART, "Maintenance"));
            return;
        }

        Long userId = sessionUserMap.get(session);
        Long channelId = sessionChannelMap.get(session);

        User user = userRepository.findById(userId).orElse(null);
        Channel channel = channelRepository.findById(channelId).orElse(null);
        ChannelMembership channelMembership =  channelMembershipRepository.findByChannelIdAndUserId(channelId,userId).orElse(null);

        logger.info("[onMessage] " + userId + ": " + message);

        // Direct message to a user using the format "@username <message> not yet implimented"

        if (channel == null || channelMembership == null || user == null) {
            throw new RuntimeException("Invalid channel, user or membership");
        }

        Message m = new Message();
        m.setBody(message);
        m.setChannel(channel);              // owning side
        m.setUser(user);                    // owning side
        m.setDateTime(LocalDateTime.now());

// Persist on owning side; do NOT touch channel.getMessages()/user.getMessages()
        messageRepository.save(m);

// Update membership timestamp explicitly (and persist)
        channelMembership.setLastReadMessage(LocalDateTime.now());
        channelMembershipRepository.save(channelMembership);

        broadcast(user.getName() + ": " + message, session);

    }

    @OnClose
    public void onClose(Session session) {
        Long userId = sessionUserMap.remove(session);
        if (userId != null) userSessionMap.remove(userId);
        logger.info("[onClose] " + userId);

        String name = "User#" + userId;


        broadcast(name + " disconnected",  session);
        if (userId != null) {
            User temp = userRepository.findById(userId).orElse(null);
            if (temp != null && temp.getName() != null) name = temp.getName();
        }
    }


    @OnError
    public void onError(Session session, Throwable throwable) {
        Long uid = (session != null) ? sessionUserMap.get(session) : null;
        String name = "unknown";
        if (uid != null) {
            User temp = userRepository.findById(uid).orElse(null);
            if (temp != null && temp.getName() != null) name = temp.getName();
        }
        logger.info("[onError]" + name + ": " + (throwable != null ? throwable.getMessage() : "null"));
    }

    // ---- broadcast helpers (unchanged) ----
    private void sendMessageToPArticularUser(Long id, String message) {
        try {
            userSessionMap.get(id).getBasicRemote().sendText(message);
        } catch (IOException e) {
            logger.info("[DM Exception] " + e.getMessage());
        }
    }

    private void broadcast(String message, Session from) {
        sessionUserMap.forEach((session, user) -> {
            if (session != from){
                try {
                    session.getBasicRemote().sendText(message);
                } catch (IOException e) {
                    logger.info("[Broadcast Exception] " + e.getMessage());
                }
            }
        });
    }


    // ---- NEW: kick everyone right now ----
    public static void disconnectAll(String reason) {
        // Close reason text max ~123 bytes per RFC 6455 → keep it short
        CloseReason cr = new CloseReason(CloseReason.CloseCodes.SERVICE_RESTART, reason);
        // Copy to avoid ConcurrentModification while closing
        for (Session s : new ArrayList<>(sessionUserMap.keySet())) {
            try { if (s.isOpen()) s.close(cr); } catch (IOException ignored) {}
        }
        sessionUserMap.clear();
        userSessionMap.clear();
    }
}
