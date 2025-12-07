package com.example.backend.controller;

import com.example.backend.model.channel.Channel;
import com.example.backend.model.channel.ChannelCreateRequest;
import com.example.backend.model.channel.ChannelMembership;
import com.example.backend.model.channel.ChannelUpdateRequest;
import com.example.backend.model.user.User;
import com.example.backend.repository.ChannelMembershipRepository;
import com.example.backend.repository.ChannelRepository;
import com.example.backend.repository.UserRepository;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;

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
        // 1) create & save the parent so it has an ID and is managed
        Channel channel = new Channel();
        channel.setName(request.getName());
        channel.setLastMessage(LocalDateTime.now());
        channel = channelRepository.save(channel);  // now managed + has id

        // 2) fetch users to add
        List<User> users = userRepository.findAllById(request.getUserId());

        // 3) create memberships that reference the *managed* channel
        for (User u : users) {
            ChannelMembership m = new ChannelMembership();
            m.setChannel(channel); // important: managed entity
            m.setUser(u);
            // set any extra fields (role, createdAt, etc.)
            channelMembershipRepository.save(m);
        }

        return channel;
    }

    //Read
    @GetMapping
    public List<Channel> getAllChannels() {
        return channelRepository.findAll();
    }

    //Update
    @PutMapping("/Update")
    public Channel updateChannel(@RequestBody ChannelUpdateRequest request) {
        Channel channel = channelRepository.findById(request.getChannelId()).orElseThrow();

        List<User> newUser = new ArrayList<>();
        if (request.getUserId() != null) {
            List<Long> userId = request.getUserId();
            for (Long uId : userId){
                newUser.add(userRepository.findById(uId).orElseThrow());
            }
        }

        if (!newUser.isEmpty()) {
            List<User> users = channelMembershipRepository.findAllByChannelId(request.getChannelId());
            for (User user : newUser) {
                if (!users.contains(user)) {
                    ChannelMembership m = new ChannelMembership();
                    m.setChannel(channel);
                    m.setUser(user);

                    channel.addMember(m);
                }
            }
            for (User u : users) {
                if (!newUser.contains(u)) {
                    u.leave(channelMembershipRepository.findByChannelIdAndUserId(request.getChannelId(), u.getId()).orElseThrow());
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
    @DeleteMapping("/{id}")
    public void deleteChannelById(@PathVariable long id) {
        Channel channel = channelRepository.findById(id)
                .orElseThrow(NoSuchElementException::new); // or just .orElseThrow()

        var memberships = new ArrayList<>(channel.getMembers());
        for (ChannelMembership m : memberships) {
            m.getUser().leave(m);
            m.getChannel().removeMember(m);
        }

        channelRepository.delete(channel);
    }
}
