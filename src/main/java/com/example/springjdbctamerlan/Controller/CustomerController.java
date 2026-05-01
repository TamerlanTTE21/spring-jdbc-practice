package com.example.springjdbctamerlan.Controller;

import com.example.springjdbctamerlan.SpringJdbcTamerlanApplication;
import com.example.springjdbctamerlan.model.Customer;
import com.example.springjdbctamerlan.model.Product;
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
        System.out.println(sql);
        List<Customer> customers = jdbcTemplate.query(sql, rowMapper());

        String sqlForProducts = """
                select products.* from customers_favorite_products cfp
                join products on cfp.product_id = products.id
                where customer_id = ?""";

        for (Customer customer : customers) {
            System.out.println(sqlForProducts);
            List<Product> products = jdbcTemplate.query(sqlForProducts, rowMapperProduct(), customer.getId());
            customer.getFavoriteProducts().addAll(products);

        }
        return customers;
    }



    @GetMapping("/customers/{id}")
    public Customer findById(@PathVariable int id) {
        String sql = "select * from customers where id = ?";
        Customer customer = jdbcTemplate.query(sql, rowMapper(), id)
                .stream()
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));

        String sqlForProducts = """
                select products.* from customers_favorite_products cfp
                join products on cfp.product_id = products.id
                where customer_id = ?""";
        List<Product> products = jdbcTemplate.query(sqlForProducts, rowMapperProduct(), id);
        customer.getFavoriteProducts().addAll(products);
        return customer;
    }

    private RowMapper<Product> rowMapperProduct() {
        return (rs, rowNum) -> {
            int id = rs.getInt("id");
            String name = rs.getString("name");
            Double price = rs.getDouble("price");
            return new Product(id, name, price);
        };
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
        if (rowsAffected == 0) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
    }
}

