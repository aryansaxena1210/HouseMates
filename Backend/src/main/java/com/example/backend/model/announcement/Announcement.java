package com.example.backend.model.announcement;

import com.example.backend.model.attachment.Attachment;
import com.example.backend.model.user.User;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.List;


@Getter
@Setter
@Entity
public class Announcement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String message;

    //TODO change to @one-to-one 'House house' instead of string
    Long houseId;

    @ManyToOne
    private User sender;

    private LocalDateTime timestamp = LocalDateTime.now();

    @OneToMany(fetch = FetchType.LAZY)
    @JoinColumn(name = "announcement_id")
    private List<Attachment> attachments;
}
