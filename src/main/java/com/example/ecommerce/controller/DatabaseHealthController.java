
package com.example.ecommerce.controller;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/health")
public class DatabaseHealthController {

    private final JdbcTemplate jdbcTemplate;

    public DatabaseHealthController(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @GetMapping("/database")
    public Map<String, String> databaseHealth() {

        String databaseName = jdbcTemplate.queryForObject(
                "SELECT DB_NAME()",
                String.class
        );

        return Map.of(
                "status", "CONNECTED",
                "database", databaseName
        );
    }
}