package com.example.backend.new_test_controller;

import com.example.backend.model.announcement.Announcement;
import com.example.backend.model.house.House;
import com.example.backend.model.user.User;
import com.example.backend.repository.HouseRepository;
import com.example.backend.repository.UserRepository;
import com.example.backend.service.AnnouncementService;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

import java.io.IOException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class AnnouncementControllerSystemTest {

    @LocalServerPort
    private int port;

    @Autowired
    private AnnouncementService announcementService;

    @Autowired
    private HouseRepository houseRepository;

    @Autowired
    private UserRepository userRepository;

    private ObjectMapper objectMapper;
    private House testHouse;
    private User testUser;
    private Announcement testAnnouncement;

    @BeforeEach
    public void setup() throws IOException {
        RestAssured.port = port;
        RestAssured.baseURI = "http://localhost";
        objectMapper = new ObjectMapper();

        // -------------------- PERSIST HOUSE --------------------
        testHouse = new House();
        testHouse.setName("Test House");
        testHouse.setAddress("123 Main St");
        testHouse.setGreek(true);
        testHouse = houseRepository.save(testHouse);

        // -------------------- PERSIST USER --------------------
        testUser = new User();
        testUser.setName("Test User");
        testUser.setEmail("testuser@example.com");
        testUser.setPasswordHash("password");
        testUser.setHouse(testHouse); // critical to avoid DataIntegrityViolationException
        testUser = userRepository.save(testUser);

        // -------------------- CREATE ANNOUNCEMENT --------------------
        testAnnouncement = announcementService.createAndBroadcastAnnouncement(
                "This is a test announcement",
                testHouse.getId(),
                testUser.getId(),
                null // no attachments
        );
    }

    // -------------------- GET ANNOUNCEMENTS --------------------
    @Test
    public void getAnnouncementsByHouseTest() throws JSONException {
        Response response = RestAssured.given()
                .get("/announcements/" + testHouse.getId());

        assertEquals(200, response.getStatusCode());

        JSONArray arr = new JSONArray(response.getBody().asString());
        assertTrue(arr.length() > 0);

        JSONObject announcementJson = arr.getJSONObject(0);
        assertEquals("This is a test announcement", announcementJson.getString("message"));
        assertEquals(testHouse.getId(), announcementJson.getLong("houseId"));
    }

    // -------------------- DELETE ANNOUNCEMENT --------------------
    @Test
    public void deleteAnnouncementTest() {
        Response response = RestAssured.given()
                .delete("/announcements/" + testHouse.getId() + "/" + testAnnouncement.getId());

        assertEquals(200, response.getStatusCode());

        List<Announcement> remaining = announcementService.getAnnouncementsByHouse(testHouse.getId());
        assertTrue(remaining.isEmpty());
    }
}
