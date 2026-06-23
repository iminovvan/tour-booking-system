package com.nargiza.tourbooking.dao.impl;

import com.nargiza.tourbooking.config.DatabaseProperties;
import com.nargiza.tourbooking.dao.BookingDao;
import com.nargiza.tourbooking.db.ConnectionFactory;
import com.nargiza.tourbooking.db.ConnectionPool;
import com.nargiza.tourbooking.dto.PageResult;
import com.nargiza.tourbooking.exception.DaoException;
import com.nargiza.tourbooking.model.Booking;
import com.nargiza.tourbooking.model.BookingStatus;
import com.nargiza.tourbooking.model.Tour;
import com.nargiza.tourbooking.model.User;
import com.nargiza.tourbooking.model.enums.BookingStatusName;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

class BookingDaoJdbcImplTest {
    private static final int PAGE_SIZE = 6;

    private ConnectionPool connectionPool;
    private BookingDao bookingDao;
    private final List<Long> createdBookingIds = new ArrayList<>();
    private final List<Long> createdTourIds = new ArrayList<>();

    private Long userId;
    private Long managerId;
    private Long locationId;
    private Long approvedTourStatusId;
    private Long pendingBookingStatusId;
    private Long confirmedBookingStatusId;
    private Long cancelledBookingStatusId;

    @BeforeEach
    void setUp() {
        connectionPool = new ConnectionPool(new ConnectionFactory(), DatabaseProperties.load());
        bookingDao = new BookingDaoJdbcImpl(connectionPool);

        userId = findUserIdByRole("USER");
        managerId = findUserIdByRole("MANAGER");
        locationId = findId("SELECT id FROM locations ORDER BY id LIMIT 1", null);
        approvedTourStatusId = findId("SELECT id FROM tour_statuses WHERE name = 'APPROVED'", null);
        pendingBookingStatusId = findId("SELECT id FROM booking_statuses WHERE name = 'PENDING'", null);
        confirmedBookingStatusId = findId("SELECT id FROM booking_statuses WHERE name = 'CONFIRMED'", null);
        cancelledBookingStatusId = findId("SELECT id FROM booking_statuses WHERE name = 'CANCELLED'", null);
    }

    @AfterEach
    void tearDown() {
        if (connectionPool == null) {
            return;
        }

        for (Long bookingId : createdBookingIds) {
            try {
                bookingDao.deleteById(bookingId);
            } catch (DaoException ignored) {
                // A test may already delete its own booking as the behavior being verified.
            }
        }

        for (Long tourId : createdTourIds) {
            deleteTourDirectly(tourId);
        }
        connectionPool.close();
    }

    @Test
    void saveShouldStoreBookingAndReturnGeneratedIdAndCreatedAt() {
        Booking savedBooking = saveTestBooking(2, 20);

        Assertions.assertNotNull(savedBooking.getId());
        Assertions.assertNotNull(savedBooking.getCreatedAt());
        Assertions.assertEquals(userId, savedBooking.getUser().getId());
        Assertions.assertEquals(2, savedBooking.getBookedSeats());
        Assertions.assertEquals(new BigDecimal("199.98"), savedBooking.getTotalPrice());
        Assertions.assertEquals(BookingStatusName.PENDING, savedBooking.getStatus().getName());
    }

    @Test
    void findByIdShouldReturnCompleteBooking() {
        Booking savedBooking = saveTestBooking(2, 20);

        Booking foundBooking = bookingDao.findById(savedBooking.getId()).orElseThrow();

        Assertions.assertEquals(savedBooking.getId(), foundBooking.getId());
        Assertions.assertEquals(userId, foundBooking.getUser().getId());
        Assertions.assertEquals(savedBooking.getTour().getId(), foundBooking.getTour().getId());
        Assertions.assertEquals(managerId, foundBooking.getTour().getManager().getId());
        Assertions.assertEquals(BookingStatusName.PENDING, foundBooking.getStatus().getName());
        Assertions.assertEquals(2, foundBooking.getBookedSeats());
        Assertions.assertEquals(new BigDecimal("199.98"), foundBooking.getTotalPrice());
        Assertions.assertNotNull(foundBooking.getCreatedAt());
    }

    @Test
    void findByIdShouldReturnEmptyWhenBookingDoesNotExist() {
        Assertions.assertTrue(bookingDao.findById(Long.MAX_VALUE).isEmpty());
    }

