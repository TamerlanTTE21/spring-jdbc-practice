package com.example.springjdbctamerlan.model;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class Review {
    private int id;
    private String text;
    private LocalDateTime createdAt;
    private String productName;
    private Customer customer;
}
