package edu.neu.csye6300.controller;

import edu.neu.csye6300.db.DatabaseManager;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.sql.*;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/commands")
public class CommandHistoryController {

    @GetMapping("/db-history")
    public ResponseEntity<?> getHistory(
            @RequestParam(required = false) String userId,
            @RequestParam(defaultValue = "50") int limit) {

        Connection conn = DatabaseManager.getInstance().getConnection();
        if (conn == null) {
            return ResponseEntity.internalServerError().body(Map.of("error", "DB not connected"));
        }

        String sql = userId != null
            ? "SELECT id, user_id, device_id, action, timestamp FROM command_history WHERE user_id = ? ORDER BY timestamp DESC LIMIT ?"
            : "SELECT id, user_id, device_id, action, timestamp FROM command_history ORDER BY timestamp DESC LIMIT ?";

        List<Map<String, Object>> rows = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            if (userId != null) {
                ps.setString(1, userId);
                ps.setInt(2, limit);
            } else {
                ps.setInt(1, limit);
            }
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Map<String, Object> row = new LinkedHashMap<>();
                row.put("id", rs.getInt("id"));
                row.put("userId", rs.getString("user_id"));
                row.put("deviceId", rs.getString("device_id"));
                row.put("action", rs.getString("action"));
                row.put("timestamp", rs.getTimestamp("timestamp").toString());
                rows.add(row);
            }
        } catch (SQLException e) {
            return ResponseEntity.internalServerError().body(Map.of("error", e.getMessage()));
        }

        return ResponseEntity.ok(Map.of("count", rows.size(), "history", rows));
    }
}
