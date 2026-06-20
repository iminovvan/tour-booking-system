package com.nargiza.tourbooking.service.impl;

import com.nargiza.tourbooking.dao.LocationDao;
import com.nargiza.tourbooking.model.Location;
import com.nargiza.tourbooking.service.LocationService;

import java.util.List;

public class LocationServiceImpl implements LocationService {
    private final LocationDao locationDao;

    public LocationServiceImpl(LocationDao locationDao) {
        this.locationDao = locationDao;
    }

    @Override
    public List<Location> findAll() {
        return locationDao.findAll();
    }
}
