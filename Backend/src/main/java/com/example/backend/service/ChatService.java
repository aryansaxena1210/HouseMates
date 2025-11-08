package com.example.backend.service;

import com.example.backend.model.channel.Channel;
import com.example.backend.model.message.Message;
import com.example.backend.model.user.User;
import com.example.backend.repository.ChannelRepository;
import com.example.backend.repository.MessageRepository;
import com.example.backend.repository.UserRepository;
import jakarta.transaction.Transactional;

import java.time.LocalDateTime;
import java.util.List;

public class ChatService {
    private final MessageRepository messageRepository;
    private final ChannelRepository channelRepository;
    private final UserRepository userRepository;

    public ChatService(MessageRepository messageRepository, ChannelRepository channelRepository, UserRepository userRepository) {
        this.messageRepository = messageRepository;
        this.channelRepository = channelRepository;
        this.userRepository = userRepository;
    }

    public void MsgSave(User user, Channel channel, String body, LocalDateTime dateTime) {
        Message message = new Message();
        message.setUser(user);
        message.setChannel(channel);
        message.setBody(body);
        message.setDateTime(dateTime);
        messageRepository.save(message);
    }

    public void MsgDelete(Message message) {
        messageRepository.delete(message);
    }

    public void MsgUpdate(Message message) {
        messageRepository.save(message);
    }

    public List<Message> findByUserAndChannel(Long user, Long channel) {
        return messageRepository.findByUserIdAndChannelId(user, channel);
    }


    public List<Message> findByUser(User user) {
        return messageRepository.findByUser(user);
    }

    @Transactional
    public OutboundMessage sendMessage(Long userId, Long channelId, String body) {
        // 1️⃣ Fetch the user and channel
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        Channel channel = channelRepository.findById(channelId)
                .orElseThrow(() -> new IllegalArgumentException("Channel not found"));

        // 2️⃣ Create and populate the message
        Message message = new Message();
        message.setUser(user);
        message.setChannel(channel);
        message.setBody(body);
        message.setDateTime(LocalDateTime.now());

        // 3️⃣ Save the message to the database
        messageRepository.save(message);

        // 4️⃣ Optionally update the channel’s last message time
        channel.setLastMessage(LocalDateTime.now());
        channelRepository.save(channel);

        // 5️⃣ Convert to DTO (for broadcasting)
        return new OutboundMessage(
                message.getId(),
                channelId,
                userId,
                message.getBody(),
                message.getDateTime()
        );
    }

    public record OutboundMessage(
            Long id,
            Long channelId,
            Long userId,
            String body,
            LocalDateTime dateTime
    ) {}
}

