package com.nargiza.tourbooking.dao;

import com.nargiza.tourbooking.dto.PageResult;
import com.nargiza.tourbooking.exception.DaoException;
import com.nargiza.tourbooking.model.User;
import com.nargiza.tourbooking.model.enums.RoleName;

import java.util.List;
import java.util.Optional;

public interface UserDao extends CrudDao<User, Long> {
    /**
     * Finds a user by email address.
     *
     * @param email email address to search for
     * @return an {@link Optional} containing the found user or an empty {@link Optional} if no user exists
     * with the specified email
     * @throws DaoException if a data access error occurs
     */
    Optional<User> findByEmail(String email);

    /**
     * Finds a user by phone number.
     *
     * @param phoneNumber phone number to search for
     * @return an {@link Optional} containing the found user or an empty {@link Optional} if no user exists
     * with the specified phone number
     * @throws DaoException if a data access error occurs
     */
    Optional<User> findByPhoneNumber(String phoneNumber);

    /**
     * Finds all users assigned to the specified role.
     *
     * @param roleName role to search by
     * @return a list of users assigned to the specified role
     * @throws DaoException if a data access error occurs
     */
    List<User> findByRoleName(RoleName roleName);

    /**
     * Retrieves a page of users.
     *
     * @param page zero-based page index
     * @param size number of users per page
     * @return a page containing users and pagination information
     * @throws DaoException if a data access error occurs
     */
    PageResult<User> findPage(int page, int size);

    /**
     * Marks a user account as blocked.
     *
     * @param id identifier of the user to block
     * @throws DaoException if the user cannot be blocked
     */
    void blockById(Long id);

    /**
     * Removes the blocked status from a user account.
     *
     * @param id identifier of the user to unblock
     * @throws DaoException if the user cannot be unblocked
     */
    void unblockById(Long id);
}
