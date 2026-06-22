package com.nargiza.tourbooking.service.impl;

import com.nargiza.tourbooking.dao.TourDao;
import com.nargiza.tourbooking.dao.TourStatusDao;
import com.nargiza.tourbooking.dto.PageResult;
import com.nargiza.tourbooking.exception.NotFoundException;
import com.nargiza.tourbooking.exception.ValidationException;
import com.nargiza.tourbooking.model.Tour;
import com.nargiza.tourbooking.model.TourStatus;
import com.nargiza.tourbooking.model.enums.TourStatusName;
import com.nargiza.tourbooking.service.TourService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Optional;
import java.time.LocalDate;

public class TourServiceImpl implements TourService {
    private static final Logger logger = LoggerFactory.getLogger(TourServiceImpl.class);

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
    public PageResult<Tour> findPageByStatus(TourStatusName status, int page, int size) {
        return tourDao.findPageByStatusName(status, page, size);
    }

    @Override
    public PageResult<Tour> findPageByManager(Long managerId, int page, int size) {
        return tourDao.findPageByManagerId(managerId, page, size);
    }

    @Override
    public PageResult<Tour> findPage(int page, int size) {
        return tourDao.findPage(page, size);
    }

    @Override
    public Tour create(Tour tour) {
        validateForCreation(tour);

        TourStatus pendingStatus = tourStatusDao.findByName(TourStatusName.PENDING)
                .orElseThrow(() -> new NotFoundException("Pending tour status not found."));

        tour.setStatus(pendingStatus);

        Tour savedTour = tourDao.save(tour);
        logger.info("Tour created: tourId={}, managerId={}", savedTour.getId(),
                savedTour.getManager() == null ? null : savedTour.getManager().getId());
        return savedTour;
    }

    @Override
    public Tour update(Tour tour) {
        return tourDao.update(tour);
    }

    @Override
    public void approve(Long id) {
        updateStatus(id, TourStatusName.APPROVED);
        logger.info("Tour approved: tourId={}", id);
    }

    @Override
    public void reject(Long id) {
        updateStatus(id, TourStatusName.REJECTED);
        logger.info("Tour rejected: tourId={}", id);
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

    // This protects the business layer even when TourService is called without the web form.
    private void validateForCreation(Tour tour) {
        if (tour == null) {
            throw new ValidationException("Tour is required.");
        }
        if (tour.getTitle() == null || tour.getTitle().isBlank()
                || tour.getTitle().trim().length() < 3 || tour.getTitle().trim().length() > 100) {
            throw new ValidationException("Tour title must contain from 3 to 100 characters.");
        }
        if (tour.getDescription() == null || tour.getDescription().isBlank()
                || tour.getDescription().trim().length() < 10 || tour.getDescription().trim().length() > 2000) {
            throw new ValidationException("Tour description must contain from 10 to 2000 characters.");
        }
        if (tour.getPrice() == null || tour.getPrice().signum() <= 0) {
            throw new ValidationException("Tour price must be greater than zero.");
        }
        if (tour.getDurationDays() < 1) {
            throw new ValidationException("Tour duration must be at least one day.");
        }
        if (tour.getAvailableSeats() < 1) {
            throw new ValidationException("Available seats must be at least one.");
        }
        if (tour.getStartDate() == null || !tour.getStartDate().isAfter(LocalDate.now())) {
            throw new ValidationException("Tour start date must be tomorrow or later.");
        }
        if (tour.getLocation() == null || tour.getLocation().getId() == null) {
            throw new ValidationException("A location must be selected.");
        }
        if (tour.getManager() == null || tour.getManager().getId() == null) {
            throw new ValidationException("A manager must be assigned to the tour.");
        }
    }
}
