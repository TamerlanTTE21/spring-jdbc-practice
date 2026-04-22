package com.example.springjdbctamerlan.Controller;
import com.example.springjdbctamerlan.model.Review;
import org.springframework.jdbc.core.RowMapper;
import com.example.springjdbctamerlan.model.Customer;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequiredArgsConstructor
public class ReviewController {
    private final JdbcTemplate jdbcTemplate;

@GetMapping("/reviews")
public List<Review> findAll() {
    String sql = "select * from reviews";
    return jdbcTemplate.query(sql, rowMapper())
}

@GetMapping("/reviews/{id}")
    public Customer findById(@PathVariable int id) {
    String sql = "select * from customers where id = ?";
    return jdbcTemplate.queryForObject(sql, rowMapper(), id)
}
    private RowMapper<Review


             > rowMapper() {
        return (rs, rowNum) -> {
            int id = rs.getInt("id");
            String name = rs.getString("text");
            LocalDateTime created_at = LocalDateTime.parse(rs.getString("created_at"));
            String product_name = rs.getString("product_name");
            Customer customer = (Customer) rs.getObject("customer_id");
            return new Review(id, name, created_at, product_name, customer);
        };
    }
}