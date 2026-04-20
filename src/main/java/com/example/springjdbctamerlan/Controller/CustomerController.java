package com.example.springjdbctamerlan.Controller;

import com.example.springjdbctamerlan.SpringJdbcTamerlanApplication;
import com.example.springjdbctamerlan.model.Customer;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.rowset.SqlRowSet;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import java.sql.Date;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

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

}

