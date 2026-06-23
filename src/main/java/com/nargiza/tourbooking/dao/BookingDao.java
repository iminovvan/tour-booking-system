package com.nargiza.tourbooking.dao;

import com.nargiza.tourbooking.dto.PageResult;
import com.nargiza.tourbooking.model.Booking;
import com.nargiza.tourbooking.model.enums.BookingStatusName;

import java.util.List;

public interface BookingDao extends CrudDao<Booking, Long> {
    List<Booking> findByUserId(Long userId);

    List<Booking> findByTourId(Long tourId);

    List<Booking> findByManagerId(Long managerId);

    PageResult<Booking> findPageByManagerId(Long managerId, int page, int size);

    PageResult<Booking> findPageByUserId(Long userId, int page, int size);

    boolean confirmWithSeatReservation(Long bookingId, Long pendingStatusId, Long confirmedStatusId);

    void updateStatus(Long bookingId, Long statusId);
}
