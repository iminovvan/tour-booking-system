package com.nargiza.tourbooking.service;

import com.nargiza.tourbooking.model.Tour;
import com.nargiza.tourbooking.model.enums.TourStatusName;

import java.util.List;
import java.util.Optional;

public interface TourService {
    Optional<Tour> findById(Long id);

    List<Tour> findAll();

    List<Tour> findByLocation(Long locationId);

    List<Tour> findByManager(Long managerId);

    List<Tour> findByStatus(TourStatusName status);

    Tour create(Tour tour);

    Tour update(Tour tour);

    void approve(Long id);

    void reject(Long id);
}
