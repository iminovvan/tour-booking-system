package com.nargiza.tourbooking.dao.impl;

import com.nargiza.tourbooking.config.DatabaseProperties;
import com.nargiza.tourbooking.dao.TourDao;
import com.nargiza.tourbooking.db.ConnectionFactory;
import com.nargiza.tourbooking.db.ConnectionPool;
import com.nargiza.tourbooking.model.Tour;
import com.nargiza.tourbooking.model.enums.TourStatusName;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public class TourDaoJdbcImplTest {
    private ConnectionPool connectionPool;
    private TourDao tourDao;

    @BeforeEach
    void setUp() {
        DatabaseProperties databaseProperties = DatabaseProperties.load();
        ConnectionFactory connectionFactory = new ConnectionFactory();
        connectionPool = new ConnectionPool(connectionFactory, databaseProperties);

        tourDao = new TourDaoJdbcImpl(connectionPool);
    }

    @AfterEach
    void close() {
        connectionPool.close();
    }

    @Test
    void shouldFindTourById() {
        Tour existingTour = findTestTour();
        Long id = existingTour.getId();

        Optional<Tour> tour = tourDao.findById(id);

        Assertions.assertTrue(tour.isPresent());
        Assertions.assertEquals("Test Tour", tour.get().getTitle());
        Assertions.assertEquals("Test Description", tour.get().getDescription());
        Assertions.assertEquals(new BigDecimal("999.99"), tour.get().getPrice());
        Assertions.assertEquals(7, tour.get().getDurationDays());
        Assertions.assertEquals(10, tour.get().getAvailableSeats());
    }

    @Test
    void shouldReturnEmptyWhenTourIdDoesNotExist() {
        Optional<Tour> tour = tourDao.findById(999999L);

        Assertions.assertTrue(tour.isEmpty());
    }

    @Test
    void shouldFindAllTours() {
        List<Tour> tours = tourDao.findAll();

        Assertions.assertFalse(tours.isEmpty());
        Assertions.assertTrue(
                tours.stream().anyMatch(tour -> tour.getTitle().equals("Test Tour"))
        );
    }

    @Test
    void shouldFindToursByLocationId() {
        Tour existingTour = findTestTour();
        Long locationId = existingTour.getLocation().getId();

        List<Tour> tours = tourDao.findByLocationId(locationId);

        Assertions.assertFalse(tours.isEmpty());
        Assertions.assertTrue(
                tours.stream().anyMatch(tour -> tour.getTitle().equals("Test Tour"))
        );
    }

    @Test
    void shouldFindToursByStatusName() {
        List<Tour> tours = tourDao.findByStatusName(TourStatusName.PENDING);

        Assertions.assertFalse(tours.isEmpty());
        Assertions.assertTrue(
                tours.stream().anyMatch(tour -> tour.getTitle().equals("Test Tour"))
        );
    }

    private Tour findTestTour() {
        return tourDao.findAll().stream()
                .filter(tour -> tour.getTitle().equals("Test Tour"))
                .findFirst()
                .orElseThrow();
    }
}
