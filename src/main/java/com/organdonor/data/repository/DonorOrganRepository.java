package com.organdonor.data.repository;

import com.organdonor.data.connection.DatabaseConnectionPool;
import com.organdonor.data.entity.DonorOrgan;
import com.organdonor.data.entity.DonorOrgan.Status;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class DonorOrganRepository implements Repository<DonorOrgan, Integer> {

    private static final Logger log = LoggerFactory.getLogger(DonorOrganRepository.class);
    private final DatabaseConnectionPool pool;

    public DonorOrganRepository(DatabaseConnectionPool pool) {
        this.pool = pool;
    }

    
    public List<DonorOrgan> findByDonorId(Integer donorId) {
        String sql = """
                SELECT do2.*, d.first_name||' '||d.last_name AS donor_full_name,
                       ot.name AS organ_type_name
                  FROM donor_organs do2
                  JOIN donors d ON do2.donor_id = d.id
                  JOIN organ_types ot ON do2.organ_type_id = ot.id
                 WHERE do2.donor_id = ?
                 ORDER BY do2.donation_date DESC
                """;
        List<DonorOrgan> list = new ArrayList<>();
        Connection conn = null;
        try {
            conn = pool.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, donorId);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) list.add(map(rs));
                }
            }
        } catch (SQLException e) { log.error("findByDonorId error", e); }
        finally { pool.releaseConnection(conn); }
        return list;
    }

    
    public List<DonorOrgan> findByStatus(Status status) {
        String sql = """
                SELECT do2.*, d.first_name||' '||d.last_name AS donor_full_name,
                       ot.name AS organ_type_name
                  FROM donor_organs do2
                  JOIN donors d ON do2.donor_id = d.id
                  JOIN organ_types ot ON do2.organ_type_id = ot.id
                 WHERE do2.status = ?
                 ORDER BY do2.donation_date DESC
                """;
        List<DonorOrgan> list = new ArrayList<>();
        Connection conn = null;
        try {
            conn = pool.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, status.name());
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) list.add(map(rs));
                }
            }
        } catch (SQLException e) { log.error("findByStatus error", e); }
        finally { pool.releaseConnection(conn); }
        return list;
    }

    
    public List<String[]> getOrganStatistics() {
        String sql = """
                SELECT ot.name,
                       SUM(CASE WHEN do2.status='AVAILABLE'    THEN 1 ELSE 0 END) AS available,
                       SUM(CASE WHEN do2.status='TRANSPLANTED' THEN 1 ELSE 0 END) AS transplanted,
                       SUM(CASE WHEN do2.status='EXPIRED'      THEN 1 ELSE 0 END) AS expired,
                       SUM(CASE WHEN do2.status='REJECTED'     THEN 1 ELSE 0 END) AS rejected
                  FROM organ_types ot
                  LEFT JOIN donor_organs do2 ON ot.id = do2.organ_type_id
                 GROUP BY ot.id, ot.name
                 ORDER BY available DESC
                """;
        List<String[]> list = new ArrayList<>();
        Connection conn = null;
        try {
            conn = pool.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new String[]{
                        rs.getString("name"),
                        String.valueOf(rs.getInt("available")),
                        String.valueOf(rs.getInt("transplanted")),
                        String.valueOf(rs.getInt("expired")),
                        String.valueOf(rs.getInt("rejected"))
                    });
                }
            }
        } catch (SQLException e) { log.error("getOrganStatistics error", e); }
        finally { pool.releaseConnection(conn); }
        return list;
    }

    
    public List<String[]> getDonorsByBloodTypeStats() {
        String sql = """
                SELECT blood_type, COUNT(*) AS cnt
                  FROM donors
                 WHERE status = 'ACTIVE'
                 GROUP BY blood_type
                 ORDER BY cnt DESC
                """;
        List<String[]> list = new ArrayList<>();
        Connection conn = null;
        try {
            conn = pool.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new String[]{ rs.getString("blood_type"), String.valueOf(rs.getInt("cnt")) });
                }
            }
        } catch (SQLException e) { log.error("getDonorsByBloodTypeStats error", e); }
        finally { pool.releaseConnection(conn); }
        return list;
    }

    @Override
    public Optional<DonorOrgan> findById(Integer id) {
        String sql = """
                SELECT do2.*, d.first_name||' '||d.last_name AS donor_full_name,
                       ot.name AS organ_type_name
                  FROM donor_organs do2
                  JOIN donors d ON do2.donor_id = d.id
                  JOIN organ_types ot ON do2.organ_type_id = ot.id
                 WHERE do2.id = ?
                """;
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
    public List<DonorOrgan> findAll() {
        String sql = """
                SELECT do2.*, d.first_name||' '||d.last_name AS donor_full_name,
                       ot.name AS organ_type_name
                  FROM donor_organs do2
                  JOIN donors d ON do2.donor_id = d.id
                  JOIN organ_types ot ON do2.organ_type_id = ot.id
                 ORDER BY do2.donation_date DESC
                """;
        List<DonorOrgan> list = new ArrayList<>();
        Connection conn = null;
        try {
            conn = pool.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        } catch (SQLException e) { log.error("findAll error", e); }
        finally { pool.releaseConnection(conn); }
        return list;
    }

    @Override
    public DonorOrgan save(DonorOrgan e) {
        Connection conn = null;
        try {
            conn = pool.getConnection();
            conn.setAutoCommit(false);
            try {
                if (e.getId() == null) {
                    String sql = "INSERT INTO donor_organs (donor_id, organ_type_id, status, notes) VALUES (?,?,?,?)";
                    try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                        ps.setInt(1, e.getDonorId());
                        ps.setInt(2, e.getOrganTypeId());
                        ps.setString(3, e.getStatus() != null ? e.getStatus().name() : Status.AVAILABLE.name());
                        ps.setString(4, e.getNotes());
                        ps.executeUpdate();
                        try (ResultSet keys = ps.getGeneratedKeys()) {
                            if (keys.next()) e.setId(keys.getInt(1));
                        }
                    }
                } else {
                    String sql = "UPDATE donor_organs SET status=?, notes=? WHERE id=?";
                    try (PreparedStatement ps = conn.prepareStatement(sql)) {
                        ps.setString(1, e.getStatus().name());
                        ps.setString(2, e.getNotes());
                        ps.setInt(3, e.getId());
                        ps.executeUpdate();
                    }
                }
                conn.commit();
                log.info("DonorOrgan saved id={}", e.getId());
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (SQLException ex) {
            log.error("save error", ex);
            throw new RuntimeException("Cannot save donor organ", ex);
        } finally {
            pool.releaseConnection(conn);
        }
        return e;
    }

    @Override
    public boolean deleteById(Integer id) {
        Connection conn = null;
        try {
            conn = pool.getConnection();
            try (PreparedStatement ps = conn.prepareStatement("DELETE FROM donor_organs WHERE id=?")) {
                ps.setInt(1, id);
                int rows = ps.executeUpdate();
                log.info("DonorOrgan deleted id={}", id);
                return rows > 0;
            }
        } catch (SQLException e) { log.error("deleteById error", e); return false; }
        finally { pool.releaseConnection(conn); }
    }

    @Override
    public boolean existsById(Integer id) { return findById(id).isPresent(); }

    private DonorOrgan map(ResultSet rs) throws SQLException {
        DonorOrgan o = new DonorOrgan();
        o.setId(rs.getInt("id"));
        o.setDonorId(rs.getInt("donor_id"));
        o.setOrganTypeId(rs.getInt("organ_type_id"));
        try { o.setDonorFullName(rs.getString("donor_full_name")); } catch (SQLException ignored) {}
        try { o.setOrganTypeName(rs.getString("organ_type_name")); } catch (SQLException ignored) {}
        String dateStr = rs.getString("donation_date");
        if (dateStr != null) {
            try { o.setDonationDate(LocalDateTime.parse(dateStr.replace(" ", "T"))); } catch (Exception ignored) {}
        }
        String statusStr = rs.getString("status");
        if (statusStr != null) {
            try { o.setStatus(Status.valueOf(statusStr.toUpperCase())); } catch (Exception ignored) {}
        }
        o.setNotes(rs.getString("notes"));
        return o;
    }
}
