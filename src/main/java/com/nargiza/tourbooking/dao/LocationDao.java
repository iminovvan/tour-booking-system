package com.nargiza.tourbooking.dao;

import com.nargiza.tourbooking.exception.DaoException;
import com.nargiza.tourbooking.model.Location;

import java.util.Optional;

public interface LocationDao extends CrudDao<Location, Long> {
    /**
     * Finds a location by country and city.
     *
     * @param country country of the location to find
     * @param city city of the location to find
     * @return an {@link Optional} containing the found location or an empty {@link Optional} if no location exists
     *         with the specified country and city
     * @throws DaoException if a data access error occurs
     */
    Optional<Location> findByCountryAndCity(String country, String city);
}
