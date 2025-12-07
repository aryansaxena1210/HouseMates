package com.example.backend.test_server;

import com.example.backend.model.channel.Channel;
import com.example.backend.model.channel.ChannelMembership;
import com.example.backend.model.message.Message;
import com.example.backend.model.user.User;
import com.example.backend.repository.ChannelMembershipRepository;
import com.example.backend.repository.ChannelRepository;
import com.example.backend.repository.MessageRepository;
import com.example.backend.repository.UserRepository;
import com.example.backend.websocket.ChatServer;
import com.example.backend.websocket.MaintenanceState;
import com.example.backend.websocket.SpringContext;
import jakarta.websocket.CloseReason;
import jakarta.websocket.RemoteEndpoint;
import jakarta.websocket.Session;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

public class ChatServerTest {

    @BeforeEach
    void resetConnections() {
        // clean out any previous sessions from static maps
        ChatServer.disconnectAll("reset");
    }

    @Test
    void onOpen_maintenanceOn_rejectsConnection() throws Exception {
        ChatServer server = new ChatServer();
        Session session = mock(Session.class);
        RemoteEndpoint.Basic basic = mock(RemoteEndpoint.Basic.class);
        when(session.getBasicRemote()).thenReturn(basic);
        when(session.isOpen()).thenReturn(true);

        try (MockedStatic<SpringContext> springCtx = mockStatic(SpringContext.class)) {
            MaintenanceState ms = mock(MaintenanceState.class);
            when(ms.isOn()).thenReturn(true);
            springCtx.when(() -> SpringContext.getBean(MaintenanceState.class)).thenReturn(ms);

            server.onOpen(session, 1L, 2L);
        }

        verify(basic).sendText("Maintenance is currently on, please try again later.");
        verify(session).close(any(CloseReason.class));
    }

    @Test
    void onOpen_success_registersSessionAndSendsWelcome() throws Exception {
        ChatServer server = new ChatServer();
        Session session = mock(Session.class);
        RemoteEndpoint.Basic basic = mock(RemoteEndpoint.Basic.class);
        when(session.getBasicRemote()).thenReturn(basic);
        when(session.isOpen()).thenReturn(true);

        try (MockedStatic<SpringContext> springCtx = mockStatic(SpringContext.class)) {
            MaintenanceState ms = mock(MaintenanceState.class);
            when(ms.isOn()).thenReturn(false);

            UserRepository userRepo = mock(UserRepository.class);
            ChannelRepository channelRepo = mock(ChannelRepository.class);
            ChannelMembershipRepository cmRepo = mock(ChannelMembershipRepository.class);
            MessageRepository msgRepo = mock(MessageRepository.class);

            springCtx.when(() -> SpringContext.getBean(MaintenanceState.class)).thenReturn(ms);
            springCtx.when(() -> SpringContext.getBean(UserRepository.class)).thenReturn(userRepo);
            springCtx.when(() -> SpringContext.getBean(ChannelRepository.class)).thenReturn(channelRepo);
            springCtx.when(() -> SpringContext.getBean(ChannelMembershipRepository.class)).thenReturn(cmRepo);
            springCtx.when(() -> SpringContext.getBean(MessageRepository.class)).thenReturn(msgRepo);

            ChannelMembership membership = new ChannelMembership();
            when(cmRepo.findByChannelIdAndUserId(100L, 200L)).thenReturn(Optional.of(membership));

            User user = new User();
            user.setName("Nick");
            when(userRepo.findById(200L)).thenReturn(Optional.of(user));

            server.onOpen(session, 100L, 200L);
        }

        verify(basic).sendText("Welcome Nick");
    }

