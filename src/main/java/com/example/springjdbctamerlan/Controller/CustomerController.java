package com.example.springjdbctamerlan.Controller;

import com.example.springjdbctamerlan.SpringJdbcTamerlanApplication;
import com.example.springjdbctamerlan.model.Customer;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.simple.SimpleJdbcInsert;
import org.springframework.jdbc.support.rowset.SqlRowSet;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.sql.Date;
import java.time.LocalDate;
import java.util.*;

@RestController
public class CustomerController {

    private final JdbcTemplate jdbcTemplate;

    public CustomerController(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @GetMapping("/customers")
    public List<Customer> findAll() {
//        SqlRowSet sqlRowSet = jdbcTemplate.queryForRowSet("select * from customers");
//
//        List<Customer> list = new ArrayList<>();
//
//        while(sqlRowSet.next()) {
//            int id = sqlRowSet.getInt("id");
//            String name = sqlRowSet.getString("name");
//            LocalDate birthdate = LocalDate.parse(sqlRowSet.getString("birthdate"));
//            String country = sqlRowSet.getString("country");
//
//            Customer customer = new Customer(id, name, birthdate, country);
//            list.add(customer);
//        }
//        return list;

        String sql = "select * from customers";
        return jdbcTemplate.query(sql, rowMapper());
    }


    @GetMapping("/customers/{id}")
    public Customer findById(@PathVariable int id) {
        String sql = "select * from customers where id = ?";
        return jdbcTemplate.queryForObject(sql, rowMapper(), id);
    }

    private RowMapper<Customer> rowMapper() {
        return (rs, rowNum) -> {
            int id = rs.getInt("id");
            String name = rs.getString("name");
            LocalDate birthdate = LocalDate.parse(rs.getString("birthdate"));
            String coutry = rs.getString("country");
            return new Customer(id, name, birthdate, coutry);
        };
    }

    @PostMapping("/customers")
    public Customer create(@RequestBody Customer customer) {
        SimpleJdbcInsert insert = new SimpleJdbcInsert(jdbcTemplate)
                .withTableName("customers")
                .usingGeneratedKeyColumns("id");

        Map<String, Object> map = new HashMap<>();
        map.put("name", customer.getName());
        map.put("birthdate", customer.getBirthdate());
        map.put("country", customer.getCountry());

        int id = insert.executeAndReturnKey(map).intValue();

        customer.setId(id);
        return customer;
    }

    @PutMapping("/customers")
    public Customer update(@RequestBody Customer customer) {
        String sql = "update customers set name = ?, birthdate = ?, country = ? where id = ?";
        int rowsAffected = jdbcTemplate.update(
                sql,
                customer.getName(),
                customer.getBirthdate(),
                customer.getCountry(),
                customer.getId()
        );
        if (rowsAffected == 0) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }

        return customer;
    }

    @DeleteMapping("/customers/{id}")
    public void delete(@PathVariable int id) {
        String sql = "delete from reviews where customer_id = ?";

        jdbcTemplate.update(sql, id);

        sql = "delete from customers where id = ?";

        int rowsAffected = jdbcTemplate.update(sql, id);
        if(rowsAffected == 0) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
    }
}

