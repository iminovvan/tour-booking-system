package com.nargiza.tourbooking.dao;

import com.nargiza.tourbooking.exception.DaoException;
import com.nargiza.tourbooking.model.BookingStatus;
import com.nargiza.tourbooking.model.enums.BookingStatusName;

import java.util.Optional;

public interface BookingStatusDao extends CrudDao<BookingStatus, Long> {
    /**
     * Finds a booking status by name.
     *
     * @param name booking status name to search for
     * @return an {@link Optional} containing the found booking status or an empty {@link Optional}
     *         if no booking status exists with the specified name
     * @throws DaoException if a data access error occurs
     */
    Optional<BookingStatus> findByName(BookingStatusName name);
}
