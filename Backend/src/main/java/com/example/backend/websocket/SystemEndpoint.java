package com.example.backend.websocket;

import com.example.backend.model.channel.Channel;
import com.example.backend.repository.ChannelRepository;
import com.example.backend.repository.MessageRepository;
import jakarta.websocket.*;
import jakarta.websocket.server.PathParam;
import jakarta.websocket.server.ServerEndpoint;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.PathVariable;

import java.io.IOException;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * App-wide system events. Clients should keep this socket open app-wide.
 * Connect to: ws://<host>:<port>/system/1
 */
@ServerEndpoint("/ws/{channelId}/{userId}")
@Component
public class SystemEndpoint {

    private static final Logger log = LoggerFactory.getLogger(SystemEndpoint.class);
    private static final Set<Session> SESSIONS = ConcurrentHashMap.newKeySet();
    private MessageRepository messageRepository;
    private ChannelRepository channelRepository;

    @OnOpen
    public void onOpen(Session session, @PathParam("channelId") Long channelId, @PathParam("userId") Long userId) throws IOException {
        SESSIONS.add(session);
        log.info("[system:onOpen] {}", session.getId());
        broadcast(messageRepository.findByChannel(channelRepository.findById(channelId)).toString());
    }

    @OnClose
    public void onClose(Session session) {
        SESSIONS.remove(session);
        log.info("[system:onClose] {}", session.getId());
    }

    @OnError
    public void onError(Session session, Throwable t) {
        log.warn("[system:onError] {} {}", session != null ? session.getId() : "-", t.getMessage());
    }

    @OnMessage
    public void onMessage(Session session, String msg) {
        log.info("[system:onMessage from client] {}", msg);
        broadcast(msg);

    }

    /** Broadcast JSON text to all connected clients. */
    public static void broadcast(String json) {
        for (Session s : SESSIONS) {
            if (s.isOpen()) {
                try { s.getBasicRemote().sendText(json); }
                catch (IOException ignored) {}
            }
        }
    }

    /** Convenience single-session send (optional). */
    private static void send(Session s, String json) {
        try { s.getBasicRemote().sendText(json); } catch (IOException ignored) {}
    }
}
