package com.example.backend.controller;

import com.example.backend.model.payment.Payment;
import com.example.backend.model.payment.PaymentCreateRequest;
import com.example.backend.model.payment.PaymentUpdateRequest;
import com.example.backend.repository.PaymentRepository;
import com.example.backend.repository.UserRepository;
import com.example.backend.model.user.User;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/payments")
public class PaymentController {

    private final PaymentRepository paymentRepository;
    private final UserRepository userRepository;

    public PaymentController(PaymentRepository paymentRepository, UserRepository userRepository) {
        this.paymentRepository = paymentRepository;
        this.userRepository = userRepository;
    }

    // CREATE payment (optionally assign to a user)
    @PostMapping("/{assignerId}")
    public Payment createPayment(
            @RequestBody PaymentCreateRequest request,
            @PathVariable("assignerId") Long assignerId
    ) {
        User assigner = userRepository.findById(assignerId).orElseThrow(
                () -> new RuntimeException("User assigning the payment does not exist"));
        if(!assigner.getPermissions().isAccessPayments()){
            throw new RuntimeException("Assigner does not have permissions to create payments");
        }
        Payment payment = new Payment();
        payment.setTitle(request.getTitle());
        payment.setCost(request.getCost());
        payment.setPaid(false); // default
        payment.setDueDate(request.getDueDate());

        if (request.getUserId() != 0) {
            User user = userRepository.findById(request.getUserId())
                    .orElseThrow(() -> new RuntimeException("User not found"));
            payment.setUser(user);
        }

        return paymentRepository.save(payment);
    }

    // READ ALL
    @GetMapping
    public List<Payment> getAllPayments() {
        return paymentRepository.findAll();
    }

    // READ by ID
    @GetMapping("/{id}")
    public Payment getPaymentById(@PathVariable Long id) {
        return paymentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Payment not found"));
    }

    // UPDATE full payment
    @PutMapping("/{id}")
    public Payment updatePayment(@PathVariable Long id, @RequestBody PaymentUpdateRequest request) {
        Payment payment = paymentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Payment not found"));

        if (request.getTitle() != null) payment.setTitle(request.getTitle());
        if (request.getCost() != null) payment.setCost(request.getCost());
        if (request.getIsPaid() != null) payment.setPaid(request.getIsPaid());
        if (request.getDueDate() != null) payment.setDueDate(request.getDueDate());

        return paymentRepository.save(payment);
    }

    // ASSIGN user to an existing payment
    @PostMapping("/{paymentId}/assign/{userId}")
    public Payment assignUserToPayment(@PathVariable Long paymentId, @PathVariable Long userId) {
        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new RuntimeException("Payment not found"));
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        payment.setUser(user);
        return paymentRepository.save(payment);
    }

    // DELETE
    @DeleteMapping("/{id}")
    public void deletePayment(@PathVariable Long id) {
        paymentRepository.deleteById(id);
    }
}