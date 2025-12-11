package com.example.backend.test_controller;

import com.example.backend.controller.PaymentController;
import com.example.backend.model.payment.Payment;
import com.example.backend.model.payment.PaymentCreateRequest;
import com.example.backend.model.payment.PaymentUpdateRequest;
import com.example.backend.model.user.User;
import com.example.backend.model.user_permission.UserPermission;
import com.example.backend.repository.PaymentRepository;
import com.example.backend.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

public class PaymentControllerTest {

    @Mock
    private PaymentRepository paymentRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private PaymentController paymentController;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    // ---------- CREATE PAYMENT ----------

    @Test
    void createPayment_success_withAssignerAndAssignedUser() {
        Long assignerId = 1L;
        Long targetUserId = 2L;

        PaymentCreateRequest req = new PaymentCreateRequest();
        req.setTitle("Rent");
        req.setCost(500f);
        req.setDueDate(new Date());
        req.setUserId(targetUserId.intValue());

        // Assigner with permissions
        User assigner = mock(User.class);
        UserPermission perms = mock(UserPermission.class);
        when(perms.isAccessPayments()).thenReturn(true);
        when(assigner.getPermissions()).thenReturn(perms);

        User assignedUser = new User();

        when(userRepository.findById(assignerId)).thenReturn(Optional.of(assigner));
        when(userRepository.findById(targetUserId)).thenReturn(Optional.of(assignedUser));
        when(paymentRepository.save(any(Payment.class)))
                .thenAnswer(inv -> {
                    Payment p = inv.getArgument(0);
                    p.setId(99L);
                    return p;
                });

        Payment result = paymentController.createPayment(req, assignerId);

        assertNotNull(result.getId());
        assertEquals("Rent", result.getTitle());
        assertEquals(500f, result.getCost());
        assertFalse(result.isPaid());
        assertEquals(assignedUser, result.getUser());
        assertNotNull(result.getDueDate());
    }

    @Test
    void createPayment_success_noAssignedUser() {
        Long assignerId = 1L;

        PaymentCreateRequest req = new PaymentCreateRequest();
        req.setTitle("Utilities");
        req.setCost(200f);
        req.setDueDate(new Date());
        req.setUserId(0); // no target user

        User assigner = mock(User.class);
        UserPermission perms = mock(UserPermission.class);
        when(perms.isAccessPayments()).thenReturn(true);
        when(assigner.getPermissions()).thenReturn(perms);

        when(userRepository.findById(assignerId)).thenReturn(Optional.of(assigner));
        when(paymentRepository.save(any(Payment.class)))
                .thenAnswer(inv -> inv.getArgument(0));

        Payment result = paymentController.createPayment(req, assignerId);

        assertEquals("Utilities", result.getTitle());
        assertEquals(200f, result.getCost());
        assertFalse(result.isPaid());
        assertNull(result.getUser());
    }

    @Test
    void createPayment_assignerNotFound_throws() {
        Long assignerId = 1L;

        PaymentCreateRequest req = new PaymentCreateRequest();
        req.setTitle("Something");

        when(userRepository.findById(assignerId)).thenReturn(Optional.empty());

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> paymentController.createPayment(req, assignerId));

