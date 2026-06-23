package com.nargiza.tourbooking.dao;

import com.nargiza.tourbooking.dto.PageResult;
import com.nargiza.tourbooking.exception.DaoException;
import com.nargiza.tourbooking.model.Tour;
import com.nargiza.tourbooking.model.enums.TourStatusName;

import java.util.List;

public interface TourDao extends CrudDao<Tour, Long> {
    /**
     * Finds all tours for a location.
     *
     * @param locationId identifier of the location whose tours should be found
     * @return a list of tours for the specified location
     * @throws DaoException if a data access error occurs
     */
    List<Tour> findByLocationId(Long locationId);

    /**
     * Finds all tours created by a manager.
     *
     * @param managerId identifier of the manager whose tours should be found
     * @return a list of tours created by the specified manager
     * @throws DaoException if a data access error occurs
     */
    List<Tour> findByManagerId(Long managerId);

    /**
     * Finds all tours with a status.
     *
     * @param statusName tour status to search for
     * @return a list of tours with the specified status
     * @throws DaoException if a data access error occurs
     */
    List<Tour> findByStatusName(TourStatusName statusName);

    /**
     * Retrieves a page of tours with a status.
     *
     * @param statusName tour status to search for
     * @param page zero-based page index
     * @param size number of tours per page
     * @return a page containing tours and pagination information
     * @throws DaoException if a data access error occurs
     */
    PageResult<Tour> findPageByStatusName(TourStatusName statusName, int page, int size);

    /**
     * Retrieves a page of tours created by a manager.
     *
     * @param managerId identifier of the manager whose tours should be found
     * @param page zero-based page index
     * @param size number of tours per page
     * @return a page containing tours and pagination information
     * @throws DaoException if a data access error occurs
     */
    PageResult<Tour> findPageByManagerId(Long managerId, int page, int size);

    /**
     * Retrieves a page of all tours.
     *
     * @param page zero-based page index
     * @param size number of tours per page
     * @return a page containing tours and pagination information
     * @throws DaoException if a data access error occurs
     */
    PageResult<Tour> findPage(int page, int size);

    /**
     * Updates the status of a tour.
     *
     * @param tourId identifier of the tour to update
     * @param statusId identifier of the new tour status
     * @throws DaoException if the tour status cannot be updated
     */
    void updateStatus(Long tourId, Long statusId);
}