    @Test
    void onOpen_duplicateUserId_closesSecondSession() throws Exception {
        ChatServer server = new ChatServer();

        Session firstSession = mock(Session.class);
        RemoteEndpoint.Basic firstBasic = mock(RemoteEndpoint.Basic.class);
        when(firstSession.getBasicRemote()).thenReturn(firstBasic);
        when(firstSession.isOpen()).thenReturn(true);

        Session secondSession = mock(Session.class);
        RemoteEndpoint.Basic secondBasic = mock(RemoteEndpoint.Basic.class);
        when(secondSession.getBasicRemote()).thenReturn(secondBasic);
        when(secondSession.isOpen()).thenReturn(true);

        try (MockedStatic<SpringContext> springCtx = mockStatic(SpringContext.class)) {
            MaintenanceState ms = mock(MaintenanceState.class);
            when(ms.isOn()).thenReturn(false);

            UserRepository userRepo = mock(UserRepository.class);
            ChannelRepository channelRepo = mock(ChannelRepository.class);
            ChannelMembershipRepository cmRepo = mock(ChannelMembershipRepository.class);
            MessageRepository msgRepo = mock(MessageRepository.class);

            springCtx.when(() -> SpringContext.getBean(MaintenanceState.class)).thenReturn(ms);
            springCtx.when(() -> SpringContext.getBean(UserRepository.class)).thenReturn(userRepo);
            springCtx.when(() -> SpringContext.getBean(ChannelRepository.class)).thenReturn(channelRepo);
            springCtx.when(() -> SpringContext.getBean(ChannelMembershipRepository.class)).thenReturn(cmRepo);
            springCtx.when(() -> SpringContext.getBean(MessageRepository.class)).thenReturn(msgRepo);

            ChannelMembership membership = new ChannelMembership();
            when(cmRepo.findByChannelIdAndUserId(1L, 1L)).thenReturn(Optional.of(membership));

            User user = new User();
            user.setName("Nick");
            when(userRepo.findById(1L)).thenReturn(Optional.of(user));

            // first connection
            server.onOpen(firstSession, 1L, 1L);
            // second connection with same user id should be rejected
            server.onOpen(secondSession, 1L, 1L);
        }

        verify(secondBasic).sendText("Username already exists");
        verify(secondSession).close();
    }

    @Test
    void onMessage_maintenanceTurnedOnAfterConnect_closesSession() throws Exception {
        ChatServer server = new ChatServer();
        Session session = mock(Session.class);
        RemoteEndpoint.Basic basic = mock(RemoteEndpoint.Basic.class);
        when(session.getBasicRemote()).thenReturn(basic);
        when(session.isOpen()).thenReturn(true);

        // First open normally
        try (MockedStatic<SpringContext> springCtx = mockStatic(SpringContext.class)) {
            MaintenanceState ms = mock(MaintenanceState.class);
            when(ms.isOn()).thenReturn(false);

            UserRepository userRepo = mock(UserRepository.class);
            ChannelRepository channelRepo = mock(ChannelRepository.class);
            ChannelMembershipRepository cmRepo = mock(ChannelMembershipRepository.class);
            MessageRepository msgRepo = mock(MessageRepository.class);

            springCtx.when(() -> SpringContext.getBean(MaintenanceState.class)).thenReturn(ms);
            springCtx.when(() -> SpringContext.getBean(UserRepository.class)).thenReturn(userRepo);
            springCtx.when(() -> SpringContext.getBean(ChannelRepository.class)).thenReturn(channelRepo);
            springCtx.when(() -> SpringContext.getBean(ChannelMembershipRepository.class)).thenReturn(cmRepo);
            springCtx.when(() -> SpringContext.getBean(MessageRepository.class)).thenReturn(msgRepo);

            ChannelMembership membership = new ChannelMembership();
            when(cmRepo.findByChannelIdAndUserId(1L, 1L)).thenReturn(Optional.of(membership));

            User u = new User();
            u.setName("Nick");
            when(userRepo.findById(1L)).thenReturn(Optional.of(u));

            server.onOpen(session, 1L, 1L);
        }

        // Now maintenance ON when sending message
        try (MockedStatic<SpringContext> springCtx2 = mockStatic(SpringContext.class)) {
            MaintenanceState ms = mock(MaintenanceState.class);
            when(ms.isOn()).thenReturn(true);
            springCtx2.when(() -> SpringContext.getBean(MaintenanceState.class)).thenReturn(ms);

            server.onMessage(session, "hello");
        }

        verify(session).close(any(CloseReason.class));
    }

