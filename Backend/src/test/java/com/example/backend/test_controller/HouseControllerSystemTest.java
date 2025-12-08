package com.example.backend.controller;

import com.example.backend.model.house.House;
import com.example.backend.model.house.HouseCreateRequest;
import com.example.backend.repository.HouseRepository;
import com.example.backend.repository.TaskRepository;
import com.example.backend.repository.UserPermissionsRepository;
import com.example.backend.repository.UserRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class HouseControllerSystemTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private HouseRepository houseRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private TaskRepository taskRepository;

    @Autowired
    private UserPermissionsRepository userPermissionsRepository;

    @BeforeEach
    void setUp() {
        // Clean up database in proper order (to handle foreign key constraints)
        taskRepository.deleteAll();
        userRepository.deleteAll();
        userPermissionsRepository.deleteAll();
        houseRepository.deleteAll();
    }

    @Test
    void testCreateHouse_Success() throws Exception {
        // Given
        HouseCreateRequest request = new HouseCreateRequest();
        request.setName("Alpha House");
        request.setAddress("123 Greek Row");
        request.setGreek(true);

        // When & Then
        mockMvc.perform(post("/house")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Alpha House"))
                .andExpect(jsonPath("$.address").value("123 Greek Row"))
                .andExpect(jsonPath("$.greek").value(true))
                .andExpect(jsonPath("$.id").exists());

        // Verify in database
        House savedHouse = houseRepository.findByAddress("123 Greek Row").orElseThrow();
        assertThat(savedHouse.getName()).isEqualTo("Alpha House");
        assertThat(savedHouse.getGreek()).isTrue();
    }

    @Test
    void testCreateHouse_NonGreekHouse_Success() throws Exception {
        // Given
        HouseCreateRequest request = new HouseCreateRequest();
        request.setName("Regular Apartment");
        request.setAddress("456 Main St");
        request.setGreek(false);

        // When & Then
        mockMvc.perform(post("/house")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Regular Apartment"))
                .andExpect(jsonPath("$.address").value("456 Main St"))
                .andExpect(jsonPath("$.greek").value(false));

        // Verify in database
        House savedHouse = houseRepository.findByAddress("456 Main St").orElseThrow();
        assertThat(savedHouse.getGreek()).isFalse();
    }

    @Test
    void testGetAllHouses_ReturnsAllHouses() throws Exception {
        // Given - create multiple houses
        House house1 = new House();
        house1.setName("House 1");
        house1.setAddress("123 First St");
        house1.setGreek(true);
        houseRepository.save(house1);

        House house2 = new House();
        house2.setName("House 2");
        house2.setAddress("456 Second St");
        house2.setGreek(false);
        houseRepository.save(house2);

        House house3 = new House();
        house3.setName("House 3");
        house3.setAddress("789 Third St");
        house3.setGreek(true);
        houseRepository.save(house3);

        // When & Then
        mockMvc.perform(get("/house"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(3))
                .andExpect(jsonPath("$[0].name").exists())
                .andExpect(jsonPath("$[1].name").exists())
                .andExpect(jsonPath("$[2].name").exists());
    }

    @Test
    void testGetAllHouses_EmptyList() throws Exception {
        // When & Then
        mockMvc.perform(get("/house"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void testGetHouseById_ExistingHouse_ReturnsHouse() throws Exception {
        // Given
        House house = new House();
        house.setName("Test House");
        house.setAddress("123 Test St");
        house.setGreek(false);
        house = houseRepository.save(house);

        // When & Then
        mockMvc.perform(get("/house/" + house.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(house.getId()))
                .andExpect(jsonPath("$.name").value("Test House"))
                .andExpect(jsonPath("$.address").value("123 Test St"))
                .andExpect(jsonPath("$.greek").value(false));
    }

    @Test
    void testUpdateHouse_UpdateName_Success() throws Exception {
        // Given
        House house = new House();
        house.setName("Original Name");
        house.setAddress("123 Update St");
        house.setGreek(false);
        house = houseRepository.save(house);

        HouseCreateRequest updateRequest = new HouseCreateRequest();
        updateRequest.setName("Updated Name");

        // When & Then
        mockMvc.perform(put("/house/" + house.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Updated Name"))
                .andExpect(jsonPath("$.address").value("123 Update St"))
                .andExpect(jsonPath("$.greek").value(false));

        // Verify in database
        House updatedHouse = houseRepository.findById(house.getId()).orElseThrow();
        assertThat(updatedHouse.getName()).isEqualTo("Updated Name");
        assertThat(updatedHouse.getAddress()).isEqualTo("123 Update St");
    }

    @Test
    void testUpdateHouse_UpdateAddress_Success() throws Exception {
        // Given
        House house = new House();
        house.setName("House Name");
        house.setAddress("123 Old St");
        house.setGreek(true);
        house = houseRepository.save(house);

        HouseCreateRequest updateRequest = new HouseCreateRequest();
        updateRequest.setAddress("456 New St");

        // When & Then
        mockMvc.perform(put("/house/" + house.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.address").value("456 New St"))
                .andExpect(jsonPath("$.name").value("House Name"));

        // Verify in database
        House updatedHouse = houseRepository.findById(house.getId()).orElseThrow();
        assertThat(updatedHouse.getAddress()).isEqualTo("456 New St");
    }

    @Test
    void testUpdateHouse_UpdateGreekStatus_Success() throws Exception {
        // Given
        House house = new House();
        house.setName("House");
        house.setAddress("123 Greek St");
        house.setGreek(false);
        house = houseRepository.save(house);

        HouseCreateRequest updateRequest = new HouseCreateRequest();
        updateRequest.setGreek(true);

        // When & Then
        mockMvc.perform(put("/house/" + house.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.greek").value(true));

        // Verify in database
        House updatedHouse = houseRepository.findById(house.getId()).orElseThrow();
        assertThat(updatedHouse.getGreek()).isTrue();
    }

    @Test
    void testUpdateHouse_UpdateMultipleFields_Success() throws Exception {
        // Given
        House house = new House();
        house.setName("Old Name");
        house.setAddress("123 Old St");
        house.setGreek(false);
        house = houseRepository.save(house);

        HouseCreateRequest updateRequest = new HouseCreateRequest();
        updateRequest.setName("New Name");
        updateRequest.setAddress("456 New St");
        updateRequest.setGreek(true);

        // When & Then
        mockMvc.perform(put("/house/" + house.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("New Name"))
                .andExpect(jsonPath("$.address").value("456 New St"))
                .andExpect(jsonPath("$.greek").value(true));

        // Verify in database
        House updatedHouse = houseRepository.findById(house.getId()).orElseThrow();
        assertThat(updatedHouse.getName()).isEqualTo("New Name");
        assertThat(updatedHouse.getAddress()).isEqualTo("456 New St");
        assertThat(updatedHouse.getGreek()).isTrue();
    }


    @Test
    void testDeleteHouse_Success() throws Exception {
        // Given
        House house = new House();
        house.setName("House To Delete");
        house.setAddress("123 Delete St");
        house.setGreek(false);
        house = houseRepository.save(house);

        Long houseId = house.getId();

        // When & Then
        mockMvc.perform(delete("/house/" + houseId))
                .andExpect(status().isOk());

        // Verify house is deleted
        assertThat(houseRepository.findById(houseId)).isEmpty();
    }

    @Test
    void testDeleteHouse_NonExistentHouse_Success() throws Exception {
        // When & Then - deleteById doesn't throw exception if ID doesn't exist
        mockMvc.perform(delete("/house/99999"))
                .andExpect(status().isOk());
    }

    @Test
    void testGetAllHouses_VerifyGreekAndNonGreekMix() throws Exception {
        // Given - mix of Greek and non-Greek houses
        House greekHouse1 = new House();
        greekHouse1.setName("Alpha Phi");
        greekHouse1.setAddress("100 Greek Row");
        greekHouse1.setGreek(true);
        houseRepository.save(greekHouse1);

        House regularHouse = new House();
        regularHouse.setName("Apartment Complex");
        regularHouse.setAddress("200 Main St");
        regularHouse.setGreek(false);
        houseRepository.save(regularHouse);

        House greekHouse2 = new House();
        greekHouse2.setName("Beta Theta");
        greekHouse2.setAddress("101 Greek Row");
        greekHouse2.setGreek(true);
        houseRepository.save(greekHouse2);

        // When & Then
        mockMvc.perform(get("/house"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(3));

        // Verify both types exist in database
        long greekCount = houseRepository.findAll().stream()
                .filter(House::getGreek)
                .count();
        assertThat(greekCount).isEqualTo(2);
    }
}