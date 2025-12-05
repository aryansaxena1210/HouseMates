package com.example.backend.controller;


import com.example.backend.model.house.House;
import com.example.backend.model.user.*;
import com.example.backend.model.user_permission.UserPermission;
import com.example.backend.repository.HouseRepository;
import com.example.backend.repository.UserPermissionsRepository;
import com.example.backend.repository.UserRepository;
import com.example.backend.service.UserRoleService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/users")
public class UserController {

    private final UserRepository userRepository;
    private final HouseRepository houseRepository;
    private final UserRoleService userRoleService;
    private final UserPermissionsRepository userPermissionsRepository;

    public UserController(UserRepository userRepository,
                          HouseRepository houseRepository,
                          UserRoleService userRoleService,
                          UserPermissionsRepository userPermissionsRepository) {

        this.userRepository = userRepository;
        this.houseRepository = houseRepository;
        this.userRoleService = userRoleService;
        this.userPermissionsRepository = userPermissionsRepository;
    }


    @PostMapping("/signup")
    public boolean createUser(@RequestBody UserSignupRequest request) {
        Optional<User> existingUser = userRepository.findByEmail(request.getEmail());
        if (existingUser.isPresent()) {
            throw new RuntimeException("User already exists with this email");
        }


        //check for all properties
        if(request.getEmail()==null || request.getName()==null || request.getPasswordHash()==null){
            throw new RuntimeException("all 3 fields are needed");
        }

        // Create and save new user
        User newUser = new User();

        newUser.setEmail(request.getEmail());
        newUser.setPasswordHash(request.getPasswordHash());
        newUser.setName(request.getName());
        House house = houseRepository.findById(request.getHouseId()).orElseThrow(
                ()-> new RuntimeException("House with " + request.getHouseId() + " Id does not exist") );
        newUser.setHouse(house);

        if (request.getAttachment()!=null) {
            newUser.setAttachment(request.getAttachment());
        }

        //user permissions
        UserPermission permission;
        if(house.getUsers().isEmpty()) {
            permission = new UserPermission(true, true, true, true);
            newUser.setRole(UserRole.PRESIDENT);
        }
        else
            permission = new UserPermission(); //note : roll will be set by default to member
        newUser.setPermissions(permission);

        userPermissionsRepository.save(permission);


        userRepository.save(newUser);
        return true;
    }

    //Read
    @PostMapping("/login")
    public User loginUser(@RequestBody UserLoginRequest request) {
        return userRepository.findByEmailAndPasswordHash(
                request.getEmail(), request.getPasswordHash()
        ).orElseThrow(() -> new RuntimeException("Invalid credentials"));
    }


    @PutMapping("/{id}")
    public User updateUser(@PathVariable Long id, @RequestBody UserUpdateRequest request) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (request.getEmail() != null) {
            Optional<User> temp = userRepository.findByEmail(request.getEmail());
            if(temp.isPresent()){
                throw new RuntimeException("Cannot change email as an account with same email is already present");
            }
            user.setEmail(request.getEmail());
        }
        if (request.getName() != null) {
            user.setName(request.getName());
        }
        if (request.getPasswordHash() != null) {
            user.setPasswordHash(request.getPasswordHash());
        }
        if (request.getRole() != null) {
            user.setRole(request.getRole());
        }
        if (request.getAttachment() != null) {
            user.setAttachment(request.getAttachment());
        }

        return userRepository.save(user);
    }

    // DELETE USER
    @DeleteMapping("/{id}")
    public String deleteUser(@PathVariable Long id) {
        if (!userRepository.existsById(id)) {
            throw new RuntimeException("User not found");
        }

        //owner cannot exit house if there are more people in the house
        if(userRepository.findById(id).isPresent()){
            User user = userRepository.findById(id).get();
            if (user.getRole() == Role.OWNER){
                if (user.getHouse().getUsers().size()>1){
                    //there is another user other than the owner still in the house
                    throw new RuntimeException("Owner cannot exit the house if there are other people still in the house." +
                            " Please give someone else owner permission if you still want to leave");
                }
            }
        }
        userRepository.deleteById(id);
        return "User deleted successfully";
    }

    // READ by ID
    @GetMapping("/{id}")
    public User getUserById(@PathVariable Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    // GET USER TASKS
    @GetMapping("/{id}/tasks")
    public List<com.example.backend.model.task.Task> getUserTasks(@PathVariable Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return user.getTasks();
    }

    @GetMapping()
    public List<User> getAllUsers(){
        return userRepository.findAll();
    }

    //NOTE : all params are QUERY params
    @PutMapping("/permissions/update")
    public ResponseEntity<String> adminUpdateUserPermissions(
            @RequestParam Long ownerId,
            @RequestParam Long userId,
            @RequestBody UserPermission userPermission
    ){
        userRoleService.ownerChangeUserPermissions(ownerId, userId, userPermission);

        return ResponseEntity.ok("User permissions updated successfully!");
    }

}
