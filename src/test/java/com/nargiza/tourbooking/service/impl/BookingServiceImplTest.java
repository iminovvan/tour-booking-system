package com.nargiza.tourbooking.service.impl;

import com.nargiza.tourbooking.dao.BookingDao;
import com.nargiza.tourbooking.dao.BookingStatusDao;
import com.nargiza.tourbooking.dao.TourDao;
import com.nargiza.tourbooking.exception.NotFoundException;
import com.nargiza.tourbooking.exception.ValidationException;
import com.nargiza.tourbooking.model.Booking;
import com.nargiza.tourbooking.model.BookingStatus;
import com.nargiza.tourbooking.model.Tour;
import com.nargiza.tourbooking.model.TourStatus;
import com.nargiza.tourbooking.model.User;
import com.nargiza.tourbooking.model.enums.BookingStatusName;
import com.nargiza.tourbooking.model.enums.TourStatusName;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.time.LocalDate;

public class BookingServiceImplTest {
    private static final Long BOOKING_ID = 1L;
    private static final Long USER_ID = 10L;
    private static final Long TOUR_ID = 2L;
    private static final Long PENDING_STATUS_ID = 3L;
    private static final Long CONFIRMED_STATUS_ID = 4L;
    private static final Long CANCELLED_STATUS_ID = 5L;
    private static final BigDecimal TOUR_PRICE = BigDecimal.valueOf(100.00);
    private static final int AVAILABLE_SEATS = 10;
    private static final int BOOKED_SEATS = 2;

    private BookingDao bookingDao;
    private BookingStatusDao bookingStatusDao;
    private TourDao tourDao;
    private BookingServiceImpl bookingService;

    private Booking testBooking;
    private User testUser;
    private Tour testTour;

    @BeforeEach
    void setUp() {
        this.bookingDao = Mockito.mock(BookingDao.class);
        this.bookingStatusDao = Mockito.mock(BookingStatusDao.class);
        this.tourDao = Mockito.mock(TourDao.class);
        this.bookingService = new BookingServiceImpl(bookingDao, bookingStatusDao, tourDao);

        testUser = new User();
        testUser.setId(USER_ID);

        testTour = new Tour();
        testTour.setId(TOUR_ID);
        testTour.setPrice(TOUR_PRICE);
        testTour.setAvailableSeats(AVAILABLE_SEATS);
        testTour.setStartDate(LocalDate.now().plusDays(1));
        testTour.setStatus(new TourStatus(1L, TourStatusName.APPROVED));

        testBooking = new Booking();
        testBooking.setId(BOOKING_ID);
        testBooking.setUser(testUser);
        testBooking.setTour(testTour);
        testBooking.setBookedSeats(BOOKED_SEATS);
        testBooking.setStatus(new BookingStatus(PENDING_STATUS_ID, BookingStatusName.PENDING));
    }

    @Test
    void findByIdShouldReturnBooking() {
        // Arrange: mock DAO behavior.
        Mockito.when(bookingDao.findById(Mockito.anyLong())).thenReturn(Optional.ofNullable(testBooking));

        // Act: call service method.
        Optional<Booking> result = bookingService.findById(BOOKING_ID);

        // Assert
        Assertions.assertTrue(result.isPresent());
        Assertions.assertEquals(testUser, result.get().getUser());
        Assertions.assertEquals(BOOKING_ID, result.get().getId());
        Assertions.assertEquals(testTour, result.get().getTour());

        // Verify: DAO receives the expected ID.
        Mockito.verify(bookingDao).findById(BOOKING_ID);
    }

    @Test
    void findByIdShouldReturnEmptyOptionalWhenBookingDoesNotExist() {
        // Arrange: mock a missing booking.
        Mockito.when(bookingDao.findById(BOOKING_ID)).thenReturn(Optional.empty());

        // Act: call service method.
        Optional<Booking> result = bookingService.findById(BOOKING_ID);

        // Assert: no booking is returned.
        Assertions.assertTrue(result.isEmpty());

        // Verify: DAO receives the expected ID.
        Mockito.verify(bookingDao).findById(BOOKING_ID);
    }

    @Test
    void findAllShouldReturnBookings() {
        // Arrange: mock DAO behavior.
        List<Booking> expectedBookings = List.of(testBooking);
        Mockito.when(bookingDao.findAll()).thenReturn(expectedBookings);

        // Act: call service method.
        List<Booking> result = bookingService.findAll();

        // Assert: all bookings returned by the DAO are returned by the service.
        Assertions.assertEquals(expectedBookings, result);

        // Verify: the service requests all bookings from the DAO.
        Mockito.verify(bookingDao).findAll();
    }

