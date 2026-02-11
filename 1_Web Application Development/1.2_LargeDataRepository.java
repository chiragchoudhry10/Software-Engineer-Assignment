// ===================== Repository =====================
package com.example.demo.repo;

import com.example.demo.model.LargeRecord;
import org.springframework.jdbc.core.*;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.util.stream.Stream;

@Repository
public class LargeDataRepository {

    private final JdbcTemplate jdbcTemplate;

    public LargeDataRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    // Stream 1M+ rows using fetch-size & forward-only cursor
    public Stream<LargeRecord> streamAll() {
        return jdbcTemplate.queryForStream(
                "SELECT ID, DATA FROM LARGE_TABLE",
                (ResultSet rs, int rowNum) -> new LargeRecord(
                        rs.getLong("ID"),
                        rs.getString("DATA")
                )
        );
    }
}