package com.nargiza.tourbooking.dao.impl;

import com.nargiza.tourbooking.dao.BookingDao;
import com.nargiza.tourbooking.exception.DaoException;
import com.nargiza.tourbooking.db.ConnectionPool;
import com.nargiza.tourbooking.dto.PageResult;
import com.nargiza.tourbooking.model.*;
import com.nargiza.tourbooking.model.enums.BookingStatusName;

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
            "SELECT b.id, b.booked_seats, b.total_price, b.created_at, " +
                    "u.id AS user_id, u.first_name AS user_first_name, u.email AS user_email, " +
                    "t.id AS tour_id, t.title AS tour_title, t.manager_id, " +
                    "bs.id AS status_id, bs.name AS status_name " +
                    "FROM bookings b " +
                    "JOIN users u ON b.user_id = u.id " +
                    "JOIN tours t ON b.tour_id = t.id " +
                    "JOIN booking_statuses bs ON b.status_id = bs.id ";

    private static final String FIND_BY_ID_SQL = BASE_SELECT + "WHERE b.id = ?";
    private static final String FIND_ALL_SQL = BASE_SELECT;

    private static final String SAVE_SQL =
            "INSERT INTO bookings (user_id, tour_id, status_id, booked_seats, total_price) " +
                    "VALUES (?, ?, ?, ?, ?) RETURNING id, created_at";

    private static final String UPDATE_SQL =
            "UPDATE bookings SET user_id = ?, tour_id = ?, status_id = ?, booked_seats = ?, total_price = ? " +
                    "WHERE id = ?";

    private static final String DELETE_BY_ID_SQL = "DELETE FROM bookings WHERE id = ?";
    private static final String FIND_BY_USER_ID_SQL = BASE_SELECT + "WHERE b.user_id = ?";
    private static final String FIND_BY_TOUR_ID_SQL = BASE_SELECT + "WHERE b.tour_id = ?";
    private static final String FIND_BY_MANAGER_ID_SQL = BASE_SELECT + "WHERE t.manager_id = ?";
    private static final String FIND_PAGE_BY_MANAGER_ID_SQL = BASE_SELECT +
            "WHERE t.manager_id = ? ORDER BY b.created_at DESC, b.id DESC LIMIT ? OFFSET ?";
    private static final String COUNT_BY_MANAGER_ID_SQL =
            "SELECT COUNT(*) FROM bookings b JOIN tours t ON b.tour_id = t.id WHERE t.manager_id = ?";
    private static final String FIND_PAGE_BY_USER_ID_SQL = BASE_SELECT +
            "WHERE b.user_id = ? ORDER BY b.created_at DESC, b.id DESC LIMIT ? OFFSET ?";
    private static final String COUNT_BY_USER_ID_SQL = "SELECT COUNT(*) FROM bookings WHERE user_id = ?";
    private static final String UPDATE_STATUS_SQL =
            "UPDATE bookings SET status_id = ? WHERE id = ?";

    private static final String CONFIRM_WITH_SEAT_RESERVATION_SQL =
            "WITH pending_booking AS (" +
                    "SELECT tour_id, booked_seats FROM bookings WHERE id = ? AND status_id = ?" +
                    "), reserved_tour AS (" +
                    "UPDATE tours SET available_seats = tours.available_seats - pending_booking.booked_seats " +
                    "FROM pending_booking " +
                    "WHERE tours.id = pending_booking.tour_id " +
                    "AND tours.available_seats >= pending_booking.booked_seats " +
                    "RETURNING tours.id" +
                    ") " +
                    "UPDATE bookings SET status_id = ? " +
                    "WHERE id = ? AND EXISTS (SELECT 1 FROM reserved_tour)";

    public BookingDaoJdbcImpl(ConnectionPool connectionPool) {
        this.connectionPool = connectionPool;
    }

    private Booking mapRow(ResultSet resultSet) throws SQLException {
        Long id = resultSet.getLong("id");
        Long userId = resultSet.getLong("user_id");
        String userFirstName = resultSet.getString("user_first_name");
        String userEmail = resultSet.getString("user_email");
        Long tourId = resultSet.getLong("tour_id");
        String tourTitle = resultSet.getString("tour_title");
        Long managerId = resultSet.getLong("manager_id");
        Long statusId = resultSet.getLong("status_id");
        BookingStatusName statusName = BookingStatusName.valueOf(resultSet.getString("status_name"));
        int bookedSeats = resultSet.getInt("booked_seats");
        BigDecimal totalPrice = resultSet.getBigDecimal("total_price");
        LocalDateTime createdAt = resultSet.getObject("created_at", LocalDateTime.class);

        Tour tour = new Tour(tourId);
        tour.setTitle(tourTitle);
        tour.setManager(new User(managerId));

        User user = new User(userId);
        user.setFirstName(userFirstName);
        user.setEmail(userEmail);

        return new Booking(
                id,
                user,
                tour,
                new BookingStatus(statusId, statusName),
                bookedSeats,
                totalPrice,
                createdAt
        );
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
    public List<Booking> findByManagerId(Long managerId) {
        Connection connection = null;

        try {
            connection = connectionPool.getConnection();

            try (PreparedStatement ps = connection.prepareStatement(FIND_BY_MANAGER_ID_SQL)) {
                ps.setLong(1, managerId);

                try (ResultSet rs = ps.executeQuery()) {
                    List<Booking> bookings = new ArrayList<>();

                    while (rs.next()) {
                        bookings.add(mapRow(rs));
                    }

                    return bookings;
                }
            }
        } catch (SQLException e) {
            throw new DaoException("Failed to find bookings by manager id: " + managerId, e);
        } finally {
            if (connection != null) {
                connectionPool.releaseConnection(connection);
            }
        }
    }

    @Override
    public PageResult<Booking> findPageByManagerId(Long managerId, int requestedPage, int requestedSize) {
        int size = Math.max(1, requestedSize);
        int page = Math.max(0, requestedPage);
        Connection connection = null;

        try {
            connection = connectionPool.getConnection();
            int totalBookings = countBookingsByManager(connection, managerId);
            int totalPages = (int) Math.ceil((double) totalBookings / size);
            page = totalPages > 0 ? Math.min(page, totalPages - 1) : 0;

            try (PreparedStatement ps = connection.prepareStatement(FIND_PAGE_BY_MANAGER_ID_SQL)) {
                ps.setLong(1, managerId);
                ps.setInt(2, size);
                ps.setInt(3, page * size);

                try (ResultSet rs = ps.executeQuery()) {
                    List<Booking> bookings = new ArrayList<>();
                    while (rs.next()) {
                        bookings.add(mapRow(rs));
                    }
                    return new PageResult<>(bookings, page, totalPages);
                }
            }
        } catch (SQLException e) {
            throw new DaoException("Failed to find a page of bookings by manager id: " + managerId, e);
        } finally {
            if (connection != null) {
                connectionPool.releaseConnection(connection);
            }
        }
    }

    @Override
    public PageResult<Booking> findPageByUserId(Long userId, int requestedPage, int requestedSize) {
        int size = Math.max(1, requestedSize);
        int page = Math.max(0, requestedPage);
        Connection connection = null;

        try {
            connection = connectionPool.getConnection();
            int totalBookings = countBookingsByUser(connection, userId);
            int totalPages = (int) Math.ceil((double) totalBookings / size);
            page = totalPages > 0 ? Math.min(page, totalPages - 1) : 0;

            try (PreparedStatement ps = connection.prepareStatement(FIND_PAGE_BY_USER_ID_SQL)) {
                ps.setLong(1, userId);
                ps.setInt(2, size);
                ps.setInt(3, page * size);

                try (ResultSet rs = ps.executeQuery()) {
                    List<Booking> bookings = new ArrayList<>();
                    while (rs.next()) {
                        bookings.add(mapRow(rs));
                    }
                    return new PageResult<>(bookings, page, totalPages);
                }
            }
        } catch (SQLException e) {
            throw new DaoException("Failed to find a page of bookings by user id: " + userId, e);
        } finally {
            if (connection != null) {
                connectionPool.releaseConnection(connection);
            }
        }
    }

    private int countBookingsByManager(Connection connection, Long managerId) throws SQLException {
        try (PreparedStatement ps = connection.prepareStatement(COUNT_BY_MANAGER_ID_SQL)) {
            ps.setLong(1, managerId);

            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    private int countBookingsByUser(Connection connection, Long userId) throws SQLException {
        try (PreparedStatement ps = connection.prepareStatement(COUNT_BY_USER_ID_SQL)) {
            ps.setLong(1, userId);

            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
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

                int affectedRows = ps.executeUpdate();

                if (affectedRows == 0) {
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

        return findById(booking.getId())
                .orElseThrow(() -> new DaoException("Updated booking was not found: " + booking.getId()));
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
    public boolean confirmWithSeatReservation(Long bookingId, Long pendingStatusId, Long confirmedStatusId) {
        Connection connection = null;

        try {
            connection = connectionPool.getConnection();

            try (PreparedStatement ps = connection.prepareStatement(CONFIRM_WITH_SEAT_RESERVATION_SQL)) {
                ps.setLong(1, bookingId);
                ps.setLong(2, pendingStatusId);
                ps.setLong(3, confirmedStatusId);
                ps.setLong(4, bookingId);

                return ps.executeUpdate() == 1;
            }
        } catch (SQLException e) {
            throw new DaoException("Failed to confirm booking and reserve seats: " + bookingId, e);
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
