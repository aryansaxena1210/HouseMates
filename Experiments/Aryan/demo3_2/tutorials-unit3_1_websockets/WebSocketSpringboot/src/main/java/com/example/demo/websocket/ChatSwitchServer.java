package com.example.demo.websocket;

import jakarta.websocket.*;
import jakarta.websocket.server.PathParam;
import jakarta.websocket.server.ServerEndpoint;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * WebSocket chat server with two groups.
 * Users can switch between Group 1 and Group 2 using commands.
 *
 * Endpoint: ws://localhost:8080/chat/{username}
 *
 * Commands:
 * - /switch 1 : Switch to Group 1
 * - /switch 2 : Switch to Group 2
 * - @username message : Send direct message to a user
 * - Regular messages are sent to everyone in your current group
 */
@ServerEndpoint("/chat/{username}")
@Component
public class ChatSwitchServer{

    private static Map<Session, String> sessionUsernameMap = new ConcurrentHashMap<>();
    private static Map<String, Session> usernameSessionMap = new ConcurrentHashMap<>();
    private static Map<String, Integer> userGroupMap = new ConcurrentHashMap<>();

    private final Logger logger = LoggerFactory.getLogger(ChatSwitchServer.class);

    @OnOpen
    public void onOpen(Session session, @PathParam("username") String username) throws IOException {
        logger.info("[onOpen] " + username);

        // Handle duplicate username
        if (usernameSessionMap.containsKey(username)) {
            session.getBasicRemote().sendText("Username already exists");
            session.close();
            return;
        }

        // Map session and username
        sessionUsernameMap.put(session, username);
        usernameSessionMap.put(username, session);

        // Default to Group 1
        userGroupMap.put(username, 1);

        // Welcome the user
        sendMessageToUser(username, "Welcome to the chat server, " + username);
        sendMessageToUser(username, "You are in Group 1. Use /switch 2 to move to Group 2.");

        // Notify the group
        broadcastToGroup(1, "[SYSTEM] " + username + " has joined Group 1");
    }

    @OnMessage
    public void onMessage(Session session, String message) throws IOException {
        String username = sessionUsernameMap.get(session);
        int currentGroup = userGroupMap.get(username);

        logger.info("[onMessage] " + username + " (Group " + currentGroup + "): " + message);

        // Handle /switch command
        if (message.startsWith("/switch")) {
            handleSwitchCommand(session, username, message);
            return;
        }

        // Handle direct messages (@username message)
        if (message.startsWith("@")) {
            handleDirectMessage(username, message);
            return;
        }

        // Regular message - broadcast to current group only
        broadcastToGroup(currentGroup, username + ": " + message);
    }

    @OnClose
    public void onClose(Session session) throws IOException {
        String username = sessionUsernameMap.get(session);

        if (username != null) {
            int group = userGroupMap.getOrDefault(username, 1);

            logger.info("[onClose] " + username);

            // Remove user from all maps
            sessionUsernameMap.remove(session);
            usernameSessionMap.remove(username);
            userGroupMap.remove(username);

            // Notify the group
            broadcastToGroup(group, "[SYSTEM] " + username + " disconnected");
        }
    }

    @OnError
    public void onError(Session session, Throwable throwable) {
        String username = sessionUsernameMap.get(session);
        logger.error("[onError] " + username + ": " + throwable.getMessage());
    }

    /**
     * Handles the /switch command to move users between groups.
     */
    private void handleSwitchCommand(Session session, String username, String message) throws IOException {
        String[] parts = message.split("\\s+");

        if (parts.length < 2) {
            session.getBasicRemote().sendText("Usage: /switch <1|2>");
            return;
        }

        try {
            int newGroup = Integer.parseInt(parts[1]);

            if (newGroup != 1 && newGroup != 2) {
                session.getBasicRemote().sendText("Invalid group. Choose 1 or 2.");
                return;
            }

            int oldGroup = userGroupMap.get(username);

            if (oldGroup == newGroup) {
                session.getBasicRemote().sendText("You are already in Group " + newGroup);
                return;
            }

            // Switch the group
            userGroupMap.put(username, newGroup);

            // Notify old group
            broadcastToGroup(oldGroup, "[SYSTEM] " + username + " left Group " + oldGroup);

            // Notify new group
            broadcastToGroup(newGroup, "[SYSTEM] " + username + " joined Group " + newGroup);

            // Confirm to user
            session.getBasicRemote().sendText("You are now in Group " + newGroup);

            logger.info("[Switch] " + username + " moved from Group " + oldGroup + " to Group " + newGroup);

        } catch (NumberFormatException e) {
            session.getBasicRemote().sendText("Invalid group number. Use /switch 1 or /switch 2");
        }
    }

    /**
     * Handles direct messages in the format: @username message
     */
    private void handleDirectMessage(String sender, String message) {
        String[] parts = message.split("\\s+", 2);

        if (parts.length < 2) {
            sendMessageToUser(sender, "Usage: @username <message>");
            return;
        }

        String recipient = parts[0].substring(1); // Remove @
        String actualMessage = parts[1];

        if (!usernameSessionMap.containsKey(recipient)) {
            sendMessageToUser(sender, "User '" + recipient + "' not found");
            return;
        }

        // Send to recipient
        sendMessageToUser(recipient, "[DM from " + sender + "]: " + actualMessage);

        // Send confirmation to sender
        sendMessageToUser(sender, "[DM to " + recipient + "]: " + actualMessage);
    }

    /**
     * Sends a message to a specific user.
     */
    private void sendMessageToUser(String username, String message) {
        try {
            Session session = usernameSessionMap.get(username);
            if (session != null && session.isOpen()) {
                session.getBasicRemote().sendText(message);
            }
        } catch (IOException e) {
            logger.error("[DM Exception] " + e.getMessage());
        }
    }

    /**
     * Broadcasts a message to all users in a specific group.
     */
    private void broadcastToGroup(int group, String message) {
        userGroupMap.forEach((username, userGroup) -> {
            if (userGroup == group) {
                sendMessageToUser(username, message);
            }
        });
    }

    /**
     * Broadcasts a message to all connected users (both groups).
     */
    @SuppressWarnings("unused")
    private void broadcastToAll(String message) {
        sessionUsernameMap.forEach((session, username) -> {
            try {
                if (session.isOpen()) {
                    session.getBasicRemote().sendText(message);
                }
            } catch (IOException e) {
                logger.error("[Broadcast Exception] " + e.getMessage());
            }
        });
    }
}