package com.nargiza.tourbooking.service;

import com.nargiza.tourbooking.dto.PageResult;
import com.nargiza.tourbooking.exception.NotFoundException;
import com.nargiza.tourbooking.exception.ValidationException;
import com.nargiza.tourbooking.model.Booking;

import java.util.List;
import java.util.Optional;

public interface BookingService {
    /**
     * Finds a booking by its ID.
     *
     * @param id ID of the booking to find
     * @return an {@link Optional} containing the booking if it exists,
     *         or an empty {@link Optional} if no booking is found
     */
    Optional<Booking> findById(Long id);

    /**
     * Retrieves all bookings.
     *
     * @return a list of all saved bookings
     */
    List<Booking> findAll();

    /**
     * Finds all bookings made by a specific user.
     *
     * @param userId ID of the user whose bookings should be found
     * @return a list of bookings made by the specified user
     */
    List<Booking> findByUserId(Long userId);

    /**
     * Finds all bookings made for a specific tour.
     *
     * @param tourId ID of the tour whose bookings should be found
     * @return a list of bookings for the specified tour
     */
    List<Booking> findByTourId(Long tourId);

    /**
     * Finds all bookings for tours managed by a specific manager.
     *
     * @param managerId ID of the manager whose tour bookings should be found
     * @return a list of bookings for the manager's tours
     */
    List<Booking> findByManagerId(Long managerId);

    /**
     * Retrieves one page of bookings for tours managed by a specific manager.
     *
     * @param managerId ID of the manager whose tour bookings should be found
     * @param page page number to retrieve
     * @param size number of bookings to include on one page
     * @return a page containing bookings for the manager's tours
     */
    PageResult<Booking> findPageByManagerId(Long managerId, int page, int size);

    /**
     * Retrieves one page of bookings made by a specific user.
     *
     * @param userId ID of the user whose bookings should be found
     * @param page page number to retrieve
     * @param size number of bookings to include on one page
     * @return a page containing bookings made by the specified user
     */
    PageResult<Booking> findPageByUserId(Long userId, int page, int size);

    /**
     * Creates a new pending booking for a user and a tour, and calculates its total price.
     *
     * @param booking booking data containing the selected tour, user, and number of seats
     * @return the saved booking
     * @throws ValidationException if the booking data is invalid, the tour is not approved,
     *         the tour has already started, or there are not enough available seats
     * @throws NotFoundException if the selected tour or the {@code PENDING} booking status cannot be found
     */
    Booking create(Booking booking);

    /**
     * Cancels a pending booking.
     *
     * @param id ID of the booking to cancel
     * @throws NotFoundException if no booking with the given ID exists or the {@code CANCELLED} status cannot be found
     * @throws ValidationException if the booking is not in the {@code PENDING} status
     */
    void cancel(Long id);

    /**
     * Confirms a pending booking and reserves its seats on the tour.
     *
     * @param id ID of the booking to confirm
     * @throws NotFoundException if no booking with the given ID exists or the {@code CONFIRMED} status cannot be found
     * @throws ValidationException if the booking is not in the {@code PENDING} status
     *         or there are no longer enough available seats
     */
    void confirm(Long id);
}
