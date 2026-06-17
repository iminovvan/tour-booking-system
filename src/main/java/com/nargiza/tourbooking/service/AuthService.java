package com.nargiza.tourbooking.service;

import com.nargiza.tourbooking.model.User;

public interface AuthService {
    User register(User user);
    User login(String email, String password);
}
