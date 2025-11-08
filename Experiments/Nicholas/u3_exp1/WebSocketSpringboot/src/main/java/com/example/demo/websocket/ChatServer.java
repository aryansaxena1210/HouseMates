package com.example.demo.websocket;

import java.io.IOException;
import java.util.*;

import jakarta.websocket.OnClose;
import jakarta.websocket.OnError;
import jakarta.websocket.OnMessage;
import jakarta.websocket.OnOpen;
import jakarta.websocket.Session;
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

    // Store all socket session and their corresponding username
    // Two maps for the ease of retrieval by key
    private static Map < Session, String > sessionUsernameMap = new Hashtable < > ();
    private static Map < String, Session > usernameSessionMap = new Hashtable < > ();

    // message recorder
    public record ChatMessage(String username, String message) {}

    // server side logger
    private final Logger logger = LoggerFactory.getLogger(ChatServer.class);

    private static final int HISTORY_LIMIT = 100;
    private static final Deque<ChatMessage> history = new ArrayDeque<>();
    private static final Object HISTORY_LOCK = new Object();

    private final Logger msgLogger = LoggerFactory.getLogger(ChatServer.class);




    /**
     * This method is called when a new WebSocket connection is established.
     *
     * @param session represents the WebSocket session for the connected user.
     * @param username username specified in path parameter.
     */
    @OnOpen
    public void onOpen(Session session, @PathParam("username") String username) throws IOException {

        // server side log
        logger.info("[onOpen] " + username);

        // Handle the case of a duplicate username
        if (usernameSessionMap.containsKey(username)) {
            session.getBasicRemote().sendText("Username already exists");
            session.close();
        }
        else {
            // map current session with username
            sessionUsernameMap.put(session, username);

            // map current username with session
            usernameSessionMap.put(username, session);

            // send to the user joining in
            replayHistoryToUser(username);
            sendMessageToPArticularUser(username, "Welcome to the chat server, "+username);

            // send to everyone in the chat
            broadcast("User: " + username + " has Joined the Chat");
        }
    }

    private void appendHistory(String username, String msg) {
        synchronized (HISTORY_LOCK) {
            if (history.size() == HISTORY_LIMIT) {
                history.removeFirst(); // drop oldest
            }
            history.addLast(new ChatMessage(username, msg));
        }
    }

    private void replayHistoryToUser(String username) {
        List<ChatMessage> snapshot;
        System.out.println("FLAG");
        synchronized (HISTORY_LOCK) {
            snapshot = new ArrayList<>(history);
        }

        for (ChatMessage entry : snapshot) {
            String formatted = "[history] " + entry.username() + ": " + entry.message();
            sendMessageToPArticularUser(username, formatted);
            System.out.println(formatted);
        }

    }


    /**
     * Handles incoming WebSocket messages from a client.
     *
     * @param session The WebSocket session representing the client's connection.
     * @param message The message received from the client.
     */
    @OnMessage
    public void onMessage(Session session, String message) throws IOException {
        String username = sessionUsernameMap.get(session);
        logger.info("[onMessage] " + username + ": " + message);

        // check if it's a DM
        if (message.startsWith("@")) {
            String[] parts = message.trim().split("\\s+", 2);
            if (parts.length < 2) {
                sendMessageToPArticularUser(username, "[Server]: Usage: @recipient message");
                return;
            }

            String destUser = parts[0].substring(1);
            String body = parts[1];
            if (!usernameSessionMap.containsKey(destUser)) {
                sendMessageToPArticularUser(username, "[Server]: User '" + destUser + "' not online.");
                return;
            }

            String formatted = "[DM from " + username + "]: " + body;
            sendMessageToPArticularUser(destUser, formatted);
            sendMessageToPArticularUser(username, formatted);

            // Store DMs too
            appendHistory(username, "(DM to " + destUser + ") " + body);

        } else {
            String formatted = username + ": " + message;

            // Store the tuple {user, msg}
            appendHistory(username, message);

            // then broadcast to everyone
            broadcast(formatted);
        }
    }

    /**
     * Handles the closure of a WebSocket connection.
     *
     * @param session The WebSocket session that is being closed.
     */
    @OnClose
    public void onClose(Session session) throws IOException {

        // get the username from session-username mapping
        String username = sessionUsernameMap.get(session);

        // server side log
        logger.info("[onClose] " + username);

        // remove user from memory mappings
        sessionUsernameMap.remove(session);
        usernameSessionMap.remove(username);

        // send the message to chat
        broadcast(username + " disconnected");
    }

    /**
     * Handles WebSocket errors that occur during the connection.
     *
     * @param session   The WebSocket session where the error occurred.
     * @param throwable The Throwable representing the error condition.
     */
    @OnError
    public void onError(Session session, Throwable throwable) {

        // get the username from session-username mapping
        String username = sessionUsernameMap.get(session);

        // do error handling here
        logger.info("[onError]" + username + ": " + throwable.getMessage());
    }

    /**
     * Sends a message to a specific user in the chat (DM).
     *
     * @param username The username of the recipient.
     * @param message  The message to be sent.
     */
    private void sendMessageToPArticularUser(String username, String message) {
        try {
            usernameSessionMap.get(username).getBasicRemote().sendText(message);
        } catch (IOException e) {
            logger.info("[DM Exception] " + e.getMessage());
        }
    }

    /**
     * Broadcasts a message to all users in the chat.
     *
     * @param message The message to be broadcasted to all users.
     */
    private void broadcast(String message) {
        sessionUsernameMap.forEach((session, username) -> {
            try {
                session.getBasicRemote().sendText(message);
            } catch (IOException e) {
                logger.info("[Broadcast Exception] " + e.getMessage());
            }
        });
    }
}