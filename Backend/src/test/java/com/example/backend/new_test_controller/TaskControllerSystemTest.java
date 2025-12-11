package com.example.backend.new_test_controller;

import com.example.backend.model.house.House;
import com.example.backend.model.task.Task;
import com.example.backend.model.task.TaskCreateRequest;
import com.example.backend.model.task.TaskStatusUpdateRequest;
import com.example.backend.model.task.TaskUpdateRequest;
import com.example.backend.model.user.User;
import com.example.backend.repository.HouseRepository;
import com.example.backend.repository.TaskRepository;
import com.example.backend.repository.UserRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.json.JSONArray;
import org.json.JSONObject;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class TaskControllerSystemTest {

    @LocalServerPort
    private int port;

    @Autowired
    private PlatformTransactionManager transactionManager;

    @Autowired
    private TaskRepository taskRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private HouseRepository houseRepository;

    private ObjectMapper objectMapper = new ObjectMapper();

    private User testUser;
    private House testHouse;

    @BeforeEach
    public void setup() {
        RestAssured.port = port;
        RestAssured.baseURI = "http://localhost";

        // Clean DB before each test
        taskRepository.deleteAll();
        userRepository.deleteAll();
        houseRepository.deleteAll();

        // Create a test house
        testHouse = new House();
        testHouse.setName("Test House");
        testHouse = houseRepository.save(testHouse);

        // Create a test user with assigned house
        testUser = new User();
        testUser.setName("John Doe");
        testUser.setHouse(testHouse); // important to fix DataIntegrityViolationException
        testUser = userRepository.save(testUser);
    }
    @Test
    public void createTaskTest() throws Exception {
        // ObjectMapper with JavaTimeModule to handle LocalDate
        ObjectMapper objectMapper = new ObjectMapper()
                .registerModule(new com.fasterxml.jackson.datatype.jsr310.JavaTimeModule());

        TaskCreateRequest request = new TaskCreateRequest();
        request.setTaskName("Test Task");
        request.setType("Chore");
        request.setDueDate(LocalDate.now());  // LocalDate field
        request.setUserId(testUser.getId());
        request.setHouseId(testHouse.getId());

        // Send HTTP request
        Response response = RestAssured.given()
                .contentType("application/json")
                .body(objectMapper.writeValueAsString(request))
                .when()
                .post("/tasks");

        assertEquals(200, response.getStatusCode());

        // Access lazy collection inside a transaction to avoid LazyInitializationException
        TransactionTemplate template = new TransactionTemplate(transactionManager);
        template.execute(status -> {
            Task taskInDb = taskRepository.findAll().get(0);
            assertEquals("Test Task", taskInDb.getTaskName());
            assertEquals(1, taskInDb.getAssignedUsers().size());
            assertEquals(testUser.getId(), taskInDb.getAssignedUsers().get(0).getId());
            assertEquals(testHouse.getId(), taskInDb.getHouse().getId());
            return null;
        });
    }


    @Test
    public void getAllTasksTest() throws Exception {
        Task task = new Task();
        task.setTaskName("Task1");
        task.setType("Chore");
        task.setDueDate(LocalDate.now());
        task.setHouse(testHouse);
        task.getAssignedUsers().add(testUser);
        taskRepository.save(task);

        Response response = RestAssured.given().get("/tasks");
        assertEquals(200, response.getStatusCode());
        JSONArray arr = new JSONArray(response.getBody().asString());
        assertEquals(1, arr.length());
        JSONObject obj = arr.getJSONObject(0);
        assertEquals("Task1", obj.getString("taskName"));
    }

    @Test
    public void getTaskByIdTest() throws Exception {
        Task task = new Task();
        task.setTaskName("TaskById");
        task.setType("Chore");
        task.setDueDate(LocalDate.now());
        task.setHouse(testHouse);
        task.getAssignedUsers().add(testUser);
        task = taskRepository.save(task);

        Response response = RestAssured.given().get("/tasks/" + task.getId());
        assertEquals(200, response.getStatusCode());
        JSONObject json = new JSONObject(response.getBody().asString());
        assertEquals("TaskById", json.getString("taskName"));
    }

    @Test
    public void updateTaskTest() throws Exception {
        Task task = new Task();
        task.setTaskName("Old Task");
        task.setType("Chore");
        task.setDueDate(LocalDate.now());
        task.setHouse(testHouse);
        task.getAssignedUsers().add(testUser);
        task = taskRepository.save(task);

        TaskUpdateRequest updateRequest = new TaskUpdateRequest();
        updateRequest.setTaskName("Updated Task");
        updateRequest.setIsComplete(true);

        Response response = RestAssured.given()
                .contentType("application/json")
                .body(objectMapper.writeValueAsString(updateRequest))
                .when()
                .put("/tasks/" + task.getId());

        assertEquals(200, response.getStatusCode());
        JSONObject json = new JSONObject(response.getBody().asString());
        assertEquals("Updated Task", json.getString("taskName"));

        Task updated = taskRepository.findById(task.getId()).orElseThrow();
        assertEquals("Updated Task", updated.getTaskName());
        assertEquals(true, updated.isComplete());
    }

    @Test
    public void updateTaskStatusTest() throws Exception {
        Task task = new Task();
        task.setTaskName("Status Task");
        task.setType("Chore");
        task.setDueDate(LocalDate.now());
        task.setHouse(testHouse);
        task.getAssignedUsers().add(testUser);
        task = taskRepository.save(task);

        TaskStatusUpdateRequest statusRequest = new TaskStatusUpdateRequest();
        statusRequest.setIsComplete(true);

        Response response = RestAssured.given()
                .contentType("application/json")
                .body(objectMapper.writeValueAsString(statusRequest))
                .when()
                .patch("/tasks/" + task.getId() + "/status");

        assertEquals(200, response.getStatusCode());
        Task updated = taskRepository.findById(task.getId()).orElseThrow();
        assertEquals(true, updated.isComplete());
    }

    @Test
    public void assignUserToTaskTest() throws Exception {
        Task task = new Task();
        task.setTaskName("Assign Task");
        task.setType("Chore");
        task.setDueDate(LocalDate.now());
        task.setHouse(testHouse);
        task = taskRepository.save(task);

        // Send HTTP request to assign the user
        Response response = RestAssured.given()
                .post("/tasks/" + task.getId() + "/assign/" + testUser.getId());

        assertEquals(200, response.getStatusCode());

        // Access the lazy collection inside a transaction
        TransactionTemplate template = new TransactionTemplate(transactionManager);
        Task finalTask = task;
        template.execute(status -> {
            Task updated = taskRepository.findById(finalTask.getId()).orElseThrow();
            assertEquals(1, updated.getAssignedUsers().size());
            assertEquals(testUser.getId(), updated.getAssignedUsers().get(0).getId());
            return null;
        });
    }

    @Test
    public void deleteTaskTest() throws Exception {
        Task task = new Task();
        task.setTaskName("Delete Task");
        task.setType("Chore");
        task.setDueDate(LocalDate.now());
        task.setHouse(testHouse);
        task.getAssignedUsers().add(testUser);
        task = taskRepository.save(task);

        Response response = RestAssured.given()
                .delete("/tasks/" + task.getId());

        assertEquals(200, response.getStatusCode());
        assertEquals(0, taskRepository.count());
    }
}
