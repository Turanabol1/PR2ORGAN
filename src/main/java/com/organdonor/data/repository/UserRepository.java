package com.organdonor.data.repository;

import com.organdonor.data.connection.DatabaseConnectionPool;
import com.organdonor.data.entity.User;
import com.organdonor.data.entity.User.Role;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class UserRepository implements Repository<User, Integer> {

    private static final Logger log = LoggerFactory.getLogger(UserRepository.class);
    private final DatabaseConnectionPool pool;

    public UserRepository(DatabaseConnectionPool pool) { this.pool = pool; }

    
    public Optional<User> findByUsername(String username) {
        String sql = """
                SELECT u.*, r.name AS role_name
                  FROM users u
                  JOIN roles r ON u.role_id = r.id
                 WHERE u.username = ? AND u.is_active = 1
                """;
        Connection conn = null;
        try {
            conn = pool.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, username);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) return Optional.of(map(rs));
                }
            }
        } catch (SQLException e) { log.error("findByUsername error", e); }
        finally { pool.releaseConnection(conn); }
        return Optional.empty();
    }

    @Override
    public Optional<User> findById(Integer id) {
        String sql = "SELECT u.*, r.name AS role_name FROM users u JOIN roles r ON u.role_id=r.id WHERE u.id=?";
        Connection conn = null;
        try {
            conn = pool.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, id);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) return Optional.of(map(rs));
                }
            }
        } catch (SQLException e) { log.error("findById error", e); }
        finally { pool.releaseConnection(conn); }
        return Optional.empty();
    }

    @Override
    public List<User> findAll() {
        List<User> list = new ArrayList<>();
        String sql = "SELECT u.*, r.name AS role_name FROM users u JOIN roles r ON u.role_id=r.id ORDER BY u.username";
        Connection conn = null;
        try {
            conn = pool.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        } catch (SQLException e) { log.error("findAll error", e); }
        finally { pool.releaseConnection(conn); }
        return list;
    }

    @Override
    public User save(User user) {
        Connection conn = null;
        try {
            conn = pool.getConnection();
            if (user.getId() == null) {
                String sql = "INSERT INTO users (username, password_hash, email, role_id) VALUES (?,?,?,?)";
                try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setString(1, user.getUsername());
                    ps.setString(2, user.getPasswordHash());
                    ps.setString(3, user.getEmail());
                    ps.setInt(4, user.getRoleId());
                    ps.executeUpdate();
                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        if (keys.next()) user.setId(keys.getInt(1));
                    }
                }
            } else {
                String sql = "UPDATE users SET email=?, is_active=? WHERE id=?";
                try (PreparedStatement ps = conn.prepareStatement(sql)) {
                    ps.setString(1, user.getEmail());
                    ps.setInt(2, user.isActive() ? 1 : 0);
                    ps.setInt(3, user.getId());
                    ps.executeUpdate();
                }
            }
        } catch (SQLException e) { log.error("save error", e); throw new RuntimeException(e); }
        finally { pool.releaseConnection(conn); }
        return user;
    }

    @Override
    public boolean deleteById(Integer id) {
        Connection conn = null;
        try {
            conn = pool.getConnection();
            try (PreparedStatement ps = conn.prepareStatement("UPDATE users SET is_active=0 WHERE id=?")) {
                ps.setInt(1, id);
                return ps.executeUpdate() > 0;
            }
        } catch (SQLException e) { return false; }
        finally { pool.releaseConnection(conn); }
    }

    @Override
    public boolean existsById(Integer id) { return findById(id).isPresent(); }

    private User map(ResultSet rs) throws SQLException {
        User u = new User();
        u.setId(rs.getInt("id"));
        u.setUsername(rs.getString("username"));
        u.setPasswordHash(rs.getString("password_hash"));
        u.setEmail(rs.getString("email"));
        u.setRoleId(rs.getInt("role_id"));
        u.setActive(rs.getInt("is_active") == 1);
        try {
            String roleName = rs.getString("role_name");
            if (roleName != null) u.setRole(Role.valueOf(roleName.toUpperCase()));
        } catch (Exception ignored) {}
        return u;
    }
}
