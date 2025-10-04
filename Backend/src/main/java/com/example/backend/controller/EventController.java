//EventController

package com.example.backend.controller;

import com.example.backend.model.event.Event;
import com.example.backend.model.event.EventCreateRequest;
import com.example.backend.model.event.EventUpdateRequest;
import com.example.backend.repository.EventRepository;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/events")
public class EventController {

    private final EventRepository eventRepository;

    public EventController(EventRepository eventRepository) {
        this.eventRepository = eventRepository;
    }

    //Create
    @PostMapping
    public Event createEvent(@RequestBody EventCreateRequest request){
        Event event = new Event();
        event.setName(request.getEventName());
        event.setDescription(request.getEventDescription());
        event.setDateTime(request.getEventDateTime());
        event.setDuration(request.getEventDuration());
        event.setLocation(request.getEventLocation());
        eventRepository.save(event);
        return event;

    }

    //Read all -suggestion by Aryan
    @GetMapping
    public List<Event> getAllEvents(){
        return eventRepository.findAll();
    }

    //Read
    @GetMapping("/{ID}")
    public Event getEvent(@PathVariable Long ID){
        Optional<Event> event = eventRepository.findById(ID);
        return event.orElseThrow(() -> new RuntimeException("Invalid event ID"));
    }

    //Update
    @PutMapping("/{ID}")
    public Event updateEvent(@PathVariable Long ID, @RequestBody EventUpdateRequest request){
        Event event = eventRepository.findById(ID).orElseThrow(() -> new RuntimeException("Invalid event ID"));

        if (!(request.getEventDescription().isEmpty())) event.setDescription(request.getEventDescription());
        if (request.getEventName() != null) event.setName(request.getEventName());
        if (request.getEventDateTime() != null) event.setDateTime(request.getEventDateTime());
        if (request.getEventDuration() != 0) event.setDuration(request.getEventDuration());
        if (request.getEventLocation() != null) event.setLocation(request.getEventLocation());
        eventRepository.save(event);
        return event;
    }

    //Delete
    @DeleteMapping("/{ID}")
    public void deleteEvent(@PathVariable Long ID){
        eventRepository.deleteById(ID);
    }
}
