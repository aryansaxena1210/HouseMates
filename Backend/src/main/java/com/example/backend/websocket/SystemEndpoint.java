package com.example.backend.websocket;

import jakarta.websocket.*;
import jakarta.websocket.server.ServerEndpoint;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * App-wide system events. Clients should keep this socket open app-wide.
 * Connect to: ws://<host>:<port>/system/1
 */
@ServerEndpoint("/system/1")
@Component
public class SystemEndpoint {
    private static final Logger log = LoggerFactory.getLogger(SystemEndpoint.class);
    private static final Set<Session> SESSIONS = ConcurrentHashMap.newKeySet();

    @OnOpen
    public void onOpen(Session session) {
        SESSIONS.add(session);
        log.info("[system:onOpen] {}", session.getId());
        // Optional: send initial state
        // send(session, "{\"type\":\"HELLO\",\"channel\":\"SYSTEM\"}");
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
        // Typically ignore or require auth; this channel is generally server→client.
        log.info("[system:onMessage from client] {}", msg);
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
