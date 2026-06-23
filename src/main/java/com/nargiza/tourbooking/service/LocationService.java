package com.nargiza.tourbooking.service;

import com.nargiza.tourbooking.model.Location;

import java.util.List;

public interface LocationService {
    /**
     * Retrieves all available tour locations.
     *
     * @return a list of all saved locations
     */
    List<Location> findAll();
}
