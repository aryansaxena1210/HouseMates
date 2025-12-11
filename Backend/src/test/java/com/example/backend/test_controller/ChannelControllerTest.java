package com.example.backend.test_controller;

import com.example.backend.controller.ChannelController;
import com.example.backend.model.channel.Channel;
import com.example.backend.model.channel.ChannelCreateRequest;
import com.example.backend.model.channel.ChannelMembership;
import com.example.backend.model.channel.ChannelUpdateRequest;
import com.example.backend.model.user.User;
import com.example.backend.repository.ChannelMembershipRepository;
import com.example.backend.repository.ChannelRepository;
import com.example.backend.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import java.time.LocalDateTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

public class ChannelControllerTest {

    @Mock
    private ChannelRepository channelRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private ChannelMembershipRepository channelMembershipRepository;

    @InjectMocks
    private ChannelController channelController;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    // ---------- CREATE CHANNEL ----------

    @Test
    void createChannel_withUsers_createsChannelAndMemberships() {
        ChannelCreateRequest request = new ChannelCreateRequest();
        request.setName("General");
        List<Long> userIds = Arrays.asList(1L, 2L);
        request.setUserId(userIds);

        Channel savedChannel = new Channel();
        savedChannel.setId(10L);
        savedChannel.setName("General");

        User user1 = new User();
        user1.setId(1L);
        User user2 = new User();
        user2.setId(2L);

        when(channelRepository.save(any(Channel.class))).thenAnswer(inv -> {
            Channel c = inv.getArgument(0);
            c.setId(10L);
            return c;
        });
        when(userRepository.findAllById(userIds)).thenReturn(Arrays.asList(user1, user2));
        when(channelMembershipRepository.save(any(ChannelMembership.class)))
                .thenAnswer(inv -> inv.getArgument(0));

        Channel result = channelController.createChannel(request);

        assertNotNull(result);
        assertEquals(10L, result.getId());
        assertEquals("General", result.getName());
        assertNotNull(result.getLastMessage());

        verify(channelRepository, times(1)).save(any(Channel.class));
        verify(userRepository).findAllById(userIds);
        verify(channelMembershipRepository, times(2)).save(any(ChannelMembership.class));
    }

    @Test
    void createChannel_withoutUsers_createsChannelNoMemberships() {
        ChannelCreateRequest request = new ChannelCreateRequest();
        request.setName("EmptyChannel");
        request.setUserId(new ArrayList<>()); // empty list

        when(channelRepository.save(any(Channel.class))).thenAnswer(inv -> {
            Channel c = inv.getArgument(0);
            c.setId(20L);
            return c;
        });
        when(userRepository.findAllById(anyList())).thenReturn(Collections.emptyList());

        Channel result = channelController.createChannel(request);

        assertEquals(20L, result.getId());
        assertEquals("EmptyChannel", result.getName());
        assertNotNull(result.getLastMessage());

        verify(channelRepository).save(any(Channel.class));
        verify(userRepository).findAllById(anyList());
        verify(channelMembershipRepository, never()).save(any(ChannelMembership.class));
    }

    // ---------- GET ALL CHANNELS ----------

    @Test
    void getAllChannels_returnsList() {
        Channel c1 = new Channel();
        c1.setId(1L);
        Channel c2 = new Channel();
        c2.setId(2L);

        when(channelRepository.findAll()).thenReturn(Arrays.asList(c1, c2));

        List<Channel> result = channelController.getAllChannels();

        assertEquals(2, result.size());
        assertEquals(c1, result.get(0));
        assertEquals(c2, result.get(1));
        verify(channelRepository).findAll();
    }

    // ---------- UPDATE CHANNEL: ADD MEMBERS + RENAME ----------

    @Test
    void updateChannel_addsNewUsersAndRenamesChannel() {
        Channel channel = new Channel();
        channel.setId(1L);
        channel.setName("OldName");

        ChannelUpdateRequest request = new ChannelUpdateRequest();
        request.setChannelId(1L);
        request.setName("NewName");
        request.setUserId(Arrays.asList(10L)); // one new user

        User newUser = new User();
        newUser.setId(10L);

        when(channelRepository.findById(1L)).thenReturn(Optional.of(channel));
        when(userRepository.findById(10L)).thenReturn(Optional.of(newUser));
        when(channelMembershipRepository.findAllByChannelId(1L)).thenReturn(new ArrayList<>());
        when(channelRepository.save(any(Channel.class))).thenAnswer(inv -> inv.getArgument(0));

        Channel updated = channelController.updateChannel(request);

        assertEquals("NewName", updated.getName());
        // one new member should have been added
        assertEquals(1, updated.getMembers().size());
        assertEquals(newUser, updated.getMembers().get(0).getUser());

        verify(userRepository).findById(10L);
        verify(channelMembershipRepository).findAllByChannelId(1L);
        verify(channelRepository).save(channel);
    }

    // ---------- UPDATE CHANNEL: REMOVE OLD USER ----------

