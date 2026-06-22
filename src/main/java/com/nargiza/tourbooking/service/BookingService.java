package com.nargiza.tourbooking.service;

import com.nargiza.tourbooking.dto.PageResult;
import com.nargiza.tourbooking.model.Booking;

import java.util.List;
import java.util.Optional;

public interface BookingService {
    Optional<Booking> findById(Long id);

    List<Booking> findAll();

    List<Booking> findByUserId(Long userId);

    List<Booking> findByTourId(Long tourId);

    List<Booking> findByManagerId(Long managerId);

    PageResult<Booking> findPageByManagerId(Long managerId, int page, int size);

    PageResult<Booking> findPageByUserId(Long userId, int page, int size);

    Booking create(Booking booking);

    void cancel(Long id);

    void confirm(Long id);
}