    @Test
    void findAllAndFilteredFindMethodsShouldContainSavedBooking() {
        Booking savedBooking = saveTestBooking(2, 20);

        List<Booking> allBookings = bookingDao.findAll();
        List<Booking> userBookings = bookingDao.findByUserId(userId);
        List<Booking> tourBookings = bookingDao.findByTourId(savedBooking.getTour().getId());
        List<Booking> managerBookings = bookingDao.findByManagerId(managerId);

        Assertions.assertTrue(allBookings.stream().anyMatch(booking -> booking.getId().equals(savedBooking.getId())));
        Assertions.assertTrue(userBookings.stream().anyMatch(booking -> booking.getId().equals(savedBooking.getId())));
        Assertions.assertTrue(tourBookings.stream().anyMatch(booking -> booking.getId().equals(savedBooking.getId())));
        Assertions
                .assertTrue(managerBookings.stream().anyMatch(booking -> booking.getId().equals(savedBooking.getId())));
        Assertions.assertTrue(userBookings.stream().allMatch(booking -> booking.getUser().getId().equals(userId)));
        Assertions.assertTrue(tourBookings.stream()
                .allMatch(booking -> booking.getTour().getId().equals(savedBooking.getTour().getId())));
        Assertions.assertTrue(
                managerBookings.stream().allMatch(booking -> booking.getTour().getManager().getId().equals(managerId)));
    }

    @Test
    void pagedFindMethodsShouldReturnRequestedBookingPages() {
        Long tourId = createTestTour(20);
        for (int index = 0; index < PAGE_SIZE + 1; index++) {
            saveTestBookingForTour(tourId, 1);
        }

        PageResult<Booking> userPage = bookingDao.findPageByUserId(userId, 0, PAGE_SIZE);
        PageResult<Booking> managerPage = bookingDao.findPageByManagerId(managerId, 0, PAGE_SIZE);
        PageResult<Booking> secondManagerPage = bookingDao.findPageByManagerId(managerId, 1, PAGE_SIZE);

        Assertions.assertEquals(0, userPage.getPage());
        Assertions.assertTrue(userPage.getTotalPages() >= 2);
        Assertions.assertTrue(userPage.getContent().size() <= PAGE_SIZE);
        Assertions.assertTrue(managerPage.getTotalPages() >= 2);
        Assertions.assertTrue(secondManagerPage.getContent().size() >= 1);
        Assertions.assertTrue(secondManagerPage.getContent().size() <= PAGE_SIZE);
    }

    @Test
    void updateShouldStoreChangedBookingValues() {
        Booking savedBooking = saveTestBooking(2, 20);
        savedBooking.setBookedSeats(4);
        savedBooking.setTotalPrice(new BigDecimal("399.96"));
        savedBooking.setStatus(new BookingStatus(cancelledBookingStatusId, BookingStatusName.CANCELLED));

        Booking updatedBooking = bookingDao.update(savedBooking);

        Assertions.assertEquals(4, updatedBooking.getBookedSeats());
        Assertions.assertEquals(new BigDecimal("399.96"), updatedBooking.getTotalPrice());
        Assertions.assertEquals(BookingStatusName.CANCELLED, updatedBooking.getStatus().getName());
    }

    @Test
    void updateStatusShouldChangeBookingStatus() {
        Booking savedBooking = saveTestBooking(2, 20);

        bookingDao.updateStatus(savedBooking.getId(), cancelledBookingStatusId);

        Assertions.assertEquals(BookingStatusName.CANCELLED,
                bookingDao.findById(savedBooking.getId()).orElseThrow().getStatus().getName());
    }

    @Test
    void confirmWithSeatReservationShouldConfirmBookingAndReduceTourSeats() {
        Booking savedBooking = saveTestBooking(3, 10);
        Long tourId = savedBooking.getTour().getId();

        boolean confirmed = bookingDao.confirmWithSeatReservation(savedBooking.getId(), pendingBookingStatusId,
                confirmedBookingStatusId);

        Assertions.assertTrue(confirmed);
        Assertions.assertEquals(BookingStatusName.CONFIRMED,
                bookingDao.findById(savedBooking.getId()).orElseThrow().getStatus().getName());
        Assertions.assertEquals(7, findAvailableSeats(tourId));
    }

    @Test
    void confirmWithSeatReservationShouldNotConfirmWhenTourHasTooFewSeats() {
        Booking savedBooking = saveTestBooking(3, 2);
        Long tourId = savedBooking.getTour().getId();

        boolean confirmed = bookingDao.confirmWithSeatReservation(savedBooking.getId(), pendingBookingStatusId,
                confirmedBookingStatusId);

        Assertions.assertFalse(confirmed);
        Assertions.assertEquals(BookingStatusName.PENDING,
                bookingDao.findById(savedBooking.getId()).orElseThrow().getStatus().getName());
        Assertions.assertEquals(2, findAvailableSeats(tourId));
    }

