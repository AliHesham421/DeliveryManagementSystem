package com.ali.deliverymanagementsystem.controller;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/test")
public class TestController {

    private final JdbcTemplate jdbcTemplate;

    public TestController(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @GetMapping
    public String testConnection() {

        String databaseName = jdbcTemplate.queryForObject(
                "SELECT DB_NAME()",
                String.class
        );

        return "Connected successfully to: " + databaseName;
    }
}