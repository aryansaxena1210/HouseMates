package com.example.backend.websocket;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.ArrayList;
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
import com.example.backend.service.ChatService;
import jakarta.websocket.*;
import jakarta.websocket.server.PathParam;
import jakarta.websocket.server.ServerEndpoint;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@ServerEndpoint("/chat/{channelId}/{userId}")
@Component
public class ChatServer {
    private static final Logger logger = LoggerFactory.getLogger(ChatServer.class);

    private static final Map<Session, Long> sessionUserMap = new ConcurrentHashMap<>();
    private static final Map<Long, Session> userSessionMap = new ConcurrentHashMap<>();
    private static final Map<Session, Long> sessionChannelMap = new ConcurrentHashMap<>();
    private static final Map<Long, Session> channelSessionMap = new ConcurrentHashMap<>();

    private UserRepository userRepository;
    private ChannelRepository channelRepository;
    private ChannelMembershipRepository channelMembershipRepository;
    private MessageRepository messageRepository;
    private ChatService chatService;   // ✅ new field

    public ChatServer() { }

    @OnOpen
    public void onOpen(Session session,
                       @PathParam("channelId") Long channelId,
                       @PathParam("userId") Long userId) throws IOException {

        // Reject new connections during maintenance
        MaintenanceState ms = SpringContext.getBean(MaintenanceState.class);
        if (ms.isOn()) {
            try {
                session.getBasicRemote().sendText("Maintenance is currently on, please try again later.");
            } catch (IOException ignore) {}
            session.close(new CloseReason(CloseReason.CloseCodes.SERVICE_RESTART, "Maintenance"));
            return;
        }

        if (this.userRepository == null) {
            this.userRepository = SpringContext.getBean(UserRepository.class);
            this.channelRepository = SpringContext.getBean(ChannelRepository.class);
            this.channelMembershipRepository = SpringContext.getBean(ChannelMembershipRepository.class);
            this.messageRepository = SpringContext.getBean(MessageRepository.class);

            // ✅ ChatService is optional: don’t blow up if not present / not mocked
            try {
                this.chatService = SpringContext.getBean(ChatService.class);
            } catch (Exception e) {
                logger.info("ChatService bean not available, skipping history load");
                this.chatService = null;
            }
        }

        // if user is already connected
        if (userSessionMap.containsKey(userId)) {
            session.getBasicRemote().sendText("Username already exists");
            session.close();
            return;
        }

        sessionUserMap.put(session, userId);
        userSessionMap.put(userId, session);

        sessionChannelMap.put(session, channelId);
        channelSessionMap.put(channelId, session);

        ChannelMembership channelMembership =
                channelMembershipRepository.findByChannelIdAndUserId(channelId, userId).orElse(null);
        if (channelMembership == null) {
            session.close();
            return;
        }

        channelMembership.setLastReadMessage(LocalDateTime.now());

        User user = userRepository.findById(userId).orElse(null);

        // ✅ Safely try to send history if ChatService exists
        if (chatService != null) {
            try {
                var lines = chatService.loadLines(channelId);   // DTOs
                for (var line : lines) {
                    sendMessageToParticularUser(userId, line.userName() + " " + line.body());
                }
            } catch (Exception e) {
                logger.info("Failed to load history: " + e.getMessage());
            }
        }

        sendMessageToParticularUser(userId, "Welcome " + (user != null ? user.getName() : "User#" + userId));
    }

    @OnMessage
    public void onMessage(Session session, String message) throws IOException {
        if (SpringContext.getBean(MaintenanceState.class).isOn()) {
            session.close(new CloseReason(
                    CloseReason.CloseCodes.SERVICE_RESTART, "Maintenance"));
            return;
        }

        Long userId = sessionUserMap.get(session);
        Long channelId = sessionChannelMap.get(session);

        User user = userRepository.findById(userId).orElse(null);
        Channel channel = channelRepository.findById(channelId).orElse(null);
        ChannelMembership channelMembership =
                channelMembershipRepository.findByChannelIdAndUserId(channelId, userId).orElse(null);

        logger.info("[onMessage] " + userId + ": " + message);

        //idk
        if (channel == null || channelMembership == null || user == null) {
            throw new RuntimeException("Invalid channel, user or membership");
        }

        Message m = new Message();
        m.setBody(message);
        m.setChannel(channel);
        m.setUser(user);
        m.setDateTime(LocalDateTime.now());

        messageRepository.save(m);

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
        broadcast(name + " disconnected", session);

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
        logger.info("[onError]" + name + ": " +
                (throwable != null ? throwable.getMessage() : "null"));
    }

    private void sendMessageToParticularUser(Long id, String message) {
        try {
            Session s = userSessionMap.get(id);
            if (s != null && s.isOpen()) {
                s.getBasicRemote().sendText(message);
            }
        } catch (IOException e) {
            logger.info("[DM Exception] " + e.getMessage());
        }
    }

    private void broadcast(String message, Session from) {
        sessionUserMap.forEach((session, user) -> {
            if (session != from) {
                try {
                    if (session.isOpen()) {
                        session.getBasicRemote().sendText(message);
                    }
                } catch (IOException e) {
                    logger.info("[Broadcast Exception] " + e.getMessage());
                }
            }
        });
    }

    public static void disconnectAll(String reason) {
        CloseReason cr = new CloseReason(CloseReason.CloseCodes.SERVICE_RESTART, reason);
        for (Session s : new ArrayList<>(sessionUserMap.keySet())) {
            try {
                if (s.isOpen()) s.close(cr);
            } catch (IOException ignored) {}
        }
        sessionUserMap.clear();
        userSessionMap.clear();
        sessionChannelMap.clear();   // ✅ clean everything
        channelSessionMap.clear();
    }
}
