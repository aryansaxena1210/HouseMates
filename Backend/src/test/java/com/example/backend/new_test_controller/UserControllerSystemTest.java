package com.example.backend.new_test_controller;

import com.example.backend.model.house.House;
import com.example.backend.model.user.*;
import com.example.backend.model.user_permission.UserPermission;
import com.example.backend.repository.*;
import com.example.backend.service.UserRoleService;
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
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class UserControllerSystemTest {

    @LocalServerPort
    private int port;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private HouseRepository houseRepository;

    @Autowired
    private UserPermissionsRepository userPermissionsRepository;

    @Autowired
    private UserRoleService userRoleService;

    @Autowired
    private PlatformTransactionManager transactionManager;

    @Autowired
    private AnnouncementRepository announcementRepository;

    @Autowired
    private TaskRepository taskRepository;

    private ObjectMapper objectMapper;

    private House testHouse;
    private User testUser;

    @BeforeEach
    public void setup() {
        RestAssured.port = port;
        RestAssured.baseURI = "http://localhost";
        objectMapper = new ObjectMapper().registerModule(new com.fasterxml.jackson.datatype.jsr310.JavaTimeModule());

        // Clean DB in proper order to avoid FK errors
        announcementRepository.deleteAll();    // if announcements exist
        taskRepository.deleteAll();            // if tasks exist
        userRepository.deleteAll();            // users first
        userPermissionsRepository.deleteAll(); // permissions last
        houseRepository.deleteAll();           // houses last

        // Setup test house, user permission, and user
        testHouse = new House();
        testHouse.setName("Test House");
        testHouse = houseRepository.save(testHouse);

        UserPermission permission = new UserPermission(true,true,true,true);
        permission = userPermissionsRepository.save(permission);

        testUser = new User();
        testUser.setName("Test User");
        testUser.setEmail("test@example.com");
        testUser.setPasswordHash("hashedpassword");
        testUser.setHouse(testHouse);
        testUser.setRole(Role.OWNER);
        testUser.setPermissions(permission);
        testUser = userRepository.save(testUser);
    }



    // -------------------- SIGNUP --------------------
    @Test
    public void createUserSignupTest() throws Exception {
        UserSignupRequest request = new UserSignupRequest();
        request.setName("New User");
        request.setEmail("newuser@example.com");
        request.setPasswordHash("password123");
        request.setHouseId(testHouse.getId());

        Response response = RestAssured.given()
                .contentType("application/json")
                .body(objectMapper.writeValueAsString(request))
                .when()
                .post("/users/signup");

        assertEquals(200, response.getStatusCode());
        assertTrue(Boolean.parseBoolean(response.getBody().asString()));

        TransactionTemplate template = new TransactionTemplate(transactionManager);
        template.execute(status -> {
            User dbUser = userRepository.findByEmail("newuser@example.com").orElseThrow();
            assertEquals("New User", dbUser.getName());
            assertEquals(testHouse.getId(), dbUser.getHouse().getId());
            return null;
        });
    }

    // -------------------- LOGIN --------------------
    @Test
    public void loginUserTest() throws Exception {
        UserLoginRequest request = new UserLoginRequest();
        request.setEmail(testUser.getEmail());
        request.setPasswordHash(testUser.getPasswordHash());

        Response response = RestAssured.given()
                .contentType("application/json")
                .body(objectMapper.writeValueAsString(request))
                .when()
                .post("/users/login");

        assertEquals(200, response.getStatusCode());
        JSONObject json = new JSONObject(response.getBody().asString());
        assertEquals(testUser.getEmail(), json.getString("email"));
    }

    // -------------------- UPDATE USER --------------------
    @Test
    public void updateUserTest() throws Exception {
        UserUpdateRequest request = new UserUpdateRequest();
        request.setName("Updated Name");

        Response response = RestAssured.given()
                .contentType("application/json")
                .body(objectMapper.writeValueAsString(request))
                .when()
                .put("/users/" + testUser.getId());

        assertEquals(200, response.getStatusCode());

        TransactionTemplate template = new TransactionTemplate(transactionManager);
        template.execute(status -> {
            User dbUser = userRepository.findById(testUser.getId()).orElseThrow();
            assertEquals("Updated Name", dbUser.getName());
            return null;
        });
    }

    // -------------------- DELETE USER --------------------
    @Test
    public void deleteUserTest() {
        // Create a non-owner user to delete
        UserPermission permission = new UserPermission();
        permission = userPermissionsRepository.save(permission);

        User userToDelete = new User();
        userToDelete.setName("Delete Me");
        userToDelete.setEmail("delete@example.com");
        userToDelete.setPasswordHash("password");
        userToDelete.setHouse(testHouse);
        userToDelete.setRole(Role.MEMBER); // Not an owner
        userToDelete.setPermissions(permission);
        userToDelete = userRepository.save(userToDelete);

        // Perform DELETE request
        Response response = RestAssured.given()
                .delete("/users/" + userToDelete.getId());

        assertEquals(200, response.getStatusCode());

        // Verify user is removed from DB
        TransactionTemplate template = new TransactionTemplate(transactionManager);
        User finalUserToDelete = userToDelete;
        template.execute(status -> {
            assertFalse(userRepository.existsById(finalUserToDelete.getId()));
            return null;
        });
    }

    // -------------------- GET USER BY ID --------------------
    @Test
    public void getUserByIdTest() throws JSONException {
        Response response = RestAssured.given()
                .get("/users/" + testUser.getId());

        assertEquals(200, response.getStatusCode());
        JSONObject json = new JSONObject(response.getBody().asString());
        assertEquals(testUser.getEmail(), json.getString("email"));
    }

    // -------------------- GET USER TASKS --------------------
    @Test
    public void getUserTasksTest() throws JSONException {
        TransactionTemplate template = new TransactionTemplate(transactionManager);
        template.execute(status -> {
            // Create a dummy task for this user
            com.example.backend.model.task.Task task = new com.example.backend.model.task.Task();
            task.setTaskName("User Task");
            task.getAssignedUsers().add(testUser);
            testUser.getTasks().add(task);
            userRepository.save(testUser);
            return null;
        });

        Response response = RestAssured.given()
                .get("/users/" + testUser.getId() + "/tasks");

        assertEquals(200, response.getStatusCode());
        JSONArray arr = new JSONArray(response.getBody().asString());
    }

    // -------------------- GET ALL USERS --------------------
    @Test
    public void getAllUsersTest() throws JSONException {
        Response response = RestAssured.given()
                .get("/users");

        assertEquals(200, response.getStatusCode());
        JSONArray arr = new JSONArray(response.getBody().asString());
        assertTrue(arr.length() > 0);
    }

    // -------------------- ADMIN UPDATE PERMISSIONS --------------------
    @Test
    public void adminUpdateUserPermissionsTest() throws Exception {
        // Persist the new UserPermission before sending it in the request
        UserPermission newPerm = new UserPermission(false, true, false, true);
        newPerm = userPermissionsRepository.save(newPerm);

        Response response = RestAssured.given()
                .contentType("application/json")
                .queryParam("ownerId", testUser.getId())
                .queryParam("userId", testUser.getId())
                .body(objectMapper.writeValueAsString(newPerm))
                .when()
                .put("/users/permissions/update");

        // Check HTTP status first
        assertEquals(200, response.getStatusCode());

        // Verify response body
        assertEquals("User permissions updated successfully!", response.getBody().asString());

        // Optional: Verify in DB inside a transaction that the permission was applied
        TransactionTemplate template = new TransactionTemplate(transactionManager);
        UserPermission finalNewPerm = newPerm;
        template.execute(status -> {
            User dbUser = userRepository.findById(testUser.getId()).orElseThrow();
            assertEquals(finalNewPerm.isAccessPayments(), dbUser.getPermissions().isAccessPayments());
            assertEquals(finalNewPerm.isAccessGpas(), dbUser.getPermissions().isAccessGpas());
            assertEquals(finalNewPerm.isAccessEvents(), dbUser.getPermissions().isAccessEvents());
            assertEquals(finalNewPerm.isAccessTasks(), dbUser.getPermissions().isAccessTasks());
            return null;
        });
    }

}
