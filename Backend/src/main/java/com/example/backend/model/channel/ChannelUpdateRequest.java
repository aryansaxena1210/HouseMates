package com.example.backend.model.channel;

import com.example.backend.model.user.User;
import lombok.Getter;
import lombok.Setter;
import java.util.List;

@Getter
@Setter
public class ChannelUpdateRequest {
    Long channelId;
    String name;
    List<Long> userId;
}
