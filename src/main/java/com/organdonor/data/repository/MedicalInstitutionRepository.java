package com.organdonor.data.repository;

import com.organdonor.data.connection.DatabaseConnectionPool;
import com.organdonor.data.entity.MedicalInstitution;
import com.organdonor.data.entity.OrganType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class MedicalInstitutionRepository implements Repository<MedicalInstitution, Integer> {

    private static final Logger logger = LoggerFactory.getLogger(MedicalInstitutionRepository.class);
    private final DatabaseConnectionPool pool;

    public MedicalInstitutionRepository(DatabaseConnectionPool pool) {
        this.pool = pool;
    }

    @Override
    public Optional<MedicalInstitution> findById(Integer id) {
        String sql = "SELECT * FROM medical_institutions WHERE id = ?";
        Connection conn = null;
        try {
            conn = pool.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, id);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) return Optional.of(map(rs));
                }
            }
        } catch (SQLException e) {
            logger.error("Error finding institution id={}", id, e);
        } finally {
            pool.releaseConnection(conn);
        }
        return Optional.empty();
    }

    @Override
    public List<MedicalInstitution> findAll() {
        String sql = "SELECT * FROM medical_institutions WHERE is_active = 1 ORDER BY name";
        List<MedicalInstitution> result = new ArrayList<>();
        Connection conn = null;
        try {
            conn = pool.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) result.add(map(rs));
            }
        } catch (SQLException e) {
            logger.error("Error finding all institutions", e);
        } finally {
            pool.releaseConnection(conn);
        }
        return result;
    }

    @Override
    public MedicalInstitution save(MedicalInstitution entity) {
        
        String sql;
        if (entity.getId() == null) {
            sql = "INSERT INTO medical_institutions (name, city, address, phone, email) VALUES (?,?,?,?,?)";
        } else {
            sql = "UPDATE medical_institutions SET name=?, city=?, address=?, phone=?, email=? WHERE id=?";
        }
        Connection conn = null;
        try {
            conn = pool.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, entity.getName());
                ps.setString(2, entity.getCity());
                ps.setString(3, entity.getAddress());
                ps.setString(4, entity.getPhone());
                ps.setString(5, entity.getEmail());
                if (entity.getId() != null) ps.setInt(6, entity.getId());
                ps.executeUpdate();
                if (entity.getId() == null) {
                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        if (keys.next()) entity.setId(keys.getInt(1));
                    }
                }
            }
        } catch (SQLException e) {
            logger.error("Error saving institution", e);
            throw new RuntimeException(e);
        } finally {
            pool.releaseConnection(conn);
        }
        return entity;
    }

    @Override
    public boolean deleteById(Integer id) {
        String sql = "UPDATE medical_institutions SET is_active = 0 WHERE id = ?";
        Connection conn = null;
        try {
            conn = pool.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, id);
                return ps.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            logger.error("Error deleting institution id={}", id, e);
            return false;
        } finally {
            pool.releaseConnection(conn);
        }
    }

    @Override
    public boolean existsById(Integer id) {
        String sql = "SELECT 1 FROM medical_institutions WHERE id = ?";
        Connection conn = null;
        try {
            conn = pool.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, id);
                try (ResultSet rs = ps.executeQuery()) { return rs.next(); }
            }
        } catch (SQLException e) { return false; }
        finally { pool.releaseConnection(conn); }
    }

    private MedicalInstitution map(ResultSet rs) throws SQLException {
        MedicalInstitution inst = new MedicalInstitution();
        inst.setId(rs.getInt("id"));
        inst.setName(rs.getString("name"));
        inst.setCity(rs.getString("city"));
        inst.setAddress(rs.getString("address"));
        inst.setPhone(rs.getString("phone"));
        inst.setEmail(rs.getString("email"));
        inst.setActive(rs.getInt("is_active") == 1);
        return inst;
    }
}
