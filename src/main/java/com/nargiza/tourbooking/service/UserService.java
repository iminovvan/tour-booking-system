package com.nargiza.tourbooking.service;

import com.nargiza.tourbooking.dto.PageResult;
import com.nargiza.tourbooking.exception.NotFoundException;
import com.nargiza.tourbooking.model.User;

import java.util.List;
import java.util.Optional;

public interface UserService {
    /**
     * Retrieves all users.
     *
     * @return a list of all saved users
     */
    List<User> findAll();

    /**
     * Retrieves one page of users.
     *
     * @param page page number to retrieve
     * @param size number of users to include on one page
     * @return a page containing users
     */
    PageResult<User> findPage(int page, int size);

    /**
     * Finds a user by their ID.
     *
     * @param id ID of the user to find
     * @return an {@link Optional} containing the user if it exists,
     *         or an empty {@link Optional} if no user is found
     */
    Optional<User> findById(Long id);

    /**
     * Finds a user by their email address.
     *
     * @param email email address of the user to find
     * @return an {@link Optional} containing the user if it exists,
     *         or an empty {@link Optional} if no user is found
     */
    Optional<User> findByEmail(String email);

    /**
     * Updates an existing user using the provided user data.
     *
     * @param user user data to update
     * @return the updated user
     */
    User update(User user);

    /**
     * Blocks a user account so that the user cannot log in.
     *
     * @param id ID of the user to block
     * @throws NotFoundException if no user with the given ID exists
     */
    void block(Long id);

    /**
     * Unblocks a user account so that the user can log in again.
     *
     * @param id ID of the user to unblock
     * @throws NotFoundException if no user with the given ID exists
     */
    void unblock(Long id);
}