    @Test
    void onMessage_validMessage_persistsAndBroadcasts() throws Exception {
        ChatServer server = new ChatServer();
        Session session = mock(Session.class);
        RemoteEndpoint.Basic basic = mock(RemoteEndpoint.Basic.class);
        when(session.getBasicRemote()).thenReturn(basic);
        when(session.isOpen()).thenReturn(true);

        UserRepository userRepo = mock(UserRepository.class);
        ChannelRepository channelRepo = mock(ChannelRepository.class);
        ChannelMembershipRepository cmRepo = mock(ChannelMembershipRepository.class);
        MessageRepository msgRepo = mock(MessageRepository.class);
        MaintenanceState ms = mock(MaintenanceState.class);
        when(ms.isOn()).thenReturn(false);

        // Open connection
        try (MockedStatic<SpringContext> springCtx = mockStatic(SpringContext.class)) {
            springCtx.when(() -> SpringContext.getBean(MaintenanceState.class)).thenReturn(ms);
            springCtx.when(() -> SpringContext.getBean(UserRepository.class)).thenReturn(userRepo);
            springCtx.when(() -> SpringContext.getBean(ChannelRepository.class)).thenReturn(channelRepo);
            springCtx.when(() -> SpringContext.getBean(ChannelMembershipRepository.class)).thenReturn(cmRepo);
            springCtx.when(() -> SpringContext.getBean(MessageRepository.class)).thenReturn(msgRepo);

            ChannelMembership membership = new ChannelMembership();
            when(cmRepo.findByChannelIdAndUserId(1L, 1L)).thenReturn(Optional.of(membership));

            User user = new User();
            user.setId(1L);
            user.setName("Nick");
            when(userRepo.findById(1L)).thenReturn(Optional.of(user));

            Channel channel = new Channel();
            channel.setId(1L);
            when(channelRepo.findById(1L)).thenReturn(Optional.of(channel));

            server.onOpen(session, 1L, 1L);
        }

        when(msgRepo.save(any(Message.class))).thenAnswer(inv -> {
            Message m = inv.getArgument(0);
            m.setId(10L);
            return m;
        });
        when(cmRepo.findByChannelIdAndUserId(1L, 1L))
                .thenReturn(Optional.of(new ChannelMembership()));

        // send message (maintenance still off)
        try (MockedStatic<SpringContext> springCtx2 = mockStatic(SpringContext.class)) {
            springCtx2.when(() -> SpringContext.getBean(MaintenanceState.class)).thenReturn(ms);
            when(ms.isOn()).thenReturn(false);
            server.onMessage(session, "hello world");
        }

        verify(msgRepo).save(any(Message.class));
        verify(cmRepo).save(any(ChannelMembership.class));
        verify(basic, atLeastOnce()).sendText("Nick: hello world");
    }

