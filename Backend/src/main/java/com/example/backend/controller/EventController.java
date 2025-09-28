package com.example.backend.controller;

import com.example.backend.model.event.Event;
import com.example.backend.repository.EventRepository;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.Optional;

@RestController
public class EventController {

    private final EventRepository eventRepository;

    public EventController(EventRepository eventRepository) {
        this.eventRepository = eventRepository;
    }

    @PostMapping("/task/create")
    public Event createEvent(@RequestBody Event event){
        return eventRepository.save(event);
    }

    @GetMapping("/task/{ID}")
    public Event getEvent(@PathVariable Long ID){
        Optional<Event> event = eventRepository.findById(ID);
        return event.orElseThrow(() -> new RuntimeException("Invalid event ID"));
    }

    @PutMapping("/task/{ID}")
    public Event updateEvent(@PathVariable Long ID, @RequestBody Event event){
        Event event1 = eventRepository.findById(ID).orElseThrow(() -> new RuntimeException("Invalid event ID"));
        if (event.getDescription().isEmpty()) event1.setDescription(event.getDescription());
        if (event.getName() != null) event1.setName(event.getName());
        if (event.getDateTime() != null) event1.setDateTime(event.getDateTime());
        if (event.getDuration() != 0) event1.setDuration(event.getDuration());
        if (event.getLocation() != null) event1.setLocation(event.getLocation());

        return eventRepository.save(event1);
    }

    @DeleteMapping("/task/{ID}")
    public void deleteEvent(@PathVariable Long ID){
        eventRepository.deleteById(ID);
    }

}
