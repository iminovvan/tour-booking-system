package com.nargiza.tourbooking.dao;

import com.nargiza.tourbooking.exception.DaoException;
import com.nargiza.tourbooking.model.TourStatus;
import com.nargiza.tourbooking.model.enums.TourStatusName;

import java.util.Optional;

public interface TourStatusDao extends CrudDao<TourStatus, Long> {
    /**
     * Finds a tour status by name.
     *
     * @param name tour status name to search for
     * @return an {@link Optional} containing the found tour status or an empty {@link Optional}
     *         if no tour status exists with the specified name
     * @throws DaoException if a data access error occurs
     */
    Optional<TourStatus> findByName(TourStatusName name);
}
