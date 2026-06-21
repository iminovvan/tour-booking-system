package com.nargiza.tourbooking.service.impl;

import com.nargiza.tourbooking.dao.UserDao;
import com.nargiza.tourbooking.exception.NotFoundException;
import com.nargiza.tourbooking.model.User;
import com.nargiza.tourbooking.service.UserService;

import java.util.List;
import java.util.Optional;

public class UserServiceImpl implements UserService {
    private final UserDao userDao;

    public UserServiceImpl(UserDao userDao) {
        this.userDao = userDao;
    }

    @Override
    public List<User> findAll() {
        return userDao.findAll();
    }

    @Override
    public Optional<User> findById(Long id) {
        return userDao.findById(id);
    }

    @Override
    public Optional<User> findByEmail(String email) {
        return userDao.findByEmail(email);
    }

    @Override
    public User update(User user) {
        return userDao.update(user);
    }

    @Override
    public void block(Long id) {
        User user = findById(id)
                .orElseThrow(() -> new NotFoundException("User with id: " + id + " not found."));

        user.setBlocked(true);
        userDao.update(user);
    }

    @Override
    public void unblock(Long id) {
        User user = findById(id)
                .orElseThrow(() -> new NotFoundException("User with id: " + id + " not found."));

        user.setBlocked(false);
        userDao.update(user);
    }
}
