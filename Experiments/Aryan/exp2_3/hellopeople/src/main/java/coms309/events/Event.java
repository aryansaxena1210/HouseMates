package coms309.events;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class Event {
    private String name;
    private int id;
    private int clubId;
    private String contactEmail;
}


