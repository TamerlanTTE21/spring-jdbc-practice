
package com.example.springjdbctamerlan.Controller;

import com.example.springjdbctamerlan.model.Customer;
import com.example.springjdbctamerlan.model.Review;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.simple.SimpleJdbcInsert;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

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

    @PostMapping("/reviews")
    public Review create(@RequestBody Review review) {
        SimpleJdbcInsert insert = new SimpleJdbcInsert(jdbcTemplate)
                .withTableName("reviews")
                .usingGeneratedKeyColumns("id");

        Map<String, Object> map = new HashMap<>();
        map.put("text", review.getText());
        map.put("created_at", review.getCreatedAt());
        map.put("product_name", review.getProductName());
        map.put("customer_id", review.getCustomer().getId());

        int id = insert.executeAndReturnKey(map).intValue();
        review.setId(id);

        return review;
    }

    @PutMapping("/reviews")
    public Review update(@RequestBody Review review) {
        String sql = "update reviews set text = ? where id = ?";
        int rowsAffected = jdbcTemplate.update(
                sql,
                review.getText(),
                review.getId()

        );
        if (rowsAffected == 0) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }

        return review;
    }

    @DeleteMapping("/reviews/{id}")
    public void delete(@PathVariable int id) {
        String sql = "delete from reviews where id = ?";
        int rowsAffected = jdbcTemplate.update(sql, id);
        if (rowsAffected == 0) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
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