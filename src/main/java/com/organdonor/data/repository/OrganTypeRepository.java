package com.organdonor.data.repository;

import com.organdonor.data.connection.DatabaseConnectionPool;
import com.organdonor.data.entity.OrganType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class OrganTypeRepository implements Repository<OrganType, Integer> {

    private static final Logger log = LoggerFactory.getLogger(OrganTypeRepository.class);
    private final DatabaseConnectionPool pool;

    public OrganTypeRepository(DatabaseConnectionPool pool) { this.pool = pool; }

    @Override
    public Optional<OrganType> findById(Integer id) {
        Connection conn = null;
        try {
            conn = pool.getConnection();
            try (PreparedStatement ps = conn.prepareStatement("SELECT * FROM organ_types WHERE id=?")) {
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
    public List<OrganType> findAll() {
        List<OrganType> list = new ArrayList<>();
        Connection conn = null;
        try {
            conn = pool.getConnection();
            try (PreparedStatement ps = conn.prepareStatement("SELECT * FROM organ_types ORDER BY name");
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        } catch (SQLException e) { log.error("findAll error", e); }
        finally { pool.releaseConnection(conn); }
        return list;
    }

    @Override
    public OrganType save(OrganType e) { return e; } 

    @Override
    public boolean deleteById(Integer id) { return false; }

    @Override
    public boolean existsById(Integer id) { return findById(id).isPresent(); }

    private OrganType map(ResultSet rs) throws SQLException {
        OrganType o = new OrganType();
        o.setId(rs.getInt("id"));
        o.setName(rs.getString("name"));
        o.setDescription(rs.getString("description"));
        o.setPaired(rs.getInt("is_paired") == 1);
        return o;
    }
}
