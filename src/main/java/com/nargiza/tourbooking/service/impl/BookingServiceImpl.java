package com.nargiza.tourbooking.service.impl;

import com.nargiza.tourbooking.dao.BookingDao;
import com.nargiza.tourbooking.dao.BookingStatusDao;
import com.nargiza.tourbooking.dao.TourDao;
import com.nargiza.tourbooking.dto.PageResult;
import com.nargiza.tourbooking.exception.NotFoundException;
import com.nargiza.tourbooking.exception.ValidationException;
import com.nargiza.tourbooking.model.Booking;
import com.nargiza.tourbooking.model.BookingStatus;
import com.nargiza.tourbooking.model.Tour;
import com.nargiza.tourbooking.model.enums.BookingStatusName;
import com.nargiza.tourbooking.model.enums.TourStatusName;
import com.nargiza.tourbooking.service.BookingService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Optional;
import java.time.LocalDate;

public class BookingServiceImpl implements BookingService {
    private static final Logger logger = LoggerFactory.getLogger(BookingServiceImpl.class);

    private final BookingDao bookingDao;
    private final BookingStatusDao bookingStatusDao;
    private final TourDao tourDao;

    public BookingServiceImpl(BookingDao bookingDao, BookingStatusDao bookingStatusDao, TourDao tourDao) {
        this.bookingDao = bookingDao;
        this.bookingStatusDao = bookingStatusDao;
        this.tourDao = tourDao;
    }

    @Override
    public Optional<Booking> findById(Long id) {
        return bookingDao.findById(id);
    }

    @Override
    public List<Booking> findAll() {
        return bookingDao.findAll();
    }

    @Override
    public List<Booking> findByUserId(Long userId) {
        return bookingDao.findByUserId(userId);
    }

    @Override
    public List<Booking> findByTourId(Long tourId) {
        return bookingDao.findByTourId(tourId);
    }

    @Override
    public List<Booking> findByManagerId(Long managerId) {
        return bookingDao.findByManagerId(managerId);
    }

    @Override
    public PageResult<Booking> findPageByManagerId(Long managerId, int page, int size) {
        return bookingDao.findPageByManagerId(managerId, page, size);
    }

    @Override
    public PageResult<Booking> findPageByUserId(Long userId, int page, int size) {
        return bookingDao.findPageByUserId(userId, page, size);
    }

    @Override
    public Booking create(Booking booking) {
        if (booking == null || booking.getTour() == null || booking.getTour().getId() == null) {
            throw new ValidationException("A tour must be selected.");
        }
        if (booking.getUser() == null || booking.getUser().getId() == null) {
            throw new ValidationException("A user must be assigned to the booking.");
        }

        Tour tour = tourDao.findById(booking.getTour().getId())
                .orElseThrow(() -> new NotFoundException("Tour not found."));

        if (tour.getStatus().getName() != TourStatusName.APPROVED) {
            throw new ValidationException("Only approved tours can be booked.");
        }

        if (tour.getStartDate() == null || !tour.getStartDate().isAfter(LocalDate.now())) {
            throw new ValidationException("Bookings are closed because this tour has already started.");
        }

        if (booking.getBookedSeats() < 1) {
            throw new ValidationException("Booked seats must be at least 1.");
        }

        if (booking.getBookedSeats() > tour.getAvailableSeats()) {
            throw new ValidationException("Not enough available seats.");
        }

        BookingStatus pendingStatus = bookingStatusDao.findByName(BookingStatusName.PENDING)
                .orElseThrow(() -> new NotFoundException("Booking status with name: " + BookingStatusName.PENDING + " not found."));

        // Use the database tour and calculate the price on the server.
        booking.setTour(tour);
        booking.setTotalPrice(tour.getPrice().multiply(java.math.BigDecimal.valueOf(booking.getBookedSeats())));
        booking.setStatus(pendingStatus);

        Booking savedBooking = bookingDao.save(booking);
        logger.info("Booking created: bookingId={}, tourId={}, userId={}, seats={}",
                savedBooking.getId(), tour.getId(),
                booking.getUser() == null ? null : booking.getUser().getId(), booking.getBookedSeats());
        return savedBooking;
    }

    @Override
    public void cancel(Long id) {
        updateStatus(id, BookingStatusName.CANCELLED);
        logger.info("Booking cancelled: bookingId={}", id);
    }

    @Override
    public void confirm(Long id) {
        Booking booking = findPendingBooking(id);
        BookingStatus confirmedStatus = bookingStatusDao.findByName(BookingStatusName.CONFIRMED)
                .orElseThrow(() -> new NotFoundException("Booking status with name: " + BookingStatusName.CONFIRMED + " not found."));

        boolean confirmed = bookingDao.confirmWithSeatReservation(
                booking.getId(),
                booking.getStatus().getId(),
                confirmedStatus.getId()
        );

        if (!confirmed) {
            throw new ValidationException("Not enough available seats to confirm this booking.");
        }

        logger.info("Booking confirmed: bookingId={}, tourId={}", booking.getId(), booking.getTour().getId());
    }

    private void updateStatus(Long id, BookingStatusName bookingStatusName) {
        Booking booking = findPendingBooking(id);

        BookingStatus bookingStatus = bookingStatusDao.findByName(bookingStatusName)
                .orElseThrow(() -> new NotFoundException("Booking status with name: " + bookingStatusName + " not found."));

        bookingDao.updateStatus(booking.getId(), bookingStatus.getId());
    }

    private Booking findPendingBooking(Long id) {
        Booking booking = bookingDao.findById(id)
                .orElseThrow(() -> new NotFoundException("Booking with id: " + id + " not found."));

        if (booking.getStatus().getName() != BookingStatusName.PENDING) {
            throw new ValidationException("Only pending bookings can be cancelled or confirmed.");
        }

        return booking;
    }
}
