package com.example.springjdbctamerlan.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Review {
    private Integer id;
    private String text;
    private LocalDateTime createdAt;
    private String productName;
    private Customer customer;
}