    @Test
    void onMessage_invalidEntities_throwsRuntimeException() throws Exception {
        ChatServer server = new ChatServer();
        Session session = mock(Session.class);
        RemoteEndpoint.Basic basic = mock(RemoteEndpoint.Basic.class);
        when(session.getBasicRemote()).thenReturn(basic);
        when(session.isOpen()).thenReturn(true);

        UserRepository userRepo = mock(UserRepository.class);
        ChannelRepository channelRepo = mock(ChannelRepository.class);
        ChannelMembershipRepository cmRepo = mock(ChannelMembershipRepository.class);
        MessageRepository msgRepo = mock(MessageRepository.class);
        MaintenanceState ms = mock(MaintenanceState.class);
        when(ms.isOn()).thenReturn(false);

        // Open connection with membership but user later "disappears"
        try (MockedStatic<SpringContext> springCtx = mockStatic(SpringContext.class)) {
            springCtx.when(() -> SpringContext.getBean(MaintenanceState.class)).thenReturn(ms);
            springCtx.when(() -> SpringContext.getBean(UserRepository.class)).thenReturn(userRepo);
            springCtx.when(() -> SpringContext.getBean(ChannelRepository.class)).thenReturn(channelRepo);
            springCtx.when(() -> SpringContext.getBean(ChannelMembershipRepository.class)).thenReturn(cmRepo);
            springCtx.when(() -> SpringContext.getBean(MessageRepository.class)).thenReturn(msgRepo);

            ChannelMembership membership = new ChannelMembership();
            when(cmRepo.findByChannelIdAndUserId(1L, 1L)).thenReturn(Optional.of(membership));

            User user = new User();
            user.setId(1L);
            user.setName("Nick");
            when(userRepo.findById(1L)).thenReturn(Optional.of(user));

            Channel channel = new Channel();
            channel.setId(1L);
            when(channelRepo.findById(1L)).thenReturn(Optional.of(channel));

            server.onOpen(session, 1L, 1L);
        }

        // Now simulate invalid state: userRepo/channelRepo/cmRepo return null/empty
        when(userRepo.findById(1L)).thenReturn(Optional.empty());
        when(channelRepo.findById(1L)).thenReturn(Optional.empty());
        when(cmRepo.findByChannelIdAndUserId(1L, 1L)).thenReturn(Optional.empty());

        try (MockedStatic<SpringContext> springCtx2 = mockStatic(SpringContext.class)) {
            springCtx2.when(() -> SpringContext.getBean(MaintenanceState.class)).thenReturn(ms);
            when(ms.isOn()).thenReturn(false);

            assertThrows(RuntimeException.class,
                    () -> server.onMessage(session, "test"));
        }
    }

    @Test
    void onError_logsWithoutThrowing() {
        ChatServer server = new ChatServer();
        Session session = mock(Session.class);
        // We don't assert logger output, just ensure no exception is thrown
        server.onError(session, new RuntimeException("boom"));
    }

    @Test
    void disconnectAll_closesAllSessionsAndClears() throws Exception {
        ChatServer server = new ChatServer();
        Session session = mock(Session.class);
        RemoteEndpoint.Basic basic = mock(RemoteEndpoint.Basic.class);
        when(session.getBasicRemote()).thenReturn(basic);
        when(session.isOpen()).thenReturn(true);

        // Minimal SpringContext setup to allow onOpen
        try (MockedStatic<SpringContext> springCtx = mockStatic(SpringContext.class)) {
            MaintenanceState ms = mock(MaintenanceState.class);
            when(ms.isOn()).thenReturn(false);

            UserRepository userRepo = mock(UserRepository.class);
            ChannelRepository channelRepo = mock(ChannelRepository.class);
            ChannelMembershipRepository cmRepo = mock(ChannelMembershipRepository.class);
            MessageRepository msgRepo = mock(MessageRepository.class);

            springCtx.when(() -> SpringContext.getBean(MaintenanceState.class)).thenReturn(ms);
            springCtx.when(() -> SpringContext.getBean(UserRepository.class)).thenReturn(userRepo);
            springCtx.when(() -> SpringContext.getBean(ChannelRepository.class)).thenReturn(channelRepo);
            springCtx.when(() -> SpringContext.getBean(ChannelMembershipRepository.class)).thenReturn(cmRepo);
            springCtx.when(() -> SpringContext.getBean(MessageRepository.class)).thenReturn(msgRepo);

            ChannelMembership membership = new ChannelMembership();
            when(cmRepo.findByChannelIdAndUserId(1L, 1L)).thenReturn(Optional.of(membership));

            User user = new User();
            user.setId(1L);
            user.setName("Nick");
            when(userRepo.findById(1L)).thenReturn(Optional.of(user));

            server.onOpen(session, 1L, 1L);
        }

        ChatServer.disconnectAll("bye");

        verify(session).close(any(CloseReason.class));
    }
}
