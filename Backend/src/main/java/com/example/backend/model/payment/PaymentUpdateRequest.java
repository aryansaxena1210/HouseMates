package com.example.backend.model.payment;

import lombok.Getter;
import lombok.Setter;

import java.util.Date;

@Getter
@Setter
public class PaymentUpdateRequest {
    private String title;
    private Float cost;
    private Boolean isPaid;
    private Date dueDate;
}