package com.nargiza.tourbooking.dao.impl;

import com.nargiza.tourbooking.config.DatabaseProperties;
import com.nargiza.tourbooking.dao.TourDao;
import com.nargiza.tourbooking.db.ConnectionFactory;
import com.nargiza.tourbooking.db.ConnectionPool;
import com.nargiza.tourbooking.dto.PageResult;
import com.nargiza.tourbooking.exception.DaoException;
import com.nargiza.tourbooking.model.Location;
import com.nargiza.tourbooking.model.Tour;
import com.nargiza.tourbooking.model.TourStatus;
import com.nargiza.tourbooking.model.User;
import com.nargiza.tourbooking.model.enums.TourStatusName;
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
import java.util.Optional;
import java.util.UUID;

class TourDaoJdbcImplTest {
    private static final int PAGE_SIZE = 6;

    private ConnectionPool connectionPool;
    private TourDao tourDao;
    private final List<Long> createdTourIds = new ArrayList<>();

    private Long locationId;
    private Long managerId;
    private Long pendingStatusId;
    private Long approvedStatusId;

    @BeforeEach
    void setUp() {
        DatabaseProperties databaseProperties = DatabaseProperties.load();
        connectionPool = new ConnectionPool(new ConnectionFactory(), databaseProperties);
        tourDao = new TourDaoJdbcImpl(connectionPool);

        locationId = findFirstLocationId();
        managerId = findManagerId();
        pendingStatusId = findStatusId(TourStatusName.PENDING);
        approvedStatusId = findStatusId(TourStatusName.APPROVED);
    }

    @AfterEach
    void tearDown() {
        if (connectionPool == null) {
            return;
        }

        for (Long tourId : createdTourIds) {
            try {
                tourDao.deleteById(tourId);
            } catch (DaoException ignored) {
                // A test may already delete its own tour as the behavior being verified.
            }
        }
        connectionPool.close();
    }

    @Test
    void saveShouldStoreTourAndReturnGeneratedId() {
        Tour savedTour = saveTestTour(TourStatusName.PENDING, LocalDate.of(2050, 1, 1));

        Assertions.assertNotNull(savedTour.getId());
        Assertions.assertTrue(savedTour.getTitle().startsWith("Test tour "));
        Assertions.assertEquals("A test tour created by TourDaoJdbcImplTest.", savedTour.getDescription());
        Assertions.assertEquals(new BigDecimal("999.99"), savedTour.getPrice());
        Assertions.assertEquals(7, savedTour.getDurationDays());
        Assertions.assertEquals(10, savedTour.getAvailableSeats());
        Assertions.assertEquals(LocalDate.of(2050, 1, 1), savedTour.getStartDate());
        Assertions.assertEquals(locationId, savedTour.getLocation().getId());
        Assertions.assertEquals(TourStatusName.PENDING, savedTour.getStatus().getName());
        Assertions.assertEquals(managerId, savedTour.getManager().getId());
    }

    @Test
    void findByIdShouldReturnCompleteTour() {
        Tour savedTour = saveTestTour(TourStatusName.PENDING, LocalDate.of(2050, 1, 1));

        Tour foundTour = tourDao.findById(savedTour.getId()).orElseThrow();

        Assertions.assertEquals(savedTour.getId(), foundTour.getId());
        Assertions.assertEquals(savedTour.getTitle(), foundTour.getTitle());
        Assertions.assertEquals(savedTour.getDescription(), foundTour.getDescription());
        Assertions.assertEquals(savedTour.getPrice(), foundTour.getPrice());
        Assertions.assertEquals(savedTour.getDurationDays(), foundTour.getDurationDays());
        Assertions.assertEquals(savedTour.getAvailableSeats(), foundTour.getAvailableSeats());
        Assertions.assertEquals(savedTour.getStartDate(), foundTour.getStartDate());
        Assertions.assertEquals(locationId, foundTour.getLocation().getId());
        Assertions.assertEquals(TourStatusName.PENDING, foundTour.getStatus().getName());
        Assertions.assertEquals(managerId, foundTour.getManager().getId());
    }

    @Test
    void findByIdShouldReturnEmptyWhenTourDoesNotExist() {
        Optional<Tour> tour = tourDao.findById(Long.MAX_VALUE);

        Assertions.assertTrue(tour.isEmpty());
    }

    @Test
    void findAllShouldContainSavedTour() {
        Tour savedTour = saveTestTour(TourStatusName.PENDING, LocalDate.of(2050, 1, 1));

        List<Tour> tours = tourDao.findAll();

        Assertions.assertTrue(tours.stream().anyMatch(tour -> tour.getId().equals(savedTour.getId())));
    }

    @Test
    void findByLocationIdShouldReturnOnlyToursFromRequestedLocation() {
        Tour savedTour = saveTestTour(TourStatusName.PENDING, LocalDate.of(2050, 1, 1));

        List<Tour> tours = tourDao.findByLocationId(locationId);

        Assertions.assertTrue(tours.stream().anyMatch(tour -> tour.getId().equals(savedTour.getId())));
        Assertions.assertTrue(tours.stream().allMatch(tour -> tour.getLocation().getId().equals(locationId)));
    }

    @Test
    void findByManagerIdShouldReturnOnlyToursCreatedByRequestedManager() {
        Tour savedTour = saveTestTour(TourStatusName.PENDING, LocalDate.of(2050, 1, 1));

        List<Tour> tours = tourDao.findByManagerId(managerId);

        Assertions.assertTrue(tours.stream().anyMatch(tour -> tour.getId().equals(savedTour.getId())));
        Assertions.assertTrue(tours.stream().allMatch(tour -> tour.getManager().getId().equals(managerId)));
    }

