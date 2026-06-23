package com.nargiza.tourbooking.dao.impl;

import com.nargiza.tourbooking.dao.BookingStatusDao;
import com.nargiza.tourbooking.exception.DaoException;
import com.nargiza.tourbooking.db.ConnectionPool;
import com.nargiza.tourbooking.model.BookingStatus;
import com.nargiza.tourbooking.model.enums.BookingStatusName;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class BookingStatusDaoJdbcImpl implements BookingStatusDao {
    private final ConnectionPool connectionPool;

    private static final String FIND_BY_ID_SQL = "SELECT id, name FROM booking_statuses WHERE id = ?";
    private static final String FIND_BY_NAME_SQL = "SELECT id, name FROM booking_statuses WHERE name = ?";
    private static final String FIND_ALL_SQL = "SELECT id, name FROM booking_statuses";

    public BookingStatusDaoJdbcImpl(ConnectionPool connectionPool) {
        this.connectionPool = connectionPool;
    }

    private BookingStatus mapRow(ResultSet resultSet) throws SQLException {
        Long id = resultSet.getLong("id");
        BookingStatusName name = BookingStatusName.valueOf(resultSet.getString("name"));

        return new BookingStatus(id, name);
    }

    @Override
    public Optional<BookingStatus> findByName(BookingStatusName name) {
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
            throw new DaoException("Failed to find booking status by name: " + name, e);
        } finally {
            if (connection != null) {
                connectionPool.releaseConnection(connection);
            }
        }
    }

    @Override
    public Optional<BookingStatus> findById(Long id) {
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
            throw new DaoException("Failed to find booking status by id: " + id, e);
        } finally {
            if (connection != null) {
                connectionPool.releaseConnection(connection);
            }
        }
    }

    @Override
    public List<BookingStatus> findAll() {
        Connection connection = null;

        try {
            connection = connectionPool.getConnection();

            try (PreparedStatement ps = connection.prepareStatement(FIND_ALL_SQL);
                    ResultSet rs = ps.executeQuery()) {
                List<BookingStatus> bookingStatuses = new ArrayList<>();

                while (rs.next()) {
                    bookingStatuses.add(mapRow(rs));
                }

                return bookingStatuses;
            }
        } catch (SQLException e) {
            throw new DaoException("Failed to find all booking statuses", e);
        } finally {
            if (connection != null) {
                connectionPool.releaseConnection(connection);
            }
        }
    }

    @Override
    public BookingStatus save(BookingStatus entity) {
        throw new UnsupportedOperationException("Booking statuses are fixed reference data");
    }

    @Override
    public BookingStatus update(BookingStatus entity) {
        throw new UnsupportedOperationException("Booking statuses are fixed reference data");
    }

    @Override
    public void deleteById(Long id) {
        throw new UnsupportedOperationException("Booking statuses are fixed reference data");
    }
}
