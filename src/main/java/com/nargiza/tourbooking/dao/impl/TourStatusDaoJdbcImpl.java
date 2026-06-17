package com.nargiza.tourbooking.dao.impl;

import com.nargiza.tourbooking.exception.DaoException;
import com.nargiza.tourbooking.dao.TourStatusDao;
import com.nargiza.tourbooking.db.ConnectionPool;
import com.nargiza.tourbooking.model.TourStatus;
import com.nargiza.tourbooking.model.enums.TourStatusName;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class TourStatusDaoJdbcImpl implements TourStatusDao {
    private final ConnectionPool connectionPool;

    private static final String FIND_BY_ID_SQL =
            "SELECT id, name FROM tour_statuses WHERE id = ?";
    private static final String FIND_BY_NAME_SQL =
            "SELECT id, name FROM tour_statuses WHERE name = ?";
    private static final String FIND_ALL_SQL =
            "SELECT id, name FROM tour_statuses";

    public TourStatusDaoJdbcImpl(ConnectionPool connectionPool) {
        this.connectionPool = connectionPool;
    }

    private TourStatus mapRow(ResultSet rs) throws SQLException {
        return new TourStatus(
                rs.getLong("id"),
                TourStatusName.valueOf(rs.getString("name"))
        );
    }

    @Override
    public Optional<TourStatus> findByName(TourStatusName name) {
        Connection connection = null;

        try {
            connection = connectionPool.getConnection();

            try (PreparedStatement ps = connection.prepareStatement(FIND_BY_NAME_SQL)) {
                ps.setString(1, name.name());

                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        return Optional.of(mapRow(rs));
                    }

                    return Optional.empty();
                }
            }
        } catch (SQLException e) {
            throw new DaoException("Failed to find tour status by name: " + name, e);
        } finally {
            if (connection != null) {
                connectionPool.releaseConnection(connection);
            }
        }
    }

    @Override
    public Optional<TourStatus> findById(Long id) {
        Connection connection = null;

        try {
            connection = connectionPool.getConnection();

            try (PreparedStatement ps = connection.prepareStatement(FIND_BY_ID_SQL)) {
                ps.setLong(1, id);

                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        return Optional.of(mapRow(rs));
                    }

                    return Optional.empty();
                }
            }
        } catch (SQLException e) {
            throw new DaoException("Failed to find tour status by id: " + id, e);
        } finally {
            if (connection != null) {
                connectionPool.releaseConnection(connection);
            }
        }
    }

    @Override
    public List<TourStatus> findAll() {
        Connection connection = null;

        try {
            connection = connectionPool.getConnection();

            try (PreparedStatement ps = connection.prepareStatement(FIND_ALL_SQL);
                 ResultSet rs = ps.executeQuery()) {
                List<TourStatus> statuses = new ArrayList<>();

                while (rs.next()) {
                    statuses.add(mapRow(rs));
                }

                return statuses;
            }
        } catch (SQLException e) {
            throw new DaoException("Failed to find all tour statuses", e);
        } finally {
            if (connection != null) {
                connectionPool.releaseConnection(connection);
            }
        }
    }

    @Override
    public TourStatus save(TourStatus entity) {
        throw new UnsupportedOperationException("Tour statuses are fixed reference data");
    }

    @Override
    public TourStatus update(TourStatus entity) {
        throw new UnsupportedOperationException("Tour statuses are fixed reference data");
    }

    @Override
    public void deleteById(Long id) {
        throw new UnsupportedOperationException("Tour statuses are fixed reference data");
    }
}
