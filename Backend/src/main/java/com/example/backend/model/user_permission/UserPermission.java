package com.example.backend.model.user_permission;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@Entity
public class UserPermission {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    //payment, event, task , gpa
    private boolean accessPayments = false;
    private boolean accessGpas = false;
    private boolean accessEvents = false;
    private boolean accessTasks = false;

    public UserPermission(boolean accessPayments, boolean accessGpas, boolean accessEvents, boolean accessTasks) {
        this.accessPayments = accessPayments;
        this.accessGpas = accessGpas;
        this.accessEvents = accessEvents;
        this.accessTasks = accessTasks;
    }
}
