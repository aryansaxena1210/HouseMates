package com.example.demo.websocket;

import jakarta.websocket.*;
import jakarta.websocket.server.ServerEndpoint;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

import static com.example.demo.websocket.SafeExpr.evaluate;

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
@ServerEndpoint("/chat/calculator")
@Component
public class CalculateServer {

    // All currently connected sessions (thread-safe)
    private static final Set<Session> SESSIONS = ConcurrentHashMap.newKeySet();

    // server side logger
    private static final Logger log = LoggerFactory.getLogger(CalculateServer.class);

    @OnOpen
    public void onOpen(Session session) {
        SESSIONS.add(session);
        sendAsync(session, "Welcome! There are " + SESSIONS.size() + " user(s) connected.");
        broadcast("A user joined. Users online: " + SESSIONS.size());
    }

    @OnClose
    public void onClose(Session session) {
        SESSIONS.remove(session);
        sendAsync(session, "Disconnected. Users online: " + SESSIONS.size());
    }
    @OnMessage
    public void onMessage(String message, Session session) {
        String m = message == null ? "" : message.trim();

        if (m.startsWith("=")) {
            SafeExpr.Result r = evaluate(m.substring(1));
            if (r.ok) {
                sendTo(session, "[calc] " + m.substring(1).trim() + " = " + r.value);
            } else {
                sendTo(session, "[calc-error] " + r.error);
            }
            return;
        }

        String label = "user-" + shortId(session);
        broadcast(label + ": " + message);
        String tmp = "result-" + evaluate(message);
        broadcast(tmp);

    }
    @OnError
    public void onError(Session session, Throwable t) {
        log.warn("WebSocket error ({}): {}", session != null ? session.getId() : "no-session", t.getMessage());
    }

    private static void broadcast(String msg) {
        // snapshot to avoid concurrent modification during iteration
        for (Session s : SESSIONS.toArray(new Session[0])) {
            sendAsync(s, msg);
        }
    }

    private static void sendAsync(Session s, String msg) {
        if (s != null && s.isOpen()) {
            s.getAsyncRemote().sendText(msg);
        }
    }

    private static String shortId(Session s) {
        // last 4 chars of session id for readability
        String id = s.getId();
        return id.length() <= 4 ? id : id.substring(id.length() - 4);
    }

    private void sendTo(Session session, String msg) {
        if (session != null && session.isOpen()) {
            session.getAsyncRemote().sendText(msg);  // non-blocking send
        }
    }
}

