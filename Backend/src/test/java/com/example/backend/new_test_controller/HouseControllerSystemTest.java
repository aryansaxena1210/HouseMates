package com.example.backend.new_test_controller;

import com.example.backend.model.house.House;
import com.example.backend.model.house.HouseCreateRequest;
import com.example.backend.repository.HouseRepository;
import com.example.backend.repository.AnnouncementRepository;
import com.example.backend.repository.UserRepository;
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

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class HouseControllerSystemTest {

    @LocalServerPort
    private int port;

    @Autowired
    private HouseRepository houseRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private AnnouncementRepository announcementRepository;

    private ObjectMapper objectMapper;
    private House testHouse;

    @BeforeEach
    public void setup() {
        RestAssured.port = port;
        RestAssured.baseURI = "http://localhost";
        objectMapper = new ObjectMapper();

        // Clean DB in proper order to avoid FK issues
        announcementRepository.deleteAll(); // delete children first
        houseRepository.deleteAll();
        userRepository.deleteAll();         // delete users after announcements

        // Setup a test house
        testHouse = new House();
        testHouse.setName("Test House");
        testHouse.setAddress("123 Main St");
        testHouse.setGreek(true);
        testHouse = houseRepository.save(testHouse);
    }

    // -------------------- CREATE HOUSE --------------------
    @Test
    public void createHouseTest() throws Exception {
        HouseCreateRequest request = new HouseCreateRequest();
        request.setName("New House");
        request.setAddress("456 Elm St");
        request.setGreek(true);

        Response response = RestAssured.given()
                .contentType("application/json")
                .body(objectMapper.writeValueAsString(request))
                .when()
                .post("/house");

        assertEquals(200, response.getStatusCode());

        JSONObject json = new JSONObject(response.getBody().asString());
        assertEquals("New House", json.getString("name"));
        assertEquals("456 Elm St", json.getString("address"));
        assertEquals(true, json.getBoolean("greek"));
    }

    // -------------------- GET ALL HOUSES --------------------
    @Test
    public void getAllHouseTest() throws JSONException {
        Response response = RestAssured.given()
                .get("/house");

        assertEquals(200, response.getStatusCode());

        JSONArray arr = new JSONArray(response.getBody().asString());
        assertTrue(arr.length() > 0);
    }

    // -------------------- GET HOUSE BY ID --------------------
    @Test
    public void getHouseByIdTest() throws JSONException {
        Response response = RestAssured.given()
                .get("/house/" + testHouse.getId());

        assertEquals(200, response.getStatusCode());

        JSONObject json = new JSONObject(response.getBody().asString());
        assertEquals(testHouse.getName(), json.getString("name"));
    }

    // -------------------- UPDATE HOUSE --------------------
    @Test
    public void updateHouseTest() throws Exception {
        HouseCreateRequest request = new HouseCreateRequest();
        request.setName("Updated House");
        request.setAddress("789 Oak St");
        request.setGreek(false);

        Response response = RestAssured.given()
                .contentType("application/json")
                .body(objectMapper.writeValueAsString(request))
                .when()
                .put("/house/" + testHouse.getId());

        assertEquals(200, response.getStatusCode());

        JSONObject json = new JSONObject(response.getBody().asString());
        assertEquals("Updated House", json.getString("name"));
        assertEquals("789 Oak St", json.getString("address"));
    }

    // -------------------- DELETE HOUSE --------------------
    @Test
    public void deleteHouseTest() {
        Response response = RestAssured.given()
                .delete("/house/" + testHouse.getId());

        assertEquals(200, response.getStatusCode());
        assertFalse(houseRepository.existsById(testHouse.getId()));
    }
}
