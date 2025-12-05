package com.example.backend.model.user;

import com.example.backend.model.attachment.Attachment;
import com.example.backend.model.channel.ChannelMembership;
import com.example.backend.model.event.Event;
import com.example.backend.model.message.Message;
import com.example.backend.model.house.House;
import com.example.backend.model.payment.Payment;
import com.example.backend.model.task.Task;
import com.example.backend.model.user_permission.UserPermission;
import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@Table(name="users")
@Entity
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private String email;
    @JsonProperty("password_hash")
    private String passwordHash;

    @ManyToMany(mappedBy = "assignedUsers")
    @JsonBackReference
    private List<Task> tasks = new ArrayList<>();

    // One user -> many events (inverse side; pairs with Event.user)
    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonBackReference("user-events")   // <- back-ref: when serializing User, omit events to break the loop
    @ToString.Exclude
    private List<Event> events = new ArrayList<>();

    @ManyToOne(optional = false)
    @JsonBackReference("user-house")
    private House house;

    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @JsonBackReference("membership-user")
    private java.util.List<ChannelMembership> memberships = new java.util.ArrayList<>();

    public void join(ChannelMembership m) { memberships.add(m); m.setUser(this); }
    public void leave(ChannelMembership m) { memberships.remove(m); m.setUser(null); }

    @OneToMany(mappedBy = "user", fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    @JsonBackReference("message-user")
    @ToString.Exclude
    private List<Message> messages = new ArrayList<>();

    public void addMessage(Message m) {messages.add(m); m.setUser(this);}
    public void removeMessage(Message m) {messages.add(m); m.setUser(null);}

    @OneToMany
    @JsonBackReference("user-payment")
    List<Payment> payments;

    @OneToOne
    UserPermission permissions;

    @OneToOne
    Attachment attachment;

    private UserRole role = UserRole.MEMBER;
}