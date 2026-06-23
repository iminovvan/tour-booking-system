package com.nargiza.tourbooking.dao;

import com.nargiza.tourbooking.dto.PageResult;
import com.nargiza.tourbooking.exception.DaoException;
import com.nargiza.tourbooking.model.Booking;
import com.nargiza.tourbooking.model.enums.BookingStatusName;

import java.util.List;

public interface BookingDao extends CrudDao<Booking, Long> {
    /**
     * Finds all bookings made by a user.
     *
     * @param userId identifier of the user whose bookings should be found
     * @return a list of bookings made by the specified user
     * @throws DaoException if a data access error occurs
     */
    List<Booking> findByUserId(Long userId);

    /**
     * Finds all bookings made for a tour.
     *
     * @param tourId identifier of the tour whose bookings should be found
     * @return a list of bookings made for the specified tour
     * @throws DaoException if a data access error occurs
     */
    List<Booking> findByTourId(Long tourId);

    /**
     * Finds all bookings for tours assigned to a manager.
     *
     * @param managerId identifier of the manager whose bookings should be found
     * @return a list of bookings for tours assigned to the specified manager
     * @throws DaoException if a data access error occurs
     */
    List<Booking> findByManagerId(Long managerId);

    /**
     * Retrieves a page of bookings for tours assigned to a manager.
     *
     * @param managerId identifier of the manager whose bookings should be found
     * @param page zero-based page index
     * @param size number of bookings per page
     * @return a page containing bookings and pagination information
     * @throws DaoException if a data access error occurs
     */
    PageResult<Booking> findPageByManagerId(Long managerId, int page, int size);

    /**
     * Retrieves a page of bookings made by a user.
     *
     * @param userId identifier of the user whose bookings should be found
     * @param page zero-based page index
     * @param size number of bookings per page
     * @return a page containing bookings and pagination information
     * @throws DaoException if a data access error occurs
     */
    PageResult<Booking> findPageByUserId(Long userId, int page, int size);

    /**
     * Confirms a pending booking and reserves its seats in one database operation.
     *
     * @param bookingId identifier of the booking to confirm
     * @param pendingStatusId identifier of the expected pending booking status
     * @param confirmedStatusId identifier of the status to assign after confirmation
     * @return {@code true} if the booking was confirmed and seats were reserved, or {@code false} otherwise
     * @throws DaoException if a data access error occurs
     */
    boolean confirmWithSeatReservation(Long bookingId, Long pendingStatusId, Long confirmedStatusId);

    /**
     * Updates the status of a booking.
     *
     * @param bookingId identifier of the booking to update
     * @param statusId identifier of the new booking status
     * @throws DaoException if the booking status cannot be updated
     */
    void updateStatus(Long bookingId, Long statusId);
}
