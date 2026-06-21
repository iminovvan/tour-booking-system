package com.nargiza.tourbooking.service.impl;

import com.nargiza.tourbooking.dao.TourDao;
import com.nargiza.tourbooking.dao.TourStatusDao;
import com.nargiza.tourbooking.exception.NotFoundException;
import com.nargiza.tourbooking.exception.ValidationException;
import com.nargiza.tourbooking.model.Tour;
import com.nargiza.tourbooking.model.TourStatus;
import com.nargiza.tourbooking.model.enums.TourStatusName;
import com.nargiza.tourbooking.service.TourService;

import java.util.List;
import java.util.Optional;

public class TourServiceImpl implements TourService {
    private final TourDao tourDao;
    private final TourStatusDao tourStatusDao;

    public TourServiceImpl(TourDao tourDao, TourStatusDao tourStatusDao) {
        this.tourDao = tourDao;
        this.tourStatusDao = tourStatusDao;
    }

    @Override
    public Optional<Tour> findById(Long id) {
        return tourDao.findById(id);
    }

    @Override
    public List<Tour> findAll() {
        return tourDao.findAll();
    }

    @Override
    public List<Tour> findByLocation(Long locationId) {
        return tourDao.findByLocationId(locationId);
    }

    @Override
    public List<Tour> findByManager(Long managerId) {
        return tourDao.findByManagerId(managerId);
    }

    @Override
    public List<Tour> findByStatus(TourStatusName status) {
        return tourDao.findByStatusName(status);
    }

    @Override
    public Tour create(Tour tour) {
        TourStatus pendingStatus = tourStatusDao.findByName(TourStatusName.PENDING)
                .orElseThrow(() -> new NotFoundException("Pending tour status not found."));

        tour.setStatus(pendingStatus);

        return tourDao.save(tour);
    }

    @Override
    public Tour update(Tour tour) {
        return tourDao.update(tour);
    }

    @Override
    public void approve(Long id) {
        updateStatus(id, TourStatusName.APPROVED);
    }

    @Override
    public void reject(Long id) {
        updateStatus(id, TourStatusName.REJECTED);
    }

    private void updateStatus(Long id, TourStatusName statusName) {
        Tour tour = tourDao.findById(id)
                .orElseThrow(() -> new NotFoundException("Tour with id: " + id + " not found."));

        if (tour.getStatus().getName() != TourStatusName.PENDING) {
            throw new ValidationException("Only pending tours can be approved or rejected.");
        }

        TourStatus tourStatus = tourStatusDao.findByName(statusName)
                .orElseThrow(() -> new NotFoundException("Tour status not found: " + statusName));

        tourDao.updateStatus(tour.getId(), tourStatus.getId());
    }
}