        assertEquals("User assigning the payment does not exist", ex.getMessage());
        verify(paymentRepository, never()).save(any());
    }

    @Test
    void createPayment_assignerHasNoPermission_throws() {
        Long assignerId = 1L;

        PaymentCreateRequest req = new PaymentCreateRequest();
        req.setTitle("Something");

        User assigner = mock(User.class);
        UserPermission perms = mock(UserPermission.class);
        when(perms.isAccessPayments()).thenReturn(false);
        when(assigner.getPermissions()).thenReturn(perms);

        when(userRepository.findById(assignerId)).thenReturn(Optional.of(assigner));

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> paymentController.createPayment(req, assignerId));

        assertEquals("Assigner does not have permissions to create payments", ex.getMessage());
        verify(paymentRepository, never()).save(any());
    }

    @Test
    void createPayment_assignedUserNotFound_throws() {
        Long assignerId = 1L;
        Long targetUserId = 2L;

        PaymentCreateRequest req = new PaymentCreateRequest();
        req.setTitle("Rent");
        req.setCost(500f);
        req.setDueDate(new Date());
        req.setUserId(targetUserId.intValue());

        User assigner = mock(User.class);
        UserPermission perms = mock(UserPermission.class);
        when(perms.isAccessPayments()).thenReturn(true);
        when(assigner.getPermissions()).thenReturn(perms);

        when(userRepository.findById(assignerId)).thenReturn(Optional.of(assigner));
        when(userRepository.findById(targetUserId)).thenReturn(Optional.empty());

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> paymentController.createPayment(req, assignerId));

        assertEquals("User not found", ex.getMessage());
        verify(paymentRepository, never()).save(any());
    }

    // ---------- GET ALL PAYMENTS ----------

    @Test
    void getAllPayments_returnsList() {
        Payment p = new Payment();
        p.setId(10L);
        List<Payment> list = List.of(p);

        when(paymentRepository.findAll()).thenReturn(list);

        List<Payment> result = paymentController.getAllPayments();

        assertEquals(1, result.size());
        assertEquals(p, result.get(0));
        verify(paymentRepository).findAll();
    }

    // ---------- GET PAYMENT BY ID ----------

    @Test
    void getPaymentById_found() {
        Payment p = new Payment();
        p.setId(5L);

        when(paymentRepository.findById(5L)).thenReturn(Optional.of(p));

        Payment result = paymentController.getPaymentById(5L);

        assertEquals(p, result);
        verify(paymentRepository).findById(5L);
    }

    @Test
    void getPaymentById_notFound_throws() {
        when(paymentRepository.findById(5L)).thenReturn(Optional.empty());

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> paymentController.getPaymentById(5L));

        assertEquals("Payment not found", ex.getMessage());
        verify(paymentRepository).findById(5L);
    }

    // ---------- UPDATE PAYMENT ----------

    @Test
    void updatePayment_updatesAllNonNullFields() {
        Payment existing = new Payment();
        existing.setId(7L);
        existing.setTitle("Old");
        existing.setCost(100f);
        existing.setPaid(false);
        existing.setDueDate(new Date());

        PaymentUpdateRequest req = new PaymentUpdateRequest();
        req.setTitle("New Title");
        req.setCost(150f);
        req.setIsPaid(true);
        req.setDueDate(new Date());

        when(paymentRepository.findById(7L)).thenReturn(Optional.of(existing));
        when(paymentRepository.save(any(Payment.class))).thenAnswer(inv -> inv.getArgument(0));

        Payment updated = paymentController.updatePayment(7L, req);

        assertEquals("New Title", updated.getTitle());
        assertEquals(150f, updated.getCost());
        assertTrue(updated.isPaid());
        assertNotNull(updated.getDueDate());
        verify(paymentRepository).save(existing);
    }

    @Test
    void updatePayment_noFieldsProvided_stillSaves() {
        Payment existing = new Payment();
        existing.setId(7L);
        existing.setTitle("Old");
        existing.setCost(100f);
        existing.setPaid(false);
        Date originalDate = new Date();
        existing.setDueDate(originalDate);

        PaymentUpdateRequest req = new PaymentUpdateRequest();
        // all fields default null

        when(paymentRepository.findById(7L)).thenReturn(Optional.of(existing));
        when(paymentRepository.save(any(Payment.class))).thenAnswer(inv -> inv.getArgument(0));

        Payment updated = paymentController.updatePayment(7L, req);

        assertEquals("Old", updated.getTitle());
        assertEquals(100f, updated.getCost());
        assertFalse(updated.isPaid());
        assertEquals(originalDate, updated.getDueDate());
        verify(paymentRepository).save(existing);
    }

    @Test
    void updatePayment_notFound_throws() {
        PaymentUpdateRequest req = new PaymentUpdateRequest();
        when(paymentRepository.findById(9L)).thenReturn(Optional.empty());

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> paymentController.updatePayment(9L, req));

        assertEquals("Payment not found", ex.getMessage());
        verify(paymentRepository, never()).save(any());
    }

    // ---------- ASSIGN USER TO PAYMENT ----------

    @Test
    void assignUserToPayment_success() {
        Payment payment = new Payment();
        payment.setId(11L);

        User user = new User();
        user.setId(3L);

        when(paymentRepository.findById(11L)).thenReturn(Optional.of(payment));
        when(userRepository.findById(3L)).thenReturn(Optional.of(user));
        when(paymentRepository.save(any(Payment.class))).thenAnswer(inv -> inv.getArgument(0));

        Payment result = paymentController.assignUserToPayment(11L, 3L);

        assertEquals(user, result.getUser());
        verify(paymentRepository).save(payment);
    }

    @Test
    void assignUserToPayment_paymentNotFound_throws() {
        when(paymentRepository.findById(11L)).thenReturn(Optional.empty());

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> paymentController.assignUserToPayment(11L, 3L));

        assertEquals("Payment not found", ex.getMessage());
        verify(userRepository, never()).findById(anyLong());
        verify(paymentRepository, never()).save(any());
    }

    @Test
    void assignUserToPayment_userNotFound_throws() {
        Payment payment = new Payment();
        payment.setId(11L);

        when(paymentRepository.findById(11L)).thenReturn(Optional.of(payment));
        when(userRepository.findById(3L)).thenReturn(Optional.empty());

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> paymentController.assignUserToPayment(11L, 3L));

        assertEquals("User not found", ex.getMessage());
        verify(paymentRepository, never()).save(any());
    }

    // ---------- DELETE PAYMENT ----------

    @Test
    void deletePayment_callsRepositoryDeleteById() {
        paymentController.deletePayment(42L);

        verify(paymentRepository).deleteById(42L);
    }
}
