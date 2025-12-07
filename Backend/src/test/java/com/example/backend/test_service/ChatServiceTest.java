package com.example.backend.test_service;

import com.example.backend.model.channel.Channel;
import com.example.backend.model.message.Message;
import com.example.backend.model.user.User;
import com.example.backend.repository.ChannelRepository;
import com.example.backend.repository.MessageRepository;
import com.example.backend.repository.UserRepository;
import com.example.backend.service.ChatService;
import com.example.backend.service.ChatService.OutboundMessage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class ChatServiceTest {

    @Mock
    private MessageRepository messageRepository;

    @Mock
    private ChannelRepository channelRepository;

    @Mock
    private UserRepository userRepository;

    private ChatService chatService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        chatService = new ChatService(messageRepository, channelRepository, userRepository);
    }

    @Test
    void MsgSave_savesMessageWithFields() {
        User user = new User();
        Channel channel = new Channel();
        LocalDateTime now = LocalDateTime.now();

        chatService.MsgSave(user, channel, "hello", now);

        ArgumentCaptor<Message> captor = ArgumentCaptor.forClass(Message.class);
        verify(messageRepository).save(captor.capture());
        Message saved = captor.getValue();

        assertEquals(user, saved.getUser());
        assertEquals(channel, saved.getChannel());
        assertEquals("hello", saved.getBody());
        assertEquals(now, saved.getDateTime());
    }

    @Test
    void MsgDelete_callsRepositoryDelete() {
        Message msg = new Message();
        chatService.MsgDelete(msg);
        verify(messageRepository).delete(msg);
    }

    @Test
    void MsgUpdate_callsRepositorySave() {
        Message msg = new Message();
        chatService.MsgUpdate(msg);
        verify(messageRepository).save(msg);
    }

    @Test
    void findByUserAndChannel_delegatesToRepository() {
        when(messageRepository.findByUserIdAndChannelId(1L, 2L))
                .thenReturn(Collections.singletonList(new Message()));

        List<Message> result = chatService.findByUserAndChannel(1L, 2L);

        assertEquals(1, result.size());
        verify(messageRepository).findByUserIdAndChannelId(1L, 2L);
    }

    @Test
    void findByUser_delegatesToRepository() {
        User user = new User();
        when(messageRepository.findByUser(user)).thenReturn(Collections.singletonList(new Message()));

        List<Message> result = chatService.findByUser(user);

        assertEquals(1, result.size());
        verify(messageRepository).findByUser(user);
    }

    @Test
    void sendMessage_success_createsAndSavesMessageAndUpdatesChannel() {
        Long userId = 10L;
        Long channelId = 20L;

        User user = new User();
        user.setId(userId);
        Channel channel = new Channel();
        channel.setId(channelId);

        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(channelRepository.findById(channelId)).thenReturn(Optional.of(channel));

        when(messageRepository.save(any(Message.class))).thenAnswer(inv -> {
            Message m = inv.getArgument(0);
            m.setId(100L);
            return m;
        });

        when(channelRepository.save(any(Channel.class))).thenAnswer(inv -> inv.getArgument(0));

        OutboundMessage outbound = chatService.sendMessage(userId, channelId, "hi there");

        assertNotNull(outbound);
        assertEquals(100L, outbound.id());
        assertEquals(channelId, outbound.channelId());
        assertEquals(userId, outbound.userId());
        assertEquals("hi there", outbound.body());
        assertNotNull(outbound.dateTime());

        // Ensure channel lastMessage got updated and saved
        verify(channelRepository).save(channel);
        assertNotNull(channel.getLastMessage());

        verify(messageRepository).save(any(Message.class));
    }

    @Test
    void sendMessage_userNotFound_throws() {
        when(userRepository.findById(1L)).thenReturn(Optional.empty());

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> chatService.sendMessage(1L, 2L, "msg"));

        assertEquals("User not found", ex.getMessage());
        verify(channelRepository, never()).findById(anyLong());
        verify(messageRepository, never()).save(any());
    }

    @Test
    void sendMessage_channelNotFound_throws() {
        User user = new User();
        user.setId(1L);
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(channelRepository.findById(2L)).thenReturn(Optional.empty());

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> chatService.sendMessage(1L, 2L, "msg"));

        assertEquals("Channel not found", ex.getMessage());
        verify(messageRepository, never()).save(any());
    }
}
