package com.example.demo.websocket;

import jakarta.websocket.*;
import jakarta.websocket.server.PathParam;
import jakarta.websocket.server.ServerEndpoint;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.Hashtable;
import java.util.Map;

/**
 * True one-on-one chat endpoint between two users.
 * Example URL: ws://localhost:8080/chat/private/{username1}/{username2}
 */
@ServerEndpoint("/chat/private/{username1}/{username2}")
@Component
public class TruePrivateChatServer {

    // Map to store sessions with the username
    private static Map<Session, String> sessionUsernameMap = new Hashtable<>();
    private static Map<String, Session> usernameSessionMap = new Hashtable<>();

    private final Logger logger = LoggerFactory.getLogger(TruePrivateChatServer.class);

    @OnOpen
    public void onOpen(Session session, @PathParam("username1") String username1, @PathParam("username2") String username2) throws IOException {
        logger.info("[TruePrivateChat Open] " + username1 + " and " + username2);

        // Add both users if they are not already connected
        if (!usernameSessionMap.containsKey(username1)) {
            sessionUsernameMap.put(session, username1);
            usernameSessionMap.put(username1, session);
            session.getBasicRemote().sendText("Welcome, " + username1 + "! You are now in a private chat with " + username2);
        } else if (!usernameSessionMap.containsKey(username2)) {
            sessionUsernameMap.put(session, username2);
            usernameSessionMap.put(username2, session);
            session.getBasicRemote().sendText("Welcome, " + username2 + "! You are now in a private chat with " + username1);
        } else {
            session.getBasicRemote().sendText("Both users are already connected or chat is full.");
            session.close();
        }
    }

    @OnMessage
    public void onMessage(Session session, @PathParam("username1") String username1, @PathParam("username2") String username2, String message) throws IOException {
        String sender = sessionUsernameMap.get(session);
        String receiver = sender.equals(username1) ? username2 : username1;

        if (usernameSessionMap.containsKey(receiver)) {
            sendToUser(receiver, "[Private from " + sender + "]: " + message);
            sendToUser(sender, "[Private to " + receiver + "]: " + message);
        } else {
            session.getBasicRemote().sendText("Error: Your chat partner (" + receiver + ") is not connected.");
        }
    }

    @OnClose
    public void onClose(Session session) {
        String username = sessionUsernameMap.get(session);
        logger.info("[TruePrivateChat Close] " + username);
        sessionUsernameMap.remove(session);
        usernameSessionMap.remove(username);
    }

    @OnError
    public void onError(Session session, Throwable throwable) {
        String username = sessionUsernameMap.get(session);
        logger.error("[TruePrivateChat Error] " + username + ": " + throwable.getMessage());
    }

    private void sendToUser(String username, String message) {
        try {
            usernameSessionMap.get(username).getBasicRemote().sendText(message);
        } catch (IOException e) {
            logger.error("[TruePrivateChat Send Error] " + e.getMessage());
        }
    }
}
