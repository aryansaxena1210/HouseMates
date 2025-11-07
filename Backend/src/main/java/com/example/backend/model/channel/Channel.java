package com.example.backend.model.channel;

import com.example.backend.model.message.Message;
import com.example.backend.model.user.User;
import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@Entity
@Table(name = "channel")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class Channel {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, length = 20)
    private String name;
    @Column(nullable = true)
    private LocalDateTime lastMessage;

    @OneToMany(mappedBy = "channel", fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    @JsonManagedReference("message-channel")
    private List<Message> messages = new ArrayList<>();

    @OneToMany(mappedBy = "channel", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @JsonBackReference("membership-channel")
    private java.util.List<ChannelMembership> members = new java.util.ArrayList<>();

    public void addMember(ChannelMembership m) { members.add(m); m.setChannel(this); }
    public void removeMember(ChannelMembership m) { members.remove(m); m.setChannel(null); }

    public void addMessage(Message m) {messages.add(m); m.setChannel(this);}
    public void removeMessage(Message m) {messages.remove(m); m.setChannel(null);}
}
