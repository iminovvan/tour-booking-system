package com.nargiza.tourbooking.service.impl;

import com.nargiza.tourbooking.dao.UserDao;
import com.nargiza.tourbooking.dto.PageResult;
import com.nargiza.tourbooking.exception.NotFoundException;
import com.nargiza.tourbooking.model.User;
import com.nargiza.tourbooking.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Optional;

public class UserServiceImpl implements UserService {
    private static final Logger logger = LoggerFactory.getLogger(UserServiceImpl.class);

    private final UserDao userDao;

    public UserServiceImpl(UserDao userDao) {
        this.userDao = userDao;
    }

    @Override
    public List<User> findAll() {
        return userDao.findAll();
    }

    @Override
    public PageResult<User> findPage(int page, int size) {
        return userDao.findPage(page, size);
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
        logger.info("User blocked: userId={}", id);
    }

    @Override
    public void unblock(Long id) {
        User user = findById(id)
                .orElseThrow(() -> new NotFoundException("User with id: " + id + " not found."));

        user.setBlocked(false);
        userDao.update(user);
        logger.info("User unblocked: userId={}", id);
    }
}
