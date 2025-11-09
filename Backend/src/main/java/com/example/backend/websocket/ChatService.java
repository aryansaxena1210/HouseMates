package com.example.backend.websocket;

import com.example.backend.dto.MessageLineDto;
import com.example.backend.repository.MessageRepository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;

import java.util.List;

// ChatService.java
@Service
public class ChatService {
    private final MessageRepository messages;
    public ChatService(MessageRepository messages) { this.messages = messages; }

    @Transactional(readOnly = true)
    public List<MessageLineDto> loadLines(Long channelId) {
        return messages.findLinesByChannelId(channelId);
    }
}