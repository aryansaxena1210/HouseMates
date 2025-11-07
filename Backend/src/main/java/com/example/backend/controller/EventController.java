package com.example.backend.controller;

import com.example.backend.model.event.Event;
import com.example.backend.model.event.EventCreateRequest;
import com.example.backend.model.event.EventUpdateRequest;
import com.example.backend.model.house.House;
import com.example.backend.model.user.User;
import com.example.backend.repository.EventRepository;
import com.example.backend.repository.HouseRepository;
import com.example.backend.repository.UserRepository;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/events")
public class EventController {

    private final EventRepository eventRepository;
    private final UserRepository userRepository;
    private final HouseRepository houseRepository;

    public EventController(EventRepository eventRepository, UserRepository userRepository, HouseRepository houseRepository) {
        this.eventRepository = eventRepository;
        this.userRepository = userRepository;
        this.houseRepository = houseRepository;
    }

    // CREATE (with optional postedBy user)
    @PostMapping
    public Event createEvent(@RequestBody EventCreateRequest request) {
        Event event = new Event();
        event.setName(request.getEventName());
        event.setDescription(request.getEventDescription());
        event.setDateTime(request.getEventDateTime());
        event.setDuration(request.getEventDuration());
        event.setLocation(request.getEventLocation());
        System.out.println(request.getUserId());
        // Assign user who posted it

        if (request.getUserId() != null) {
            User user = userRepository.findById(request.getUserId()).orElseThrow();
            event.setUser(user);
            user.getEvents().add(event);
        }

        if (request.getHouseId() != null) {
            House house = houseRepository.findById(request.getHouseId()).orElseThrow();
            event.setHouse(house);
            house.getEvents().add(event);
        }

        if (request.getHouseId() != null) {
            House house = houseRepository.findById(request.getHouseId()).orElseThrow();
            event.setHouse(house);
        }

        return eventRepository.save(event);
    }

    // READ ALL
    @GetMapping
    public List<Event> getAllEvents() {
        List<Event> events = eventRepository.findAll();
        System.out.println(events);
        return events;
    }

    // READ by ID
    @GetMapping("/{id}")
    public Event getEventById(@PathVariable Long id) {
        return eventRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Event not found"));
    }

    // UPDATE (full update)
    @PutMapping("/{id}")
    public Event updateEvent(@PathVariable Long id, @RequestBody EventUpdateRequest request) {
        Event event = eventRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Event not found"));

        if (request.getEventName() != null) event.setName(request.getEventName());
        if (request.getEventDescription() != null) event.setDescription(request.getEventDescription());
        if (request.getEventDateTime() != null) event.setDateTime(request.getEventDateTime());
        if (request.getEventDuration() != 0) event.setDuration(request.getEventDuration());
        if (request.getEventLocation() != null) event.setLocation(request.getEventLocation());
        if (request.getUserId() != 0) event.setUser(userRepository.findById(request.getUserId()).orElseThrow());

        return eventRepository.save(event);
    }

    // SET or CHANGE host (postedBy relation)
    @PostMapping("/{eventId}/host/{userId}")
    public Event assignHost(@PathVariable Long eventId, @PathVariable Long userId) {
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new RuntimeException("Event not found"));
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        event.setUser(user);
        return eventRepository.save(event);
    }

    // LIST events posted by a user
    @GetMapping("/posted/{userId}")
    public List<Event> getEventsPostedBy(@PathVariable Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return eventRepository.findByUser(user);
    }

    // DELETE
    @DeleteMapping("/{id}")
    public void deleteEvent(@PathVariable Long id) {
        eventRepository.deleteById(id);
    }
}
