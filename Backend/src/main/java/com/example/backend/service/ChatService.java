package com.example.backend.service;

import com.example.backend.dto.MessageLineDto;
import com.example.backend.model.channel.Channel;
import com.example.backend.model.message.Message;
import com.example.backend.model.user.User;
import com.example.backend.repository.ChannelRepository;
import com.example.backend.repository.MessageRepository;
import com.example.backend.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ChatService {

    private final MessageRepository messageRepository;
    private final ChannelRepository channelRepository;
    private final UserRepository userRepository;

    public ChatService(MessageRepository messageRepository,
                       ChannelRepository channelRepository,
                       UserRepository userRepository) {
        this.messageRepository = messageRepository;
        this.channelRepository = channelRepository;
        this.userRepository = userRepository;
    }

    // DTO the tests expect
    public static record OutboundMessage(
            Long id,
            Long channelId,
            Long userId,
            String body,
            LocalDateTime dateTime
    ) {}

    // your existing method
    @Transactional(readOnly = true)
    public List<MessageLineDto> loadLines(Long channelId) {
        return messageRepository.findLinesByChannelId(channelId);
    }

    // methods used in tests
    public void MsgSave(User user, Channel channel, String body, LocalDateTime dateTime) {
        Message msg = new Message();
        msg.setUser(user);
        msg.setChannel(channel);
        msg.setBody(body);
        msg.setDateTime(dateTime);
        messageRepository.save(msg);
    }

    public void MsgDelete(Message msg) {
        messageRepository.delete(msg);
    }

    public void MsgUpdate(Message msg) {
        messageRepository.save(msg);
    }

    public List<Message> findByUserAndChannel(Long userId, Long channelId) {
        return messageRepository.findByUserIdAndChannelId(userId, channelId);
    }

    public List<Message> findByUser(User user) {
        return messageRepository.findByUser(user);
    }

    public OutboundMessage sendMessage(Long userId, Long channelId, String body) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        Channel channel = channelRepository.findById(channelId)
                .orElseThrow(() -> new IllegalArgumentException("Channel not found"));

        Message msg = new Message();
        msg.setUser(user);
        msg.setChannel(channel);
        msg.setBody(body);
        msg.setDateTime(LocalDateTime.now());

        msg = messageRepository.save(msg);

        // ✅ lastMessage is a LocalDateTime on Channel
        channel.setLastMessage(msg.getDateTime());
        channelRepository.save(channel);

        return new OutboundMessage(
                msg.getId(),
                channel.getId(),
                user.getId(),
                msg.getBody(),
                msg.getDateTime()
        );
    }
}
