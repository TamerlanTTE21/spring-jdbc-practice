
package com.example.springjdbctamerlan.Controller;

import com.example.springjdbctamerlan.model.Customer;
import com.example.springjdbctamerlan.model.Review;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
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
    private static final String SELECT_REVIEWS = """
                select reviews.id           as review_id,
                       reviews.text         as review_text,
                       reviews.created_at   as review_created_at,
                       reviews.product_name as review_product_name,
                       customers.id         as customer_id,
                       customers.name       as customer_name,
                       customers.birthdate  as customer_birthdate,
                       customers.country    as customer_country
                from reviews
                join customers on reviews.customer_id = customers.id
                """;

    @GetMapping("/reviews")
    public List<Review> findAll() {
        return jdbcTemplate.query(SELECT_REVIEWS, getRowMapper());
    }

    @GetMapping("/reviews/{id}")
    public Review findById(@PathVariable int id) {
        String sql = SELECT_REVIEWS + "where reviews.id = ?";
        return jdbcTemplate.queryForObject(sql, getRowMapper(), id);
    }

    private RowMapper<Review> getRowMapper() {
        return (rs, rowNum) -> {
            int reviewId = rs.getInt("review_id");
            String reviewText = rs.getString("review_text");
            LocalDateTime reviewCreatedAt = rs.getTimestamp("review_created_at").toLocalDateTime();
            String reviewProductName = rs.getString("review_product_name");

            int customerId = rs.getInt("customer_id");
            String customerName = rs.getString("customer_name");
            LocalDate customerBirthdate = LocalDate.parse(rs.getString("customer_birthdate"));
            String customerCountry = rs.getString("customer_country");
            Customer customer = new Customer(customerId, customerName, customerBirthdate, customerCountry);

            return new Review(reviewId, reviewText, reviewCreatedAt, reviewProductName, customer);
        };
    }
}