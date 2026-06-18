package com.nargiza.tourbooking.dao.impl;

import com.nargiza.tourbooking.dao.BookingDao;
import com.nargiza.tourbooking.exception.DaoException;
import com.nargiza.tourbooking.db.ConnectionPool;
import com.nargiza.tourbooking.model.*;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class BookingDaoJdbcImpl implements BookingDao {
    private final ConnectionPool connectionPool;

    private static final String BASE_SELECT =
            "SELECT id, user_id, tour_id, status_id, booked_seats, total_price, created_at FROM bookings ";

    private static final String FIND_BY_ID_SQL = BASE_SELECT + "WHERE id = ?";
    private static final String FIND_ALL_SQL = BASE_SELECT;

    private static final String SAVE_SQL =
            "INSERT INTO bookings (user_id, tour_id, status_id, booked_seats, total_price) " +
                    "VALUES (?, ?, ?, ?, ?) RETURNING id, created_at";

    private static final String UPDATE_SQL =
            "UPDATE bookings SET user_id = ?, tour_id = ?, status_id = ?, booked_seats = ?, total_price = ? " +
                    "WHERE id = ? RETURNING id, user_id, tour_id, status_id, booked_seats, total_price, created_at";

    private static final String DELETE_BY_ID_SQL = "DELETE FROM bookings WHERE id = ?";
    private static final String FIND_BY_USER_ID_SQL = BASE_SELECT + "WHERE user_id = ?";
    private static final String FIND_BY_TOUR_ID_SQL = BASE_SELECT + "WHERE tour_id = ?";
    private static final String UPDATE_STATUS_SQL =
            "UPDATE bookings SET status_id = ? WHERE id = ?";

    public BookingDaoJdbcImpl(ConnectionPool connectionPool) {
        this.connectionPool = connectionPool;
    }

    private Booking mapRow(ResultSet resultSet) throws SQLException {
        Long id = resultSet.getLong("id");
        Long userId = resultSet.getLong("user_id");
        Long tourId = resultSet.getLong("tour_id");
        Long statusId = resultSet.getLong("status_id");
        int bookedSeats = resultSet.getInt("booked_seats");
        BigDecimal totalPrice = resultSet.getBigDecimal("total_price");
        LocalDateTime createdAt = resultSet.getObject("created_at", LocalDateTime.class);

        return new Booking(id, new User(userId), new Tour(tourId), new BookingStatus(statusId), bookedSeats, totalPrice, createdAt);
    }

    @Override
    public List<Booking> findByUserId(Long userId) {
        Connection connection = null;

        try {
            connection = connectionPool.getConnection();

            try (PreparedStatement ps = connection.prepareStatement(FIND_BY_USER_ID_SQL)) {
                ps.setLong(1, userId);

                try (ResultSet rs = ps.executeQuery()) {
                    List<Booking> bookings = new ArrayList<>();

                    while (rs.next()) {
                        bookings.add(mapRow(rs));
                    }

                    return bookings;
                }
            }
        } catch (SQLException e) {
            throw new DaoException("Failed to find booking by user id: " + userId, e);
        } finally {
            if (connection != null) {
                connectionPool.releaseConnection(connection);
            }
        }
    }

    @Override
    public List<Booking> findByTourId(Long tourId) {
        Connection connection = null;

        try {
            connection = connectionPool.getConnection();

            try (PreparedStatement ps = connection.prepareStatement(FIND_BY_TOUR_ID_SQL)) {
                ps.setLong(1, tourId);

                try (ResultSet rs = ps.executeQuery()) {
                    List<Booking> bookings = new ArrayList<>();

                    while (rs.next()) {
                        bookings.add(mapRow(rs));
                    }

                    return bookings;
                }
            }
        } catch (SQLException e) {
            throw new DaoException("Failed to find booking by tour id: " + tourId, e);
        } finally {
            if (connection != null) {
                connectionPool.releaseConnection(connection);
            }
        }
    }

    @Override
    public Optional<Booking> findById(Long id) {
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
            throw new DaoException("Failed to find booking by id: " + id, e);
        } finally {
            if (connection != null) {
                connectionPool.releaseConnection(connection);
            }
        }
    }

    @Override
    public List<Booking> findAll() {
        Connection connection = null;

        try {
            connection = connectionPool.getConnection();

            try (PreparedStatement ps = connection.prepareStatement(FIND_ALL_SQL);
                 ResultSet rs = ps.executeQuery()) {
                List<Booking> bookings = new ArrayList<>();

                while (rs.next()) {
                    bookings.add(mapRow(rs));
                }

                return bookings;
            }
        } catch (SQLException e) {
            throw new DaoException(
                    "Failed to find all bookings", e);
        } finally {
            if (connection != null) {
                connectionPool.releaseConnection(connection);
            }
        }
    }

    @Override
    public Booking save(Booking booking) {
        Connection connection = null;

        try {
            connection = connectionPool.getConnection();

            try (PreparedStatement ps = connection.prepareStatement(SAVE_SQL)) {
                ps.setLong(1, booking.getUser().getId());
                ps.setLong(2, booking.getTour().getId());
                ps.setLong(3, booking.getStatus().getId());
                ps.setInt(4, booking.getBookedSeats());
                ps.setBigDecimal(5, booking.getTotalPrice());

                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        Long generatedId = rs.getLong("id");
                        LocalDateTime createdAt = rs.getObject("created_at", LocalDateTime.class);

                        return new Booking(
                                generatedId,
                                booking.getUser(),
                                booking.getTour(),
                                booking.getStatus(),
                                booking.getBookedSeats(),
                                booking.getTotalPrice(),
                                createdAt
                        );
                    }

                    throw new DaoException("Failed to save booking, no id was generated");
                }
            }
        } catch (SQLException e) {
            throw new DaoException("Failed to save booking: " + booking, e);
        } finally {
            if (connection != null) {
                connectionPool.releaseConnection(connection);
            }
        }
    }

    @Override
    public Booking update(Booking booking) {
        Connection connection = null;

        try {
            connection = connectionPool.getConnection();

            try (PreparedStatement ps = connection.prepareStatement(UPDATE_SQL)) {
                ps.setLong(1, booking.getUser().getId());
                ps.setLong(2, booking.getTour().getId());
                ps.setLong(3, booking.getStatus().getId());
                ps.setInt(4, booking.getBookedSeats());
                ps.setBigDecimal(5, booking.getTotalPrice());
                ps.setLong(6, booking.getId());

                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        return mapRow(rs);
                    }

                    throw new DaoException("Failed to update booking, no rows were affected: " + booking.getId());
                }
            }
        } catch (SQLException e) {
            throw new DaoException("Failed to update booking: " + booking, e);
        } finally {
            if (connection != null) {
                connectionPool.releaseConnection(connection);
            }
        }
    }

    @Override
    public void updateStatus(Long bookingId, Long statusId) {
        Connection connection = null;

        try {
            connection = connectionPool.getConnection();

            try (PreparedStatement ps = connection.prepareStatement(UPDATE_STATUS_SQL)) {
                ps.setLong(1, statusId);
                ps.setLong(2, bookingId);

                int affectedRows = ps.executeUpdate();

                if (affectedRows == 0) {
                    throw new DaoException("Failed to update booking status, no rows were affected: " + bookingId);
                }
            }
        } catch (SQLException e) {
            throw new DaoException("Failed to update booking status by booking id: " + bookingId, e);
        } finally {
            if (connection != null) {
                connectionPool.releaseConnection(connection);
            }
        }
    }

    @Override
    public void deleteById(Long id) {
        Connection connection = null;

        try {
            connection = connectionPool.getConnection();

            try (PreparedStatement ps = connection.prepareStatement(DELETE_BY_ID_SQL)) {
                ps.setLong(1, id);

                int affectedRows = ps.executeUpdate();

                if (affectedRows == 0) {
                    throw new DaoException("Failed to delete booking by id, no rows were affected: " + id);
                }
            }
        } catch (SQLException e) {
            throw new DaoException("Failed to delete booking by id: " + id, e);
        } finally {
            if (connection != null) {
                connectionPool.releaseConnection(connection);
            }
        }
    }
}
