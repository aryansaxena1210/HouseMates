package com.example.backend.repository;

import com.example.backend.model.channel.Channel;
import com.example.backend.model.event.Event;
import com.example.backend.model.message.Message;
import com.example.backend.model.user.User;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MessageRepository extends JpaRepository<Message, Long>{
    List<Message> findByUser(User user);

    List<Message> findByChannel(Channel channel);

    List<Message> findByUserAndChannel(User user, Channel channel);
}
