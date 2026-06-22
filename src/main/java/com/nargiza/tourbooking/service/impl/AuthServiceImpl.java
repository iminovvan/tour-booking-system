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

public class AuthServiceImpl implements AuthService {
    private static final Logger logger = LoggerFactory.getLogger(AuthServiceImpl.class);


    private final UserDao userDao;
    private final RoleDao roleDao;
    private final PasswordEncoder passwordEncoder;

    public AuthServiceImpl(UserDao userDao, RoleDao roleDao, PasswordEncoder passwordEncoder) {
        this.userDao = userDao;
        this.roleDao = roleDao;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public User register(RegisterRequest request) {
        if (userDao.findByEmail(request.getEmail()).isPresent()) {
            throw new ValidationException("User with such email already exists");
        }

        if (userDao.findByPhoneNumber(request.getPhoneNumber()).isPresent()) {
            throw new ValidationException("User with such phone number already exists");
        }

        RoleName roleName = request.getRoleName() == null ? RoleName.USER : request.getRoleName();

        if (roleName == RoleName.ADMIN) {
            throw new ValidationException("User must not have ADMIN role");
        }

        Role role = roleDao.findByName(roleName)
                .orElseThrow(() -> new NotFoundException("Role not found"));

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
}
