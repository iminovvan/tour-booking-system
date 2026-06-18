package com.nargiza.tourbooking.service.impl;

import com.nargiza.tourbooking.dao.BookingDao;
import com.nargiza.tourbooking.dao.BookingStatusDao;
import com.nargiza.tourbooking.exception.NotFoundException;
import com.nargiza.tourbooking.model.Booking;
import com.nargiza.tourbooking.model.BookingStatus;
import com.nargiza.tourbooking.model.enums.BookingStatusName;
import com.nargiza.tourbooking.service.BookingService;

import java.util.List;
import java.util.Optional;

public class BookingServiceImpl implements BookingService {
    private final BookingDao bookingDao;
    private final BookingStatusDao bookingStatusDao;

    public BookingServiceImpl(BookingDao bookingDao, BookingStatusDao bookingStatusDao) {
        this.bookingDao = bookingDao;
        this.bookingStatusDao = bookingStatusDao;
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
    public Booking create(Booking booking) {
        BookingStatus pendingStatus = bookingStatusDao.findByName(BookingStatusName.PENDING)
                .orElseThrow(() -> new NotFoundException("Booking status with name: " + BookingStatusName.PENDING + " not found."));
        booking.setStatus(pendingStatus); //every new booking is saved with PENDING status

        return bookingDao.save(booking);
    }

    @Override
    public void cancel(Long id) {
        updateStatus(id, BookingStatusName.CANCELLED);
    }

    @Override
    public void confirm(Long id) {
        updateStatus(id, BookingStatusName.CONFIRMED);
    }

    private void updateStatus(Long id, BookingStatusName bookingStatusName) {
        Booking booking = bookingDao.findById(id)
                .orElseThrow(() -> new NotFoundException("Booking with id: " + id + " not found."));

        BookingStatus bookingStatus = bookingStatusDao.findByName(bookingStatusName)
                .orElseThrow(() -> new NotFoundException("Booking status with name: " + bookingStatusName + " not found."));

        bookingDao.updateStatus(booking.getId(), bookingStatus.getId());
    }
}
