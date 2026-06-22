package com.nargiza.tourbooking.service.impl;

import com.nargiza.tourbooking.dao.TourDao;
import com.nargiza.tourbooking.dao.TourStatusDao;
import com.nargiza.tourbooking.exception.NotFoundException;
import com.nargiza.tourbooking.exception.ValidationException;
import com.nargiza.tourbooking.model.Tour;
import com.nargiza.tourbooking.model.TourStatus;
import com.nargiza.tourbooking.model.Location;
import com.nargiza.tourbooking.model.User;
import com.nargiza.tourbooking.model.enums.TourStatusName;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.time.LocalDate;

public class TourServiceImplTest {
    private static final Long TOUR_ID = 1L;
    private static final Long LOCATION_ID = 2L;
    private static final Long APPROVED_STATUS_ID = 3L;
    private static final Long REJECTED_STATUS_ID = 4L;
    private static final String TITLE = "Mountain Escape";
    private static final BigDecimal PRICE = BigDecimal.valueOf(150_000);
    private static final int DURATION_DAYS = 5;
    private static final int AVAILABLE_SEATS = 12;

    private TourDao tourDao;
    private TourStatusDao tourStatusDao;
    private TourServiceImpl tourService;

    private Tour testTour;

    @BeforeEach
    void setUp() {
        // Use mocks so the test focuses only on TourServiceImpl logic.
        this.tourDao = Mockito.mock(TourDao.class);
        this.tourStatusDao = Mockito.mock(TourStatusDao.class);
        this.tourService = new TourServiceImpl(tourDao, tourStatusDao);

        this.testTour = new Tour();
        this.testTour.setId(TOUR_ID);
        this.testTour.setTitle(TITLE);
        this.testTour.setDescription("A five-day mountain tour with guided activities.");
        this.testTour.setPrice(PRICE);
        this.testTour.setDurationDays(DURATION_DAYS);
        this.testTour.setAvailableSeats(AVAILABLE_SEATS);
        this.testTour.setStartDate(LocalDate.now().plusDays(1));
        this.testTour.setLocation(new Location(LOCATION_ID));
        this.testTour.setManager(new User(10L));
        this.testTour.setStatus(new TourStatus(1L, TourStatusName.PENDING));
    }

    @Test
    void findByIdShouldReturnTour() {
        // Arrange: mock DAO behavior.
        Mockito.when(tourDao.findById(TOUR_ID)).thenReturn(Optional.of(testTour));

        // Act: find the tour.
        Optional<Tour> result = tourService.findById(TOUR_ID);

        // Assert: the requested tour is returned.
        Assertions.assertTrue(result.isPresent());
        Assertions.assertEquals(testTour, result.get());

        // Verify: DAO receives the expected ID.
        Mockito.verify(tourDao).findById(TOUR_ID);
    }

    @Test
    void findByIdShouldReturnEmptyOptionalWhenTourDoesNotExist() {
        // Arrange: mock a missing tour.
        Mockito.when(tourDao.findById(TOUR_ID)).thenReturn(Optional.empty());

        // Act: find the tour.
        Optional<Tour> result = tourService.findById(TOUR_ID);

        // Assert: no tour is returned.
        Assertions.assertTrue(result.isEmpty());

        // Verify: DAO receives the expected ID.
        Mockito.verify(tourDao).findById(TOUR_ID);
    }

    @Test
    void findAllShouldReturnTours() {
        // Arrange: mock DAO behavior.
        List<Tour> expectedTours = List.of(testTour);
        Mockito.when(tourDao.findAll()).thenReturn(expectedTours);

        // Act: find all tours.
        List<Tour> result = tourService.findAll();

        // Assert: all tours returned by the DAO are returned by the service.
        Assertions.assertEquals(expectedTours, result);

        // Verify: the service requests all tours from the DAO.
        Mockito.verify(tourDao).findAll();
    }

    @Test
    void findByLocationShouldReturnTours() {
        // Arrange: mock DAO behavior.
        List<Tour> expectedTours = List.of(testTour);
        Mockito.when(tourDao.findByLocationId(LOCATION_ID)).thenReturn(expectedTours);

        // Act: find tours by location.
        List<Tour> result = tourService.findByLocation(LOCATION_ID);

        // Assert: all tours returned by the DAO are returned by the service.
        Assertions.assertEquals(expectedTours, result);

        // Verify: the service requests tours for the expected location.
        Mockito.verify(tourDao).findByLocationId(LOCATION_ID);
    }

    @Test
    void findByLocationShouldReturnEmptyListWhenLocationHasNoTours() {
        // Arrange: mock a location with no tours.
        Mockito.when(tourDao.findByLocationId(LOCATION_ID)).thenReturn(List.of());

        // Act: find tours by location.
        List<Tour> result = tourService.findByLocation(LOCATION_ID);

        // Assert: no tours are returned.
        Assertions.assertTrue(result.isEmpty());

        // Verify: the service requests tours for the expected location.
        Mockito.verify(tourDao).findByLocationId(LOCATION_ID);
    }

    @Test
    void findByStatusShouldReturnTours() {
        // Arrange: mock DAO behavior.
        List<Tour> expectedTours = List.of(testTour);
        Mockito.when(tourDao.findByStatusName(TourStatusName.PENDING)).thenReturn(expectedTours);

        // Act: find tours by status.
        List<Tour> result = tourService.findByStatus(TourStatusName.PENDING);

        // Assert: all tours returned by the DAO are returned by the service.
        Assertions.assertEquals(expectedTours, result);

        // Verify: the service requests tours for the expected status.
        Mockito.verify(tourDao).findByStatusName(TourStatusName.PENDING);
    }

