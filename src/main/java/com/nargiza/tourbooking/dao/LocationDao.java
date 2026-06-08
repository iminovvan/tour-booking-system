package com.nargiza.tourbooking.dao;

import com.nargiza.tourbooking.model.Location;

import java.util.Optional;

public interface LocationDao extends CrudDao<Location, Long> {
    Optional<Location> findByCountryAndCity(String country, String city);
}
