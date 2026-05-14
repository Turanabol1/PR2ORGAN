package com.organdonor.data.repository;

import com.organdonor.data.connection.DatabaseConnectionPool;
import com.organdonor.data.entity.Donor;
import com.organdonor.data.entity.Donor.BloodType;
import com.organdonor.data.entity.Donor.Gender;
import com.organdonor.data.entity.Donor.Status;
import com.organdonor.data.mapper.DonorMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class DonorRepositoryImpl implements DonorRepository {

    private static final Logger logger = LoggerFactory.getLogger(DonorRepositoryImpl.class);

    private final DatabaseConnectionPool pool;
    private final DonorMapper mapper;

    public DonorRepositoryImpl(DatabaseConnectionPool pool) {
        this.pool   = pool;
        this.mapper = new DonorMapper();
    }

    @Override
    public Optional<Donor> findById(Integer id) {
        String sql = """
                SELECT d.*, mi.name AS institution_name
                  FROM donors d
                  LEFT JOIN medical_institutions mi ON d.institution_id = mi.id
                 WHERE d.id = ?
                """;
        Connection conn = null;
        try {
            conn = pool.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, id);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        return Optional.of(mapper.mapRow(rs));
                    }
                }
            }
        } catch (SQLException e) {
            logger.error("Error finding donor by id={}", id, e);
        } finally {
            pool.releaseConnection(conn);
        }
        return Optional.empty();
    }

    @Override
    public List<Donor> findAll() {
        String sql = """
                SELECT d.*, mi.name AS institution_name
                  FROM donors d
                  LEFT JOIN medical_institutions mi ON d.institution_id = mi.id
                 ORDER BY d.last_name, d.first_name
                """;
        return executeQuery(sql);
    }

    @Override
    public List<Donor> findByLastName(String lastName) {
        String sql = """
                SELECT d.*, mi.name AS institution_name
                  FROM donors d
                  LEFT JOIN medical_institutions mi ON d.institution_id = mi.id
                 WHERE LOWER(d.last_name) LIKE LOWER(?)
                 ORDER BY d.last_name, d.first_name
                """;
        return executeQueryWithParam(sql, "%" + lastName + "%");
    }

    @Override
    public List<Donor> findByBloodType(BloodType bloodType) {
        String sql = """
                SELECT d.*, mi.name AS institution_name
                  FROM donors d
                  LEFT JOIN medical_institutions mi ON d.institution_id = mi.id
                 WHERE d.blood_type = ?
                 ORDER BY d.last_name
                """;
        return executeQueryWithParam(sql, bloodType.getDisplay());
    }

    @Override
    public List<Donor> findByStatus(Status status) {
        String sql = """
                SELECT d.*, mi.name AS institution_name
                  FROM donors d
                  LEFT JOIN medical_institutions mi ON d.institution_id = mi.id
                 WHERE d.status = ?
                 ORDER BY d.last_name
                """;
        return executeQueryWithParam(sql, status.name());
    }

    @Override
    public List<Donor> search(String query) {
        String sql = """
                SELECT d.*, mi.name AS institution_name
                  FROM donors d
                  LEFT JOIN medical_institutions mi ON d.institution_id = mi.id
                 WHERE LOWER(d.first_name) LIKE LOWER(?)
                    OR LOWER(d.last_name)  LIKE LOWER(?)
                    OR d.phone LIKE ?
                    OR LOWER(d.email) LIKE LOWER(?)
                 ORDER BY d.last_name
                """;
        String like = "%" + query + "%";
        Connection conn = null;
        List<Donor> result = new ArrayList<>();
        try {
            conn = pool.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, like);
                ps.setString(2, like);
                ps.setString(3, like);
                ps.setString(4, like);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) result.add(mapper.mapRow(rs));
                }
            }
        } catch (SQLException e) {
            logger.error("Error searching donors with query={}", query, e);
        } finally {
            pool.releaseConnection(conn);
        }
        return result;
    }

    @Override
    public int countByStatus(Status status) {
        String sql = "SELECT COUNT(*) FROM donors WHERE status = ?";
        Connection conn = null;
        try {
            conn = pool.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, status.name());
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) return rs.getInt(1);
                }
            }
        } catch (SQLException e) {
            logger.error("Error counting donors by status", e);
        } finally {
            pool.releaseConnection(conn);
        }
        return 0;
    }

    @Override
    public Donor save(Donor donor) {
        if (donor.getId() == null) {
            return insert(donor);
        } else {
            return update(donor);
        }
    }

    private Donor insert(Donor d) {
        String sql = """
                INSERT INTO donors
                    (first_name, last_name, birth_date, gender, blood_type,
                     phone, email, address, institution_id, status, notes)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;
        Connection conn = null;
        try {
            conn = pool.getConnection();
            conn.setAutoCommit(false);
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                setDonorParams(ps, d);
                ps.executeUpdate();
                try (Statement st = conn.createStatement();
                     ResultSet rs = st.executeQuery("SELECT last_insert_rowid()")) {
                    if (rs.next()) d.setId(rs.getInt(1));
                }
                conn.commit();
                logger.info("Donor inserted with id={}", d.getId());
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (SQLException e) {
            logger.error("Error inserting donor", e);
            throw new RuntimeException("Cannot insert donor", e);
        } finally {
            pool.releaseConnection(conn);
        }
        return d;
    }

    private Donor update(Donor d) {
        String sql = """
                UPDATE donors SET
                    first_name = ?, last_name = ?, birth_date = ?, gender = ?,
                    blood_type = ?, phone = ?, email = ?, address = ?,
                    institution_id = ?, status = ?, notes = ?
                 WHERE id = ?
                """;
        Connection conn = null;
        try {
            conn = pool.getConnection();
            conn.setAutoCommit(false);
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                setDonorParams(ps, d);
                ps.setInt(12, d.getId());
                ps.executeUpdate();
                conn.commit();
                logger.info("Donor updated id={}", d.getId());
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (SQLException e) {
            logger.error("Error updating donor", e);
            throw new RuntimeException("Cannot update donor", e);
        } finally {
            pool.releaseConnection(conn);
        }
        return d;
    }

    private void setDonorParams(PreparedStatement ps, Donor d) throws SQLException {
        ps.setString(1, d.getFirstName());
        ps.setString(2, d.getLastName());
        ps.setString(3, d.getBirthDate() != null ? d.getBirthDate().toString() : null);
        ps.setString(4, d.getGender() != null ? d.getGender().name() : null);
        ps.setString(5, d.getBloodType() != null ? d.getBloodType().getDisplay() : null);
        ps.setString(6, d.getPhone());
        ps.setString(7, d.getEmail());
        ps.setString(8, d.getAddress());
        if (d.getInstitutionId() != null) ps.setInt(9, d.getInstitutionId());
        else ps.setNull(9, Types.INTEGER);
        ps.setString(10, d.getStatus() != null ? d.getStatus().name() : Status.ACTIVE.name());
        ps.setString(11, d.getNotes());
    }

    @Override
    public boolean deleteById(Integer id) {
        String sql = "DELETE FROM donors WHERE id = ?";
        Connection conn = null;
        try {
            conn = pool.getConnection();
            conn.setAutoCommit(false);
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, id);
                int rows = ps.executeUpdate();
                conn.commit();
                logger.info("Donor deleted id={}, rows={}", id, rows);
                return rows > 0;
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (SQLException e) {
            logger.error("Error deleting donor id={}", id, e);
            return false;
        } finally {
            pool.releaseConnection(conn);
        }
    }

    @Override
    public boolean existsById(Integer id) {
        String sql = "SELECT 1 FROM donors WHERE id = ?";
        Connection conn = null;
        try {
            conn = pool.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, id);
                try (ResultSet rs = ps.executeQuery()) {
                    return rs.next();
                }
            }
        } catch (SQLException e) {
            logger.error("Error checking donor existence id={}", id, e);
            return false;
        } finally {
            pool.releaseConnection(conn);
        }
    }

    

    private List<Donor> executeQuery(String sql) {
        List<Donor> result = new ArrayList<>();
        Connection conn = null;
        try {
            conn = pool.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) result.add(mapper.mapRow(rs));
            }
        } catch (SQLException e) {
            logger.error("Error executing query", e);
        } finally {
            pool.releaseConnection(conn);
        }
        return result;
    }

    private List<Donor> executeQueryWithParam(String sql, String param) {
        List<Donor> result = new ArrayList<>();
        Connection conn = null;
        try {
            conn = pool.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, param);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) result.add(mapper.mapRow(rs));
                }
            }
        } catch (SQLException e) {
            logger.error("Error executing parameterized query", e);
        } finally {
            pool.releaseConnection(conn);
        }
        return result;
    }
}