    @Test
    void findByUserIdShouldReturnBookings() {
        // Arrange: mock DAO behavior.
        List<Booking> expectedBookings = List.of(testBooking);
        Mockito.when(bookingDao.findByUserId(USER_ID)).thenReturn(expectedBookings);

        // Act: call service method.
        List<Booking> result = bookingService.findByUserId(USER_ID);

        // Assert: all bookings returned by the DAO are returned by the service.
        Assertions.assertEquals(expectedBookings, result);

        // Verify: the service requests bookings for the expected user.
        Mockito.verify(bookingDao).findByUserId(USER_ID);
    }

    @Test
    void findByUserIdShouldReturnEmptyListWhenUserHasNoBookings() {
        // Arrange: mock a user with no bookings.
        Mockito.when(bookingDao.findByUserId(USER_ID)).thenReturn(List.of());

        // Act: call service method.
        List<Booking> result = bookingService.findByUserId(USER_ID);

        // Assert: no bookings are returned.
        Assertions.assertTrue(result.isEmpty());

        // Verify: the service requests bookings for the expected user.
        Mockito.verify(bookingDao).findByUserId(USER_ID);
    }

    @Test
    void findByTourIdShouldReturnBookings() {
        // Arrange: mock DAO behavior.
        List<Booking> expectedBookings = List.of(testBooking);
        Mockito.when(bookingDao.findByTourId(TOUR_ID)).thenReturn(expectedBookings);

        // Act: call service method.
        List<Booking> result = bookingService.findByTourId(TOUR_ID);

        // Assert: all bookings returned by the DAO are returned by the service.
        Assertions.assertEquals(expectedBookings, result);

        // Verify: the service requests bookings for the expected tour.
        Mockito.verify(bookingDao).findByTourId(TOUR_ID);
    }

    @Test
    void findByTourIdShouldReturnEmptyListWhenTourHasNoBookings() {
        // Arrange: mock a tour with no bookings.
        Mockito.when(bookingDao.findByTourId(TOUR_ID)).thenReturn(List.of());

        // Act: call service method.
        List<Booking> result = bookingService.findByTourId(TOUR_ID);

        // Assert: no bookings are returned.
        Assertions.assertTrue(result.isEmpty());

        // Verify: the service requests bookings for the expected tour.
        Mockito.verify(bookingDao).findByTourId(TOUR_ID);
    }

    @Test
    void createShouldReturnNewlyCreatedBooking() {
        // Arrange: mock a PENDING status and DAO behavior.
        BookingStatus pendingStatus = new BookingStatus(PENDING_STATUS_ID, BookingStatusName.PENDING);
        Mockito.when(tourDao.findById(TOUR_ID)).thenReturn(Optional.of(testTour));
        Mockito.when(bookingStatusDao.findByName(BookingStatusName.PENDING))
                .thenReturn(Optional.of(pendingStatus));
        Mockito.when(bookingDao.save(Mockito.any(Booking.class))).thenReturn(testBooking);

        // Act: create the booking.
        Booking result = bookingService.create(testBooking);

        // Assert: the created booking has the PENDING status.
        Assertions.assertEquals(testBooking, result);
        Assertions.assertEquals(BookingStatusName.PENDING, result.getStatus().getName());

        // Verify: the service saves a booking with the expected data.
        ArgumentCaptor<Booking> bookingCaptor = ArgumentCaptor.forClass(Booking.class);
        Mockito.verify(bookingDao).save(bookingCaptor.capture());
        Booking savedBooking = bookingCaptor.getValue();

        Mockito.verify(bookingStatusDao).findByName(BookingStatusName.PENDING);
        Assertions.assertEquals(USER_ID, savedBooking.getUser().getId());
        Assertions.assertEquals(TOUR_ID, savedBooking.getTour().getId());
        Assertions.assertEquals(BOOKING_ID, savedBooking.getId());
        Assertions.assertEquals(AVAILABLE_SEATS, savedBooking.getTour().getAvailableSeats());
        Assertions.assertEquals(BOOKED_SEATS, savedBooking.getBookedSeats());
        Assertions.assertEquals(TOUR_PRICE.multiply(BigDecimal.valueOf(BOOKED_SEATS)), savedBooking.getTotalPrice());
    }

    @Test
    void createShouldThrowExceptionWhenBookingStatusNotFound() {
        // Arrange: mock a missing PENDING booking status.
        Mockito.when(tourDao.findById(TOUR_ID)).thenReturn(Optional.of(testTour));
        Mockito.when(bookingStatusDao.findByName(BookingStatusName.PENDING))
                .thenReturn(Optional.empty());

        // Act: attempt to create a booking.
        NotFoundException exception = Assertions.assertThrows(NotFoundException.class,
                () -> bookingService.create(testBooking));

        // Assert: the service reports the missing status.
        Assertions.assertEquals(
                "Booking status with name: PENDING not found.",
                exception.getMessage()
        );

        // Verify: the booking is not saved without a status.
        Mockito.verify(bookingDao, Mockito.never()).save(Mockito.any(Booking.class));
    }