    @Test
    void findByStatusNameShouldReturnOnlyToursWithRequestedStatus() {
        Tour savedTour = saveTestTour(TourStatusName.PENDING, LocalDate.of(2050, 1, 1));

        List<Tour> tours = tourDao.findByStatusName(TourStatusName.PENDING);

        Assertions.assertTrue(tours.stream().anyMatch(tour -> tour.getId().equals(savedTour.getId())));
        Assertions.assertTrue(tours.stream().allMatch(tour -> tour.getStatus().getName() == TourStatusName.PENDING));
    }

    @Test
    void pagedFindMethodsShouldReturnRequestedPageForTours() {
        for (int index = 0; index < PAGE_SIZE + 1; index++) {
            saveTestTour(TourStatusName.PENDING, LocalDate.of(2050, 1, 1).plusDays(index));
        }

        PageResult<Tour> allToursPage = tourDao.findPage(0, PAGE_SIZE);
        PageResult<Tour> pendingToursPage = tourDao.findPageByStatusName(TourStatusName.PENDING, 0, PAGE_SIZE);
        PageResult<Tour> managerToursPage = tourDao.findPageByManagerId(managerId, 0, PAGE_SIZE);
        PageResult<Tour> secondManagerPage = tourDao.findPageByManagerId(managerId, 1, PAGE_SIZE);

        Assertions.assertEquals(0, allToursPage.getPage());
        Assertions.assertTrue(allToursPage.getContent().size() <= PAGE_SIZE);
        Assertions.assertTrue(pendingToursPage.getTotalPages() >= 2);
        Assertions.assertEquals(PAGE_SIZE, pendingToursPage.getContent().size());
        Assertions.assertTrue(managerToursPage.getTotalPages() >= 2);
        Assertions.assertTrue(secondManagerPage.getContent().size() >= 1);
        Assertions.assertTrue(secondManagerPage.getContent().size() <= PAGE_SIZE);
    }

    @Test
    void updateShouldStoreChangedTourValues() {
        Tour savedTour = saveTestTour(TourStatusName.PENDING, LocalDate.of(2050, 1, 1));
        savedTour.setTitle("Updated test tour");
        savedTour.setDescription("An updated description for the JDBC DAO test.");
        savedTour.setPrice(new BigDecimal("1234.56"));
        savedTour.setDurationDays(14);
        savedTour.setAvailableSeats(25);
        savedTour.setStartDate(LocalDate.of(2051, 2, 2));
        savedTour.setStatus(new TourStatus(approvedStatusId, TourStatusName.APPROVED));

        Tour updatedTour = tourDao.update(savedTour);

        Assertions.assertEquals("Updated test tour", updatedTour.getTitle());
        Assertions.assertEquals("An updated description for the JDBC DAO test.", updatedTour.getDescription());
        Assertions.assertEquals(new BigDecimal("1234.56"), updatedTour.getPrice());
        Assertions.assertEquals(14, updatedTour.getDurationDays());
        Assertions.assertEquals(25, updatedTour.getAvailableSeats());
        Assertions.assertEquals(LocalDate.of(2051, 2, 2), updatedTour.getStartDate());
        Assertions.assertEquals(TourStatusName.APPROVED, updatedTour.getStatus().getName());
    }

    @Test
    void updateStatusShouldChangeOnlyTourStatus() {
        Tour savedTour = saveTestTour(TourStatusName.PENDING, LocalDate.of(2050, 1, 1));

        tourDao.updateStatus(savedTour.getId(), approvedStatusId);

        Tour updatedTour = tourDao.findById(savedTour.getId()).orElseThrow();
        Assertions.assertEquals(TourStatusName.APPROVED, updatedTour.getStatus().getName());
        Assertions.assertEquals(savedTour.getTitle(), updatedTour.getTitle());
    }

    @Test
    void deleteByIdShouldRemoveTour() {
        Tour savedTour = saveTestTour(TourStatusName.PENDING, LocalDate.of(2050, 1, 1));

        tourDao.deleteById(savedTour.getId());
        createdTourIds.remove(savedTour.getId());

        Assertions.assertTrue(tourDao.findById(savedTour.getId()).isEmpty());
    }

    @Test
    void deleteByIdShouldThrowWhenTourDoesNotExist() {
        Assertions.assertThrows(DaoException.class, () -> tourDao.deleteById(Long.MAX_VALUE));
    }

    private Tour saveTestTour(TourStatusName statusName, LocalDate startDate) {
        Long statusId = statusName == TourStatusName.PENDING ? pendingStatusId : approvedStatusId;
        Tour tour = new Tour();
        tour.setTitle("Test tour " + UUID.randomUUID());
        tour.setDescription("A test tour created by TourDaoJdbcImplTest.");
        tour.setPrice(new BigDecimal("999.99"));
        tour.setDurationDays(7);
        tour.setAvailableSeats(10);
        tour.setStartDate(startDate);
        tour.setLocation(new Location(locationId));
        tour.setStatus(new TourStatus(statusId, statusName));
        tour.setManager(new User(managerId));

        Tour savedTour = tourDao.save(tour);
        createdTourIds.add(savedTour.getId());
        return savedTour;
    }

    private Long findFirstLocationId() {
        return findId("SELECT id FROM locations ORDER BY id LIMIT 1", null);
    }

    private Long findManagerId() {
        return findId(
                "SELECT u.id FROM users u JOIN roles r ON u.role_id = r.id WHERE r.name = 'MANAGER' ORDER BY u.id LIMIT 1",
                null);
    }

    private Long findStatusId(TourStatusName statusName) {
        return findId("SELECT id FROM tour_statuses WHERE name = ?", statusName.name());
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
            throw new IllegalStateException("Failed to prepare TourDaoJdbcImpl integration test data.", exception);
        } finally {
            connectionPool.releaseConnection(connection);
        }
    }
}
