package com.nargiza.tourbooking.service;

import com.nargiza.tourbooking.dto.LoginRequest;
import com.nargiza.tourbooking.dto.RegisterRequest;
import com.nargiza.tourbooking.model.User;

public interface AuthService {
    User register(RegisterRequest request);

    User login(LoginRequest request);
}
