package com.example.backend.websocket;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Hashtable;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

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
@ServerEndpoint("/chat/{username}")
@Component
public class ChatServer {
    private static final Logger logger = LoggerFactory.getLogger(ChatServer.class);

    // Make these concurrent-safe
    private static final Map<Session, String> sessionUsernameMap = new ConcurrentHashMap<>();
    private static final Map<String, Session> usernameSessionMap = new ConcurrentHashMap<>();

    @OnOpen
    public void onOpen(Session session, @PathParam("username") String username) throws IOException {
        // Reject new connections during maintenance
        MaintenanceState ms = SpringContext.getBean(MaintenanceState.class);
        if (ms.isOn()) {
            sendMessageToPArticularUser(username, "Maintenance is currently on, please try again later.");
            session.close(new CloseReason(CloseReason.CloseCodes.SERVICE_RESTART, "Maintenance"));
            return;
        }

        if (usernameSessionMap.containsKey(username)) {
            session.getBasicRemote().sendText("Username already exists");
            session.close();
            return;
        }

        sessionUsernameMap.put(session, username);
        usernameSessionMap.put(username, session);
        sendMessageToPArticularUser(username, "Welcome " + username);
        broadcast(username + " joined");
    }

    @OnMessage
    public void onMessage(Session session, String message) throws IOException {
        // If maintenance toggled ON after connection, refuse chat
        if (SpringContext.getBean(MaintenanceState.class).isOn()) {
            session.close(new CloseReason(
                    CloseReason.CloseCodes.SERVICE_RESTART, "Maintenance"));
            return;
        }

        String username = sessionUsernameMap.get(session);

        logger.info("[onMessage] " + username + ": " + message);

        // Direct message to a user using the format "@username <message>"
        if (message.startsWith("@")) {

            // split by space
            String[] split_msg =  message.split("\\s+");

            // Combine the rest of message
            StringBuilder actualMessageBuilder = new StringBuilder();
            for (int i = 1; i < split_msg.length; i++) {
                actualMessageBuilder.append(split_msg[i]).append(" ");
            }
            String destUserName = split_msg[0].substring(1);    //@username and get rid of @
            String actualMessage = actualMessageBuilder.toString();
            sendMessageToPArticularUser(destUserName, "[DM from " + username + "]: " + actualMessage);
            sendMessageToPArticularUser(username, "[DM from " + username + "]: " + actualMessage);
        }
        else { // Message to whole chat
            broadcast(username + ": " + message);
        }

    }

    @OnClose
    public void onClose(Session session) {
        String username = sessionUsernameMap.remove(session);
        if (username != null) usernameSessionMap.remove(username);

        // server side log
        logger.info("[onClose] " + username);

        // send the message to chat
        broadcast(username + " disconnected");

    }

    @OnError
    public void onError(Session session, Throwable throwable) {

        // get the username from session-username mapping
        String username = sessionUsernameMap.get(session);

        // do error handling here
        logger.info("[onError]" + username + ": " + throwable.getMessage());
    }

    // ---- broadcast helpers (unchanged) ----
    private void sendMessageToPArticularUser(String username, String message) {
        try {
            usernameSessionMap.get(username).getBasicRemote().sendText(message);
        } catch (IOException e) {
            logger.info("[DM Exception] " + e.getMessage());
        }
    }

    private void broadcast(String message) {
        sessionUsernameMap.forEach((session, username) -> {
            try {
                session.getBasicRemote().sendText(message);
            } catch (IOException e) {
                logger.info("[Broadcast Exception] " + e.getMessage());
            }
        });
    }


    // ---- NEW: kick everyone right now ----
    public static void disconnectAll(String reason) {
        // Close reason text max ~123 bytes per RFC 6455 → keep it short
        CloseReason cr = new CloseReason(CloseReason.CloseCodes.SERVICE_RESTART, reason);
        // Copy to avoid ConcurrentModification while closing
        for (Session s : new ArrayList<>(sessionUsernameMap.keySet())) {
            try { if (s.isOpen()) s.close(cr); } catch (IOException ignored) {}
        }
        sessionUsernameMap.clear();
        usernameSessionMap.clear();
    }
}
