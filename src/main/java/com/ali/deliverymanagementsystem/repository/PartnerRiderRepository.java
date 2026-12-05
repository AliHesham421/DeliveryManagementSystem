package com.ali.deliverymanagementsystem.repository;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.ConnectionCallback;
import org.springframework.stereotype.Repository;
import java.sql.*;
import java.util.*;

@Repository
public class PartnerRiderRepository {
    private final JdbcTemplate jdbc;
    public PartnerRiderRepository(JdbcTemplate jdbc) { this.jdbc = jdbc; }
    public List<Map<String,Object>> rows(String sql, Object... args) { return jdbc.queryForList(sql, args); }
    public Integer number(String sql, Object... args) { return jdbc.queryForObject(sql, Integer.class, args); }
    public int call(String procedure, Object... args) {
        String sql = "{? = call dbo." + procedure + "(" + String.join(",", Collections.nCopies(args.length, "?")) + ")}";
        return jdbc.execute((ConnectionCallback<Integer>) connection -> {
            try (CallableStatement statement = connection.prepareCall(sql)) {
                statement.registerOutParameter(1, Types.INTEGER);
                for (int i = 0; i < args.length; i++) statement.setObject(i + 2, args[i]);
                statement.execute();
                while (statement.getMoreResults() || statement.getUpdateCount() != -1) { }
                return statement.getInt(1);
            }
        });
    }
}
