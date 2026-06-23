package com.nargiza.tourbooking.service;

import com.nargiza.tourbooking.dto.PageResult;
import com.nargiza.tourbooking.exception.NotFoundException;
import com.nargiza.tourbooking.exception.ValidationException;
import com.nargiza.tourbooking.model.Tour;
import com.nargiza.tourbooking.model.enums.TourStatusName;

import java.util.List;
import java.util.Optional;

public interface TourService {
    /**
     * Finds a tour by its ID.
     *
     * @param id ID of the tour to find
     * @return an {@link Optional} containing the tour if it exists,
     *         or an empty {@link Optional} if no tour is found
     */
    Optional<Tour> findById(Long id);

    /**
     * Retrieves all tours.
     *
     * @return a list of all saved tours
     */
    List<Tour> findAll();

    /**
     * Finds all tours for a specific location.
     *
     * @param locationId ID of the location whose tours should be found
     * @return a list of tours for the specified location
     */
    List<Tour> findByLocation(Long locationId);

    /**
     * Finds all tours created by a specific manager.
     *
     * @param managerId ID of the manager whose tours should be found
     * @return a list of tours created by the specified manager
     */
    List<Tour> findByManager(Long managerId);

    /**
     * Finds all tours with a specific status.
     *
     * @param status status of the tours to find
     * @return a list of tours with the specified status
     */
    List<Tour> findByStatus(TourStatusName status);

    /**
     * Retrieves one page of tours with a specific status.
     *
     * @param status status of the tours to find
     * @param page page number to retrieve
     * @param size number of tours to include on one page
     * @return a page containing tours with the specified status
     */
    PageResult<Tour> findPageByStatus(TourStatusName status, int page, int size);

    /**
     * Retrieves one page of tours created by a specific manager.
     *
     * @param managerId ID of the manager whose tours should be found
     * @param page page number to retrieve
     * @param size number of tours to include on one page
     * @return a page containing tours created by the specified manager
     */
    PageResult<Tour> findPageByManager(Long managerId, int page, int size);

    /**
     * Retrieves one page of all tours.
     *
     * @param page page number to retrieve
     * @param size number of tours to include on one page
     * @return a page containing tours
     */
    PageResult<Tour> findPage(int page, int size);

    /**
     * Creates a new tour with the {@code PENDING} status from the provided tour data.
     *
     * @param tour tour data including its title, description, price, dates,
     *             available seats, location, and manager
     * @return the saved tour
     * @throws ValidationException if the tour data is invalid
     * @throws NotFoundException if the {@code PENDING} tour status cannot be found
     */
    Tour create(Tour tour);

    /**
     * Updates an existing tour using the provided tour data.
     *
     * @param tour tour data to update
     * @return the updated tour
     */
    Tour update(Tour tour);

    /**
     * Approves a pending tour so that users can book it.
     *
     * @param id ID of the tour to approve
     * @throws NotFoundException if no tour with the given ID exists or the {@code APPROVED} status cannot be found
     * @throws ValidationException if the tour is not in the {@code PENDING} status
     */
    void approve(Long id);

    /**
     * Rejects a pending tour.
     *
     * @param id ID of the tour to reject
     * @throws NotFoundException if no tour with the given ID exists or the {@code REJECTED} status cannot be found
     * @throws ValidationException if the tour is not in the {@code PENDING} status
     */
    void reject(Long id);
}
