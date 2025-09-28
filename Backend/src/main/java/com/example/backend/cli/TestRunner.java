package com.example.backend.cli;
//
//import com.example.backend.model.user.User;
//import com.example.backend.repository.UserRepository;
//import org.springframework.boot.CommandLineRunner;
//import org.springframework.stereotype.Component;
//
//@Component
//public class TestRunner implements CommandLineRunner {
//
//    private final UserRepository userRepository;
//
//    public TestRunner(UserRepository userRepository) {
//        this.userRepository = userRepository;
//    }
//
//    @Override
//    public void run(String... args) throws Exception {
//        User user = new User();
//        user.setName("Aryan");
//        user.setEmail("aryan@example.com");
//        userRepository.save(user);
//        System.out.println("User saved!");
//    }
//}
