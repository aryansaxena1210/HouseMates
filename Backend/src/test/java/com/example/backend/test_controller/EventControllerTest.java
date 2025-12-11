package com.example.backend.test_controller;

import com.example.backend.controller.EventController;
import com.example.backend.model.event.Event;
import com.example.backend.model.event.EventCreateRequest;
import com.example.backend.model.event.EventUpdateRequest;
import com.example.backend.model.house.House;
import com.example.backend.model.user.User;
import com.example.backend.repository.EventRepository;
import com.example.backend.repository.HouseRepository;
import com.example.backend.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Unit tests for EventController focused on high line/branch coverage.
 */
@ExtendWith(MockitoExtension.class)
public class EventControllerTest {

    @Mock
    private EventRepository eventRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private HouseRepository houseRepository;

    @InjectMocks
    private EventController eventController;

    private User testUser;
    private House testHouse;
    private Event baseEvent;

    @BeforeEach
    void setUp() {
        testUser = new User();
        testUser.setId(1L);
        testUser.setEvents(new ArrayList<>());

        testHouse = new House();
        testHouse.setId(2L);
        testHouse.setEvents(new ArrayList<>());

        baseEvent = new Event();
        baseEvent.setId(10L);
        baseEvent.setName("Base Event");
        baseEvent.setDescription("Base Desc");
        baseEvent.setDateTime(LocalDateTime.now());
        baseEvent.setDuration(60);
        baseEvent.setLocation("Base Location");
        baseEvent.setUser(testUser);
        baseEvent.setHouse(testHouse);
    }

    // ---------- createEvent ----------

    @Test
    void createEvent_withUserAndHouse_setsAllFieldsAndRelations() {
        EventCreateRequest request = new EventCreateRequest();
        request.setEventName("Party");
        request.setEventDescription("Big party");
        request.setEventDateTime(LocalDateTime.of(2025, 1, 1, 12, 0));
        request.setEventDuration(120);
        request.setEventLocation("House");
        request.setUserId(1L);
        request.setHouseId(2L);

        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(houseRepository.findById(2L)).thenReturn(Optional.of(testHouse));
        when(eventRepository.save(any(Event.class))).thenAnswer(invocation -> {
            Event e = invocation.getArgument(0);
            e.setId(99L);
            return e;
        });

        Event result = eventController.createEvent(request);

        assertNotNull(result);
        assertEquals("Party", result.getName());
        assertEquals("Big party", result.getDescription());
        assertEquals(120, result.getDuration());
        assertEquals("House", result.getLocation());
        assertEquals(testUser, result.getUser());
        assertEquals(testHouse, result.getHouse());

        // user and house lists updated
        assertEquals(1, testUser.getEvents().size());
        assertEquals(result, testUser.getEvents().get(0));
        assertEquals(1, testHouse.getEvents().size());
        assertEquals(result, testHouse.getEvents().get(0));

        // houseRepository.findById should be called twice due to duplicate if block
        verify(houseRepository, times(2)).findById(2L);
        verify(userRepository).findById(1L);
        verify(eventRepository).save(any(Event.class));
    }

