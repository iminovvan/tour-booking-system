package com.nargiza.tourbooking.service;

import com.nargiza.tourbooking.dto.LoginRequest;
import com.nargiza.tourbooking.dto.RegisterRequest;
import com.nargiza.tourbooking.exception.NotFoundException;
import com.nargiza.tourbooking.exception.ValidationException;
import com.nargiza.tourbooking.model.User;

public interface AuthService {

    /**
     * Registers a new user account from the provided registration data.
     *
     * @param request registration data submitted by the user
     * @return the saved user
     * @throws ValidationException if the registration data is invalid or
     *         a user with the same email or phone number already exists
     * @throws NotFoundException if the default user role cannot be found
     */
    User register(RegisterRequest request);

    /**
     * Authenticates a user using the provided login credentials.
     *
     * @param request login data submitted by the user
     * @return the authenticated user
     * @throws ValidationException if the credentials are invalid
     */
    User login(LoginRequest request);
}
