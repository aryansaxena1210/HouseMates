package com.example.backend.repository;

import com.example.backend.model.channel.ChannelMembership;
import com.example.backend.model.user.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ChannelMembershipRepository extends JpaRepository<ChannelMembership, Long> {

    boolean existsByChannelIdAndUserId(Long channelId, Long userId);

    List<User> findAllByChannelId(Long channelId);

    List<User> findAllByUserId(Long userId);

    Optional<ChannelMembership> findByChannelIdAndUserId(Long channelId, Long userId);

    List<ChannelMembership> findByUserId(Long userId);

    List<ChannelMembership> findByChannelId(Long channelId);
}
