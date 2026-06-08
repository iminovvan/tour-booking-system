package com.nargiza.tourbooking.dao;

import com.nargiza.tourbooking.model.BookingStatus;
import com.nargiza.tourbooking.model.enums.BookingStatusName;

import java.util.Optional;

public interface BookingStatusDao extends CrudDao<BookingStatus, Long> {
    Optional<BookingStatus> findByName(BookingStatusName name);
}
