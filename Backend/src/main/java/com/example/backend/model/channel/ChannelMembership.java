package com.example.backend.model.channel;

import com.example.backend.model.channel.Channel;
import com.example.backend.model.user.Role;
import com.example.backend.model.user.User;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import lombok.Getter; import lombok.Setter;

import java.time.LocalDateTime;

@Getter @Setter
@Entity
@Table(
        name = "channel_membership",
        uniqueConstraints = @UniqueConstraint(columnNames = {"channel_id","user_id"}),
        indexes = {
                @Index(name="idx_membership_user", columnList="user_id"),
                @Index(name="idx_membership_channel", columnList="channel_id")
        }
)
public class ChannelMembership {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "channel_id", nullable = false)
    @JsonManagedReference("membership-channel")
    private Channel channel;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    @JsonManagedReference("membership-user")
    private User user;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role = Role.MEMBER;       // OWNER, ADMIN, MEMBER, etc.

    @Column(nullable = false)
    private LocalDateTime joinedAt = LocalDateTime.now();

    private LocalDateTime lastReadMessage;        // or LocalDateTime lastReadAt
    private boolean muted = false;

}
