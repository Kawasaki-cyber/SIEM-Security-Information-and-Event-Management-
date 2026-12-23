package com.minisiem.dao;

import com.minisiem.model.SandboxRun;
import com.minisiem.sandbox.SandboxResult;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class SandboxRunDAO {

    /** sha256 is NOT NULL in the schema, so a file refused before hashing gets 64 zeros. */
    public static final String NO_HASH = "0".repeat(64);

    public void insert(SandboxResult r, int userId) throws SQLException {
        String sql = "INSERT INTO sandbox_runs "
                + "(file_name, sha256, status, lines_read, lines_rejected, duration_ms, user_id) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection c = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            String name = r.fileName().length() > 255 ? r.fileName().substring(0, 255) : r.fileName();
            ps.setString(1, name);
            ps.setString(2, r.sha256() == null ? NO_HASH : r.sha256());
            ps.setString(3, r.status().name());          // SUCCES / ECHEC, same as the ENUM
            ps.setInt(4, r.linesRead());
            ps.setInt(5, r.linesRejected());
            ps.setLong(6, r.durationMs());
            ps.setInt(7, userId);
            ps.executeUpdate();
        }
    }

    public List<SandboxRun> findRecent(int limit) throws SQLException {
        String sql = "SELECT r.id, r.file_name, r.sha256, r.status, r.lines_read, r.lines_rejected, "
                + "r.duration_ms, r.started_at, u.username "
                + "FROM sandbox_runs r JOIN users u ON u.id = r.user_id "
                + "ORDER BY r.started_at DESC, r.id DESC LIMIT ?";
        List<SandboxRun> runs = new ArrayList<>();
        try (Connection c = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    runs.add(new SandboxRun(
                            rs.getLong("id"),
                            rs.getString("file_name"),
                            rs.getString("sha256"),
                            rs.getString("status"),
                            rs.getInt("lines_read"),
                            rs.getInt("lines_rejected"),
                            rs.getLong("duration_ms"),
                            rs.getTimestamp("started_at").toLocalDateTime(),
                            rs.getString("username")));
                }
            }
        }
        return runs;
    }
}