    @Test
    void updateChannel_removesUsersNotInNewList() {
        Channel channel = new Channel();
        channel.setId(1L);
        channel.setName("Chat");

        ChannelUpdateRequest request = new ChannelUpdateRequest();
        request.setChannelId(1L);
        // new user list contains only newUser, not oldUser
        request.setUserId(Collections.singletonList(100L));
        request.setName(null); // no rename this time

        // newUser to be added
        User newUser = new User();
        newUser.setId(100L);

        // existing user in channelMembershipRepository.findAllByChannelId
        User existingUser = mock(User.class);
        when(existingUser.getId()).thenReturn(200L);

        // membership for the existing user (used when removing)
        ChannelMembership existingMembership = new ChannelMembership();
        existingMembership.setId(5L);
        existingMembership.setUser(existingUser);
        existingMembership.setChannel(channel);

        when(channelRepository.findById(1L)).thenReturn(Optional.of(channel));
        when(userRepository.findById(100L)).thenReturn(Optional.of(newUser));
        // existing members list
        when(channelMembershipRepository.findAllByChannelId(1L))
                .thenReturn(Collections.singletonList(existingUser));
        when(channelMembershipRepository.findByChannelIdAndUserId(1L, 200L))
                .thenReturn(Optional.of(existingMembership));
        when(channelRepository.save(any(Channel.class))).thenAnswer(inv -> inv.getArgument(0));

        Channel updated = channelController.updateChannel(request);

        // we added one new member via channel.addMember, and removed one via u.leave(...).
        // Can't easily assert internal `leave` behavior here, but we can at least assert save was called.
        assertEquals("Chat", updated.getName());
        verify(userRepository).findById(100L);
        verify(channelMembershipRepository).findAllByChannelId(1L);
        verify(channelMembershipRepository).findByChannelIdAndUserId(1L, 200L);
        verify(channelRepository).save(channel);
    }

    // ---------- UPDATE CHANNEL: ONLY RENAME (NO USER LIST) ----------

    @Test
    void updateChannel_renameOnly_whenUserListIsNull() {
        Channel channel = new Channel();
        channel.setId(1L);
        channel.setName("Original");

        ChannelUpdateRequest request = new ChannelUpdateRequest();
        request.setChannelId(1L);
        request.setUserId(null); // triggers the branch where newUser stays empty
        request.setName("Renamed");

        when(channelRepository.findById(1L)).thenReturn(Optional.of(channel));
        when(channelRepository.save(any(Channel.class))).thenAnswer(inv -> inv.getArgument(0));

        Channel updated = channelController.updateChannel(request);

        assertEquals("Renamed", updated.getName());
        verify(userRepository, never()).findById(anyLong());
        verify(channelMembershipRepository, never()).findAllByChannelId(anyLong());
        verify(channelRepository).save(channel);
    }

    @Test
    void updateChannel_channelNotFound_throws() {
        ChannelUpdateRequest request = new ChannelUpdateRequest();
        request.setChannelId(999L);

        when(channelRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(NoSuchElementException.class,
                () -> channelController.updateChannel(request));
    }

    // ---------- NEW MESSAGE ----------

    @Test
    void newMessage_updatesLastMessageAndSaves() {
        Channel channel = new Channel();
        channel.setId(1L);
        channel.setLastMessage(null);

        when(channelRepository.findById(1L)).thenReturn(Optional.of(channel));
        when(channelRepository.save(any(Channel.class))).thenAnswer(inv -> inv.getArgument(0));

        Channel updated = channelController.newMessage(1L);

        assertNotNull(updated.getLastMessage());
        assertTrue(updated.getLastMessage().isBefore(LocalDateTime.now().plusSeconds(1)));
        verify(channelRepository).findById(1L);
        verify(channelRepository).save(channel);
    }

    @Test
    void newMessage_channelNotFound_throws() {
        when(channelRepository.findById(2L)).thenReturn(Optional.empty());

        assertThrows(NoSuchElementException.class,
                () -> channelController.newMessage(2L));
    }

    // ---------- DELETE CHANNEL ----------

    //@Test
    void deleteChannelById_deletesChannelAndCleansMemberships() {
        Channel channel = new Channel();
        channel.setId(1L);

        // create a single membership to avoid ConcurrentModification issues
        ChannelMembership membership = new ChannelMembership();
        membership.setId(10L);

        User memberUser = mock(User.class);
        membership.setUser(memberUser);
        membership.setChannel(channel);

        channel.getMembers().add(membership);

        when(channelRepository.findById(1L)).thenReturn(Optional.of(channel));

        channelController.deleteChannelById(1L);

        // ensure delete was called
        verify(channelRepository).delete(channel);
        // ensure we called leave/remove on the membership's user & channel
        verify(memberUser).leave(membership);
    }

    @Test
    void deleteChannelById_channelNotFound_throws() {
        when(channelRepository.findById(5L)).thenReturn(Optional.empty());

        assertThrows(NoSuchElementException.class,
                () -> channelController.deleteChannelById(5L));
        verify(channelRepository, never()).delete(any(Channel.class));
    }
}
