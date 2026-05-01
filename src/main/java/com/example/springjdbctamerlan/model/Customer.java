package com.example.springjdbctamerlan.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Customer {
    private Integer id;
    private String name;
    private LocalDate birthdate;
    private String country;
    private final List<Product> favoriteProducts = new ArrayList<>();
}
