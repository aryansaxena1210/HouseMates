package com.example.backend.test_controller;

import com.example.backend.controller.HouseController;
import com.example.backend.model.house.House;
import com.example.backend.model.house.HouseCreateRequest;
import com.example.backend.repository.HouseRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class HouseControllerTest {

    @Mock
    private HouseRepository houseRepository;

    @InjectMocks
    private HouseController houseController;

    @BeforeEach
    void setup() {
        MockitoAnnotations.openMocks(this);
    }

    // CREATE HOUSE TESTS
    @Test
    void testCreateHouse_Success() {
        HouseCreateRequest req = new HouseCreateRequest();
        req.setAddress("123 Main St");
        req.setName("Test House");
        req.setGreek(true);

        when(houseRepository.findByAddress("123 Main St"))
                .thenReturn(Optional.empty());

        House savedHouse = new House();
        when(houseRepository.save(any(House.class))).thenReturn(savedHouse);

        House result = houseController.createHouse(req);

        assertEquals("123 Main St", result.getAddress());
        assertEquals("Test House", result.getName());
        assertTrue(result.getGreek());
        verify(houseRepository).save(any(House.class));
    }

    @Test
    void testCreateHouse_AddressAlreadyExists_Throws() {
        HouseCreateRequest req = new HouseCreateRequest();
        req.setAddress("123 Main St");

        when(houseRepository.findByAddress("123 Main St"))
                .thenReturn(Optional.of(new House()));

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> houseController.createHouse(req));

        assertTrue(ex.getMessage().contains("already exists"));
    }

    // GET ALL HOUSES TEST
    @Test
    void testGetAllHouses() {
        List<House> houses = Arrays.asList(new House(), new House());
        when(houseRepository.findAll()).thenReturn(houses);

        List<House> result = houseController.getAllHouse();
        assertEquals(2, result.size());
    }

    // GET HOUSE BY ID TESTS
    @Test
    void testGetHouseById_Success() {
        House house = new House();
        when(houseRepository.findById(1L)).thenReturn(Optional.of(house));

        House result = houseController.getHouseById(1L);
        assertNotNull(result);
    }

    @Test
    void testGetHouseById_NotFound_Throws() {
        when(houseRepository.findById(999L)).thenReturn(Optional.empty());

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> houseController.getHouseById(999L));

        assertTrue(ex.getMessage().contains("not found"));
    }


    // UPDATE HOUSE TESTS
    @Test
    void testUpdateHouse_Success() {
        House existing = new House();
        existing.setAddress("Old Addr");
        existing.setName("Old Name");
        existing.setGreek(false);

        when(houseRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(houseRepository.findByAddress("New Addr")).thenReturn(Optional.empty());

        HouseCreateRequest req = new HouseCreateRequest();
        req.setAddress("New Addr");
        req.setName("New Name");
        req.setGreek(true);

        House result = houseController.updateHouse(1L, req);

        assertEquals("New Addr", result.getAddress());
        assertEquals("New Name", result.getName());
        assertTrue(result.getGreek());
        verify(houseRepository).save(existing);
    }

    @Test
    void testUpdateHouse_AddressAlreadyExists_Throws() {
        House existing = new House();
        when(houseRepository.findById(1L)).thenReturn(Optional.of(existing));

        HouseCreateRequest req = new HouseCreateRequest();
        req.setAddress("Duplicate");

        when(houseRepository.findByAddress("Duplicate"))
                .thenReturn(Optional.of(new House()));

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> houseController.updateHouse(1L, req));

        assertTrue(ex.getMessage().contains("already exists"));
    }

    @Test
    void testUpdateHouse_NotFound_Throws() {
        when(houseRepository.findById(5L)).thenReturn(Optional.empty());

        HouseCreateRequest req = new HouseCreateRequest();
        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> houseController.updateHouse(5L, req));

        assertTrue(ex.getMessage().contains("not found"));
    }


    // DELETE HOUSE TEST
    @Test
    void testDeleteHouse() {
        doNothing().when(houseRepository).deleteById(1L);

        houseController.deleteHouse(1L);

        verify(houseRepository).deleteById(1L);
    }
}
