package com.gamehub.dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ScoreDAO {
    public record LeaderboardEntry(String username, int score) {}

    public static void saveScore(int userId, String gameCode, int score) {
        if (score <= 0) return;
        String sql = "INSERT INTO scores (user_id, game_code, score) VALUES (?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setString(2, gameCode);
            ps.setInt(3, score);
            ps.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Lỗi lưu điểm MySQL: " + e.getMessage());
        }
    }

    public static List<LeaderboardEntry> getTopScores(String gameCode, int limit) {
        List<LeaderboardEntry> list = new ArrayList<>();
        String sql = """
            SELECT u.username, MAX(s.score) AS best_score
            FROM scores s
            JOIN users u ON s.user_id = u.id
            WHERE s.game_code = ?
            GROUP BY u.id, u.username
            ORDER BY best_score DESC
            LIMIT ?
            """;
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, gameCode);
            ps.setInt(2, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new LeaderboardEntry(
                            rs.getString("username"),
                            rs.getInt("best_score")
                    ));
                }
            }
        } catch (SQLException e) {
            System.err.println("Lỗi tải BXH MySQL: " + e.getMessage());
        }
        return list;
    }
}