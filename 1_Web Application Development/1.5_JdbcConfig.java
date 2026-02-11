// ===================== Configuration (Cursor streaming optimization) =====================
package com.example.demo.config;

import org.springframework.context.annotation.*;
import org.springframework.jdbc.core.JdbcTemplate;

import javax.sql.DataSource;

@Configuration
public class JdbcConfig {

    @Bean
    public JdbcTemplate jdbcTemplate(DataSource ds) {
        JdbcTemplate jdbcTemplate = new JdbcTemplate(ds);
        jdbcTemplate.setFetchSize(10_000);             // Reduce memory pressure
        jdbcTemplate.setMaxRows(0);                    // No upper limit
        return jdbcTemplate;
    }
}