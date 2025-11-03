package com.example.backend.controller;

import com.example.backend.model.channel.Channel;
import com.example.backend.model.channel.ChannelCreateRequest;
import com.example.backend.model.channel.ChannelMembership;
import com.example.backend.model.user.User;
import com.example.backend.repository.ChannelMembershipRepository;
import com.example.backend.repository.ChannelRepository;
import com.example.backend.repository.UserRepository;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/Channel")
public class ChannelController {

    private final ChannelRepository channelRepository;
    private final UserRepository userRepository;
    private final ChannelMembershipRepository channelMembershipRepository;

    public ChannelController(ChannelRepository channelRepository, UserRepository userRepository, ChannelMembershipRepository channelMembershipRepository) {
        this.channelRepository = channelRepository;
        this.userRepository = userRepository;
        this.channelMembershipRepository = channelMembershipRepository;
    }

    //Create
    @PostMapping()
    public Channel createChannel(@RequestBody ChannelCreateRequest request) {
        Channel channel = new Channel();
        channel.setName(request.getName());
        channel.setLastMessage(LocalDateTime.now());
        for (User user : request.getUsers()) {
            ChannelMembership m = new ChannelMembership();
            m.setChannel(channel);
            m.setUser(user);

            channel.addMember(m);
            user.join(m);
        }



        return channelRepository.save(channel);
    }

    //Read
    @GetMapping
    public List<Channel> getAllChannels() {
        return channelRepository.findAll();
    }

    //Read
    @GetMapping
    public Channel getChannelById(@RequestParam long id) {
        return channelRepository.findById(id).orElseThrow();
    }

    //Update
    @PutMapping
    public Channel updateChannel(@RequestParam long id, @RequestBody ChannelCreateRequest request) {
        Channel channel = channelRepository.findById(id).orElseThrow();
        if (request.getUsers() != null) {
            List<User> users = channelMembershipRepository.findAllByChannelId(id);
            for (User user : request.getUsers()) {
                if (!users.contains(user)) {
                    ChannelMembership m = new ChannelMembership();
                    m.setChannel(channel);
                    m.setUser(user);

                    channel.addMember(m);
                }
            }
            for (User u : users) {
                if (!request.getUsers().contains(u)) {
                    u.leave(channelMembershipRepository.findByChannelIdAndUserId(id, u.getId()).orElseThrow());
                }
            }
        }

        if (request.getName() != null) {channel.setName(request.getName());}
        return channelRepository.save(channel);
    }

    //New Message
    @PutMapping
    public Channel newMessage(@RequestParam long id) {
        Channel channel = channelRepository.findById(id).orElseThrow();
        channel.setLastMessage(LocalDateTime.now());
        return channelRepository.save(channel);
    }

    //Delete
    @DeleteMapping
    public void deleteChannelById(@RequestParam long id) {
        channelRepository.deleteById(id);
    }
}