    @Test
    void cancelShouldUpdateBookingStatusToCancelled() {
        // Arrange: mock an existing booking and CANCELLED status.
        BookingStatus cancelledStatus = new BookingStatus(CANCELLED_STATUS_ID, BookingStatusName.CANCELLED);
        Mockito.when(bookingDao.findById(BOOKING_ID)).thenReturn(Optional.of(testBooking));
        Mockito.when(bookingStatusDao.findByName(BookingStatusName.CANCELLED))
                .thenReturn(Optional.of(cancelledStatus));

        // Act: cancel the booking.
        bookingService.cancel(BOOKING_ID);

        // Verify: the service updates the booking to the CANCELLED status.
        Mockito.verify(bookingDao).updateStatus(BOOKING_ID, CANCELLED_STATUS_ID);
    }

    @Test
    void confirmShouldUpdateBookingStatusToConfirmed() {
        // Arrange: mock an existing booking and CONFIRMED status.
        BookingStatus confirmedStatus = new BookingStatus(CONFIRMED_STATUS_ID, BookingStatusName.CONFIRMED);
        Mockito.when(bookingDao.findById(BOOKING_ID)).thenReturn(Optional.of(testBooking));
        Mockito.when(bookingStatusDao.findByName(BookingStatusName.CONFIRMED))
                .thenReturn(Optional.of(confirmedStatus));
        Mockito.when(bookingDao.confirmWithSeatReservation(BOOKING_ID, PENDING_STATUS_ID, CONFIRMED_STATUS_ID))
                .thenReturn(true);

        // Act: confirm the booking.
        bookingService.confirm(BOOKING_ID);

        // Verify: the service confirms the booking and reserves its seats atomically.
        Mockito.verify(bookingDao).confirmWithSeatReservation(BOOKING_ID, PENDING_STATUS_ID, CONFIRMED_STATUS_ID);
    }

    @Test
    void cancelShouldThrowExceptionWhenBookingIsNotPending() {
        // Arrange: an already confirmed booking cannot be cancelled again.
        testBooking.setStatus(new BookingStatus(CONFIRMED_STATUS_ID, BookingStatusName.CONFIRMED));
        Mockito.when(bookingDao.findById(BOOKING_ID)).thenReturn(Optional.of(testBooking));

        // Act and assert.
        Assertions.assertThrows(ValidationException.class, () -> bookingService.cancel(BOOKING_ID));

        // Verify: no database status update is made.
        Mockito.verify(bookingDao, Mockito.never()).updateStatus(Mockito.anyLong(), Mockito.anyLong());
    }

    @Test
    void cancelShouldThrowExceptionWhenBookingDoesNotExist() {
        // Arrange: mock a missing booking.
        Mockito.when(bookingDao.findById(BOOKING_ID)).thenReturn(Optional.empty());

        // Act: attempt to cancel the booking.
        NotFoundException exception = Assertions.assertThrows(NotFoundException.class,
                () -> bookingService.cancel(BOOKING_ID));

        // Assert: the service reports the missing booking.
        Assertions.assertEquals("Booking with id: " + BOOKING_ID + " not found.", exception.getMessage());

        // Verify: no status lookup or status update occurs.
        Mockito.verify(bookingStatusDao, Mockito.never()).findByName(Mockito.any(BookingStatusName.class));
        Mockito.verify(bookingDao, Mockito.never()).updateStatus(Mockito.anyLong(), Mockito.anyLong());
    }

    @Test
    void cancelShouldThrowExceptionWhenCancelledStatusDoesNotExist() {
        // Arrange: mock an existing booking and a missing CANCELLED status.
        Mockito.when(bookingDao.findById(BOOKING_ID)).thenReturn(Optional.of(testBooking));
        Mockito.when(bookingStatusDao.findByName(BookingStatusName.CANCELLED))
                .thenReturn(Optional.empty());

        // Act: attempt to cancel the booking.
        NotFoundException exception = Assertions.assertThrows(NotFoundException.class,
                () -> bookingService.cancel(BOOKING_ID));

        // Assert: the service reports the missing status.
        Assertions.assertEquals("Booking status with name: CANCELLED not found.", exception.getMessage());

        // Verify: no status update occurs.
        Mockito.verify(bookingDao, Mockito.never()).updateStatus(Mockito.anyLong(), Mockito.anyLong());
    }

}
