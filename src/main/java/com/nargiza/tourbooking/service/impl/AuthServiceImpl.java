package com.nargiza.tourbooking.service.impl;

import com.nargiza.tourbooking.dao.RoleDao;
import com.nargiza.tourbooking.dao.UserDao;
import com.nargiza.tourbooking.dto.LoginRequest;
import com.nargiza.tourbooking.dto.RegisterRequest;
import com.nargiza.tourbooking.exception.NotFoundException;
import com.nargiza.tourbooking.exception.ValidationException;
import com.nargiza.tourbooking.model.Role;
import com.nargiza.tourbooking.model.User;
import com.nargiza.tourbooking.model.enums.RoleName;
import com.nargiza.tourbooking.security.PasswordEncoder;
import com.nargiza.tourbooking.service.AuthService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Optional;
import java.util.regex.Pattern;

public class AuthServiceImpl implements AuthService {
    private static final Logger logger = LoggerFactory.getLogger(AuthServiceImpl.class);
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");
    private static final Pattern PHONE_PATTERN = Pattern.compile("^\\+?[0-9]{10,15}$");

    private final UserDao userDao;
    private final RoleDao roleDao;
    private final PasswordEncoder passwordEncoder;

    public AuthServiceImpl(UserDao userDao, RoleDao roleDao, PasswordEncoder passwordEncoder) {
        this.userDao = userDao;
        this.roleDao = roleDao;
        this.passwordEncoder = passwordEncoder;
    }

    /**
     * Registers a new user account from the data received in the registration request.
     * <p>
     * The method receives form data as a {@link RegisterRequest}, validates it,
     * checks that email and phone number are not already used, assigns the default
     * {@code USER} role, encodes the password, maps the request data into a
     * {@link User} entity, saves it through the DAO layer, and returns the saved user.
     * </p>
     *
     * @param request the registration data submitted by the user
     * @return the saved user with generated database data, such as id
     * @throws ValidationException if the request is invalid, or if email or phone number
     *         is already registered
     * @throws NotFoundException if the default user role cannot be found
     */
    @Override
    public User register(RegisterRequest request) {
        validateRegistration(request);

        if (userDao.findByEmail(request.getEmail()).isPresent()) {
            logger.warn("Registration rejected: email is already registered");
            throw new ValidationException("User with such email already exists");
        }

        if (userDao.findByPhoneNumber(request.getPhoneNumber()).isPresent()) {
            logger.warn("Registration rejected: phone number is already registered");
            throw new ValidationException("User with such phone number already exists");
        }

        RoleName roleName = RoleName.USER;

        Role role = roleDao.findByName(roleName).orElseThrow(() -> new NotFoundException("Role not found"));

        String hashedPassword = passwordEncoder.encode(request.getPassword());

        User user = new User();
        user.setFirstName(request.getFirstName());
        user.setLastName(request.getLastName());
        user.setEmail(request.getEmail());
        user.setPhoneNumber(request.getPhoneNumber());
        user.setBlocked(false);
        user.setRole(role);
        user.setPasswordHash(hashedPassword);

        User savedUser = userDao.save(user);
        logger.info("User registered: userId={}, role={}", savedUser.getId(), roleName);
        return savedUser;
    }

    /**
     * Verifies user login credentials.
     * <p>
     * The method receives login data as a {@link LoginRequest}, finds the user
     * by email, checks that the user is not blocked, compares the submitted password
     * with the stored password hash, and returns the authenticated user.
     * </p>
     *
     * @param request the login data submitted by the user
     * @return the authenticated user
     * @throws ValidationException if the user does not exist, is blocked, or the password
     *         is incorrect
     */
    @Override
    public User login(LoginRequest request) {
        User user = userDao.findByEmail(request.getEmail())
                .orElseThrow(() -> new ValidationException("User does not exist"));

        if (user.isBlocked()) {
            throw new ValidationException("User is blocked");
        }

        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            throw new ValidationException("Incorrect password");
        }

        logger.info("User credentials verified: userId={}", user.getId());
        return user;
    }

    private void validateRegistration(RegisterRequest request) {
        if (request == null) {
            throw new ValidationException("Registration data is required.");
        }
        if (!hasLength(request.getFirstName(), 2, 50)) {
            throw new ValidationException("First name must contain from 2 to 50 characters.");
        }
        if (!hasLength(request.getLastName(), 2, 50)) {
            throw new ValidationException("Last name must contain from 2 to 50 characters.");
        }
        if (request.getEmail() == null || request.getEmail().length() > 100
                || !EMAIL_PATTERN.matcher(request.getEmail()).matches()) {
            throw new ValidationException("Enter a valid email address.");
        }
        if (request.getPassword() == null || request.getPassword().length() < 8 || request.getPassword().length() > 72
                || !request.getPassword().matches(".*[A-Za-z].*") || !request.getPassword().matches(".*\\d.*")) {
            throw new ValidationException("Password must contain 8 to 72 characters, including a letter and a number.");
        }
        if (request.getPhoneNumber() == null || !PHONE_PATTERN.matcher(request.getPhoneNumber()).matches()) {
            throw new ValidationException("Enter a valid phone number with 10 to 15 digits.");
        }
    }

    private boolean hasLength(String value, int min, int max) {
        return value != null && !value.isBlank() && value.trim().length() >= min && value.trim().length() <= max;
    }
}
