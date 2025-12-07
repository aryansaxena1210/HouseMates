package com.example.backend.model.payment;

import lombok.Getter;
import lombok.Setter;

import java.util.Date;

@Getter
@Setter
public class PaymentCreateRequest {
    private String title;
    private Float cost;
    private Date dueDate;
    private long userId;
}
