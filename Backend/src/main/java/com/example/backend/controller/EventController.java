package com.example.backend.controller;

import com.example.backend.model.event.Event;
import com.example.backend.model.event.EventCreateRequest;
import com.example.backend.repository.EventRepository;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.Optional;

@RestController
@RequestMapping("/events")
public class EventController {

    private final EventRepository eventRepository;

    public EventController(EventRepository eventRepository) {
        this.eventRepository = eventRepository;
    }

    @PostMapping
    public Event createEvent(@RequestBody EventCreateRequest request){
        Event event = new Event();
        event.setName(request.getEventName());
        event.setDescription(request.getEventDescription());
        event.setDateTime(request.getEventDateTime());
        event.setDuration(request.getEventDuration());
        event.setLocation(request.getEventLocation());
        return eventRepository.save(event);

    }

    @GetMapping("/{ID}")
    public Event getEvent(@PathVariable Long ID){
        Optional<Event> event = eventRepository.findById(ID);
        return event.orElseThrow(() -> new RuntimeException("Invalid event ID"));
    }

    @PutMapping("/{ID}")
    public Event updateEvent(@PathVariable Long ID, @RequestBody Event event){
        Event event1 = eventRepository.findById(ID).orElseThrow(() -> new RuntimeException("Invalid event ID"));
        if (event.getDescription().isEmpty()) event1.setDescription(event.getDescription());
        if (event.getName() != null) event1.setName(event.getName());
        if (event.getDateTime() != null) event1.setDateTime(event.getDateTime());
        if (event.getDuration() != 0) event1.setDuration(event.getDuration());
        if (event.getLocation() != null) event1.setLocation(event.getLocation());

        return eventRepository.save(event1);
    }

    @DeleteMapping("/{ID}")
    public void deleteEvent(@PathVariable Long ID){
        eventRepository.deleteById(ID);
    }

}