    @Test
    void deleteByIdShouldRemoveBooking() {
        Booking savedBooking = saveTestBooking(2, 20);

        bookingDao.deleteById(savedBooking.getId());
        createdBookingIds.remove(savedBooking.getId());

        Assertions.assertTrue(bookingDao.findById(savedBooking.getId()).isEmpty());
    }

    @Test
    void mutatingMethodsShouldHandleMissingBookings() {
        Assertions.assertThrows(DaoException.class,
                () -> bookingDao.updateStatus(Long.MAX_VALUE, pendingBookingStatusId));
        Assertions.assertThrows(DaoException.class, () -> bookingDao.deleteById(Long.MAX_VALUE));
        Assertions.assertFalse(bookingDao.confirmWithSeatReservation(Long.MAX_VALUE, pendingBookingStatusId,
                confirmedBookingStatusId));
    }

    private Booking saveTestBooking(int bookedSeats, int availableSeats) {
        return saveTestBookingForTour(createTestTour(availableSeats), bookedSeats);
    }

    private Booking saveTestBookingForTour(Long tourId, int bookedSeats) {
        Booking booking = new Booking();
        booking.setUser(new User(userId));
        booking.setTour(new Tour(tourId));
        booking.setStatus(new BookingStatus(pendingBookingStatusId, BookingStatusName.PENDING));
        booking.setBookedSeats(bookedSeats);
        booking.setTotalPrice(new BigDecimal("99.99").multiply(BigDecimal.valueOf(bookedSeats)));

        Booking savedBooking = bookingDao.save(booking);
        createdBookingIds.add(savedBooking.getId());
        return savedBooking;
    }

    private Long createTestTour(int availableSeats) {
        String sql = "INSERT INTO tours (title, description, price, duration_days, available_seats, start_date, location_id, status_id, manager_id) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?) RETURNING id";
        Connection connection = connectionPool.getConnection();

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, "Booking DAO test tour " + UUID.randomUUID());
            statement.setString(2, "A disposable tour used by BookingDaoJdbcImplTest.");
            statement.setBigDecimal(3, new BigDecimal("99.99"));
            statement.setInt(4, 3);
            statement.setInt(5, availableSeats);
            statement.setObject(6, LocalDate.of(2050, 1, 1));
            statement.setLong(7, locationId);
            statement.setLong(8, approvedTourStatusId);
            statement.setLong(9, managerId);

            try (ResultSet resultSet = statement.executeQuery()) {
                resultSet.next();
                Long tourId = resultSet.getLong(1);
                createdTourIds.add(tourId);
                return tourId;
            }
        } catch (SQLException exception) {
            throw new IllegalStateException("Failed to create BookingDaoJdbcImpl test tour.", exception);
        } finally {
            connectionPool.releaseConnection(connection);
        }
    }

    private Long findUserIdByRole(String roleName) {
        return findId(
                "SELECT u.id FROM users u JOIN roles r ON u.role_id = r.id WHERE r.name = ? ORDER BY u.id LIMIT 1",
                roleName);
    }

    private Long findId(String sql, String parameter) {
        Connection connection = connectionPool.getConnection();
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            if (parameter != null) {
                statement.setString(1, parameter);
            }
            try (ResultSet resultSet = statement.executeQuery()) {
                if (!resultSet.next()) {
                    throw new IllegalStateException("Required test reference data was not found.");
                }
                return resultSet.getLong(1);
            }
        } catch (SQLException exception) {
            throw new IllegalStateException("Failed to prepare BookingDaoJdbcImpl integration test data.", exception);
        } finally {
            connectionPool.releaseConnection(connection);
        }
    }

    private int findAvailableSeats(Long tourId) {
        Connection connection = connectionPool.getConnection();
        try (PreparedStatement statement = connection
                .prepareStatement("SELECT available_seats FROM tours WHERE id = ?")) {
            statement.setLong(1, tourId);
            try (ResultSet resultSet = statement.executeQuery()) {
                resultSet.next();
                return resultSet.getInt(1);
            }
        } catch (SQLException exception) {
            throw new IllegalStateException("Failed to read test tour seats.", exception);
        } finally {
            connectionPool.releaseConnection(connection);
        }
    }

    private void deleteTourDirectly(Long tourId) {
        Connection connection = connectionPool.getConnection();
        try (PreparedStatement statement = connection.prepareStatement("DELETE FROM tours WHERE id = ?")) {
            statement.setLong(1, tourId);
            statement.executeUpdate();
        } catch (SQLException exception) {
            throw new IllegalStateException("Failed to clean up BookingDaoJdbcImpl test tour.", exception);
        } finally {
            connectionPool.releaseConnection(connection);
        }
    }
}
