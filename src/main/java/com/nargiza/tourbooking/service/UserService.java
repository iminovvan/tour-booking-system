package com.nargiza.tourbooking.service;

import com.nargiza.tourbooking.dto.PageResult;
import com.nargiza.tourbooking.model.User;

import java.util.List;
import java.util.Optional;

public interface UserService {
    List<User> findAll();

    PageResult<User> findPage(int page, int size);

    Optional<User> findById(Long id);

    Optional<User> findByEmail(String email);

    User update(User user);

    void block(Long id);

    void unblock(Long id);
}
