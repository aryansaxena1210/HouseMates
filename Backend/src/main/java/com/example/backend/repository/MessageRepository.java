package com.example.backend.repository;

import com.example.backend.dto.MessageLineDto;
import com.example.backend.model.channel.Channel;
import com.example.backend.model.message.Message;
import com.example.backend.model.user.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface MessageRepository extends JpaRepository<Message, Long>{
    List<Message> findByUser(User user);

    List<Message> findByChannelId(Long channel);

    List<Message> findByUserAndChannel(User user, Channel channel);

    List<Message> findByUserIdAndChannelId(Long user_id, Long channel_id);

    @Query("""
  select new com.example.backend.dto.MessageLineDto(u.name, m.body)
  from Message m
  join m.user u
  where m.channel.id = :channelId
  order by m.dateTime asc
""")
    List<MessageLineDto> findLinesByChannelId(@Param("channelId") Long channelId);
}