    @Test
    void findByStatusShouldReturnEmptyListWhenStatusHasNoTours() {
        // Arrange: mock a status with no tours.
        Mockito.when(tourDao.findByStatusName(TourStatusName.PENDING)).thenReturn(List.of());

        // Act: find tours by status.
        List<Tour> result = tourService.findByStatus(TourStatusName.PENDING);

        // Assert: no tours are returned.
        Assertions.assertTrue(result.isEmpty());

        // Verify: the service requests tours for the expected status.
        Mockito.verify(tourDao).findByStatusName(TourStatusName.PENDING);
    }

    @Test
    void createShouldReturnCreatedTour() {
        // Arrange: mock DAO behavior.
        TourStatus pendingStatus = new TourStatus(3L, TourStatusName.PENDING);
        Mockito.when(tourDao.save(testTour)).thenReturn(testTour);
        Mockito.when(tourStatusDao.findByName(TourStatusName.PENDING)).thenReturn(Optional.of(pendingStatus));

        // Act: create the tour.
        Tour result = tourService.create(testTour);

        // Assert: the saved tour is returned.
        Assertions.assertEquals(testTour, result);
        Assertions.assertEquals(pendingStatus, result.getStatus());

        // Verify: the service saves the expected tour.
        Mockito.verify(tourStatusDao).findByName(TourStatusName.PENDING);
        Mockito.verify(tourDao).save(testTour);
    }

    @Test
    void updateShouldReturnUpdatedTour() {
        // Arrange: mock DAO behavior.
        testTour.setTitle("Updated Mountain Escape");
        Mockito.when(tourDao.update(testTour)).thenReturn(testTour);

        // Act: update the tour.
        Tour result = tourService.update(testTour);

        // Assert: the updated tour is returned.
        Assertions.assertEquals(testTour, result);
        Assertions.assertEquals("Updated Mountain Escape", result.getTitle());

        // Verify: the service updates the expected tour.
        Mockito.verify(tourDao).update(testTour);
    }

    @Test
    void approveShouldUpdateTourStatusToApproved() {
        // Arrange: mock an existing tour and APPROVED status.
        TourStatus approvedStatus = new TourStatus(APPROVED_STATUS_ID, TourStatusName.APPROVED);
        Mockito.when(tourDao.findById(TOUR_ID)).thenReturn(Optional.of(testTour));
        Mockito.when(tourStatusDao.findByName(TourStatusName.APPROVED)).thenReturn(Optional.of(approvedStatus));

        // Act: approve the tour.
        tourService.approve(TOUR_ID);

        // Verify: the service updates the tour to the APPROVED status.
        Mockito.verify(tourDao).updateStatus(TOUR_ID, APPROVED_STATUS_ID);
    }

    @Test
    void rejectShouldUpdateTourStatusToRejected() {
        // Arrange: mock an existing tour and REJECTED status.
        TourStatus rejectedStatus = new TourStatus(REJECTED_STATUS_ID, TourStatusName.REJECTED);
        Mockito.when(tourDao.findById(TOUR_ID)).thenReturn(Optional.of(testTour));
        Mockito.when(tourStatusDao.findByName(TourStatusName.REJECTED)).thenReturn(Optional.of(rejectedStatus));

        // Act: reject the tour.
        tourService.reject(TOUR_ID);

        // Verify: the service updates the tour to the REJECTED status.
        Mockito.verify(tourDao).updateStatus(TOUR_ID, REJECTED_STATUS_ID);
    }

    @Test
    void approveShouldThrowExceptionWhenTourIsNotPending() {
        // Arrange: mock an already approved tour.
        testTour.setStatus(new TourStatus(APPROVED_STATUS_ID, TourStatusName.APPROVED));
        Mockito.when(tourDao.findById(TOUR_ID)).thenReturn(Optional.of(testTour));

        // Act and assert: an approved tour cannot be approved again.
        Assertions.assertThrows(ValidationException.class, () -> tourService.approve(TOUR_ID));

        // Verify: no status change is sent to the DAO.
        Mockito.verify(tourDao, Mockito.never()).updateStatus(Mockito.anyLong(), Mockito.anyLong());
    }

    @Test
    void approveShouldThrowExceptionWhenTourDoesNotExist() {
        // Arrange: mock a missing tour.
        Mockito.when(tourDao.findById(TOUR_ID)).thenReturn(Optional.empty());

        // Act: attempt to approve the tour.
        NotFoundException exception = Assertions.assertThrows(NotFoundException.class,
                () -> tourService.approve(TOUR_ID));

        // Assert: the service reports the missing tour.
        Assertions.assertEquals("Tour with id: " + TOUR_ID + " not found.", exception.getMessage());

        // Verify: no status lookup or status update occurs.
        Mockito.verify(tourStatusDao, Mockito.never()).findByName(Mockito.any(TourStatusName.class));
        Mockito.verify(tourDao, Mockito.never()).updateStatus(Mockito.anyLong(), Mockito.anyLong());
    }

    @Test
    void approveShouldThrowExceptionWhenApprovedStatusDoesNotExist() {
        // Arrange: mock an existing tour and a missing APPROVED status.
        Mockito.when(tourDao.findById(TOUR_ID)).thenReturn(Optional.of(testTour));
        Mockito.when(tourStatusDao.findByName(TourStatusName.APPROVED)).thenReturn(Optional.empty());

        // Act: attempt to approve the tour.
        NotFoundException exception = Assertions.assertThrows(NotFoundException.class,
                () -> tourService.approve(TOUR_ID));

        // Assert: the service reports the missing status.
        Assertions.assertEquals("Tour status not found: APPROVED", exception.getMessage());

        // Verify: no status update occurs.
        Mockito.verify(tourDao, Mockito.never()).updateStatus(Mockito.anyLong(), Mockito.anyLong());
    }
}
