package com.nargiza.tourbooking.dao;

import com.nargiza.tourbooking.model.Booking;
import com.nargiza.tourbooking.model.enums.BookingStatusName;

import java.util.List;

public interface BookingDao extends CrudDao<Booking, Long> {
    List<Booking> findByUserId(Long userId);
    List<Booking> findByTourId(Long tourId);

    List<Booking> findByManagerId(Long managerId);

    boolean confirmWithSeatReservation(Long bookingId, Long pendingStatusId, Long confirmedStatusId);
    void updateStatus(Long bookingId, Long statusId);
}