    @Test
    void createEvent_withoutUserOrHouse_createsBareEvent() {
        EventCreateRequest request = new EventCreateRequest();
        request.setEventName("Solo Event");
        request.setEventDescription("No relations");
        request.setEventDateTime(LocalDateTime.of(2025, 2, 2, 10, 0));
        request.setEventDuration(30);
        request.setEventLocation("Nowhere");
        request.setUserId(null);
        request.setHouseId(null);

        when(eventRepository.save(any(Event.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Event result = eventController.createEvent(request);

        assertNotNull(result);
        assertEquals("Solo Event", result.getName());
        assertEquals("No relations", result.getDescription());
        assertEquals(30, result.getDuration());
        assertEquals("Nowhere", result.getLocation());
        assertNull(result.getUser());
        assertNull(result.getHouse());

        verify(userRepository, never()).findById(anyLong());
        verify(houseRepository, never()).findById(anyLong());
        verify(eventRepository).save(any(Event.class));
    }

    // ---------- getAllEvents ----------

    @Test
    void getAllEvents_returnsListFromRepository() {
        List<Event> events = new ArrayList<>();
        events.add(baseEvent);

        when(eventRepository.findAll()).thenReturn(events);

        List<Event> result = eventController.getAllEvents();

        assertEquals(1, result.size());
        assertEquals(baseEvent, result.get(0));
        verify(eventRepository).findAll();
    }

    // ---------- getEventById ----------

    @Test
    void getEventById_found_returnsEvent() {
        when(eventRepository.findById(10L)).thenReturn(Optional.of(baseEvent));

        Event result = eventController.getEventById(10L);

        assertNotNull(result);
        assertEquals(baseEvent, result);
        verify(eventRepository).findById(10L);
    }

    @Test
    void getEventById_notFound_throwsRuntimeException() {
        when(eventRepository.findById(99L)).thenReturn(Optional.empty());

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> eventController.getEventById(99L));

        assertEquals("Event not found", ex.getMessage());
        verify(eventRepository).findById(99L);
    }

    // ---------- updateEvent ----------

    @Test
    void updateEvent_updatesAllProvidedFields() {
        when(eventRepository.findById(10L)).thenReturn(Optional.of(baseEvent));

        User newUser = new User();
        newUser.setId(5L);
        when(userRepository.findById(5L)).thenReturn(Optional.of(newUser));

        EventUpdateRequest request = new EventUpdateRequest();
        request.setEventName("Updated Name");
        request.setEventDescription("Updated Desc");
        request.setEventDateTime(LocalDateTime.of(2026, 3, 3, 15, 30));
        request.setEventDuration(200);
        request.setEventLocation("New Location");
        request.setUserId(5L);

        when(eventRepository.save(any(Event.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Event result = eventController.updateEvent(10L, request);

        assertEquals("Updated Name", result.getName());
        assertEquals("Updated Desc", result.getDescription());
        assertEquals(200, result.getDuration());
        assertEquals("New Location", result.getLocation());
        assertEquals(LocalDateTime.of(2026, 3, 3, 15, 30), result.getDateTime());
        assertEquals(newUser, result.getUser());

        verify(eventRepository).findById(10L);
        verify(userRepository).findById(5L);
        verify(eventRepository).save(baseEvent);
    }

    @Test
    void updateEvent_withNoFieldsSet_doesNotChangeEventButStillSaves() {
        when(eventRepository.findById(10L)).thenReturn(Optional.of(baseEvent));

        EventUpdateRequest request = new EventUpdateRequest();
        request.setEventName(null);
        request.setEventDescription(null);
        request.setEventDateTime(null);
        request.setEventDuration(0);
        request.setEventLocation(null);
        request.setUserId(0L);

        when(eventRepository.save(any(Event.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Event result = eventController.updateEvent(10L, request);

        // Should be exactly the same object and values
        assertEquals(baseEvent, result);
        assertEquals("Base Event", result.getName());
        assertEquals("Base Desc", result.getDescription());
        assertEquals(60, result.getDuration());
        assertEquals("Base Location", result.getLocation());

        verify(eventRepository).findById(10L);
        verify(userRepository, never()).findById(anyLong());
        verify(eventRepository).save(baseEvent);
    }

    @Test
    void updateEvent_notFound_throwsRuntimeException() {
        when(eventRepository.findById(123L)).thenReturn(Optional.empty());

        EventUpdateRequest request = new EventUpdateRequest();

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> eventController.updateEvent(123L, request));

        assertEquals("Event not found", ex.getMessage());
        verify(eventRepository).findById(123L);
        verify(eventRepository, never()).save(any(Event.class));
    }

    // ---------- assignHost ----------

    @Test
    void assignHost_successfullyAssignsUserAndSaves() {
        Event event = new Event();
        event.setId(20L);

        User host = new User();
        host.setId(7L);

        when(eventRepository.findById(20L)).thenReturn(Optional.of(event));
        when(userRepository.findById(7L)).thenReturn(Optional.of(host));
        when(eventRepository.save(any(Event.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Event result = eventController.assignHost(20L, 7L);

        assertEquals(host, result.getUser());
        verify(eventRepository).findById(20L);
        verify(userRepository).findById(7L);
        verify(eventRepository).save(event);
    }

    @Test
    void assignHost_eventNotFound_throwsRuntimeException() {
        when(eventRepository.findById(20L)).thenReturn(Optional.empty());

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> eventController.assignHost(20L, 7L));

        assertEquals("Event not found", ex.getMessage());
        verify(eventRepository).findById(20L);
        verify(userRepository, never()).findById(anyLong());
    }

    @Test
    void assignHost_userNotFound_throwsRuntimeException() {
        Event event = new Event();
        event.setId(20L);

        when(eventRepository.findById(20L)).thenReturn(Optional.of(event));
        when(userRepository.findById(7L)).thenReturn(Optional.empty());

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> eventController.assignHost(20L, 7L));

        assertEquals("User not found", ex.getMessage());
        verify(eventRepository).findById(20L);
        verify(userRepository).findById(7L);
        verify(eventRepository, never()).save(any(Event.class));
    }

    // ---------- getEventsPostedBy ----------

    @Test
    void getEventsPostedBy_returnsEventsForUser() {
        List<Event> userEvents = new ArrayList<>();
        userEvents.add(baseEvent);

        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(eventRepository.findByUser(testUser)).thenReturn(userEvents);

        List<Event> result = eventController.getEventsPostedBy(1L);

        assertEquals(1, result.size());
        assertEquals(baseEvent, result.get(0));
        verify(userRepository).findById(1L);
        verify(eventRepository).findByUser(testUser);
    }

    @Test
    void getEventsPostedBy_userNotFound_throwsRuntimeException() {
        when(userRepository.findById(1L)).thenReturn(Optional.empty());

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> eventController.getEventsPostedBy(1L));

        assertEquals("User not found", ex.getMessage());
        verify(userRepository).findById(1L);
        verify(eventRepository, never()).findByUser(any());
    }

    // ---------- deleteEvent ----------

    @Test
    void deleteEvent_callsRepositoryDeleteById() {
        eventController.deleteEvent(55L);

        ArgumentCaptor<Long> captor = ArgumentCaptor.forClass(Long.class);
        verify(eventRepository).deleteById(captor.capture());
        assertEquals(55L, captor.getValue());
    }
}
