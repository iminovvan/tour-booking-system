package com.nargiza.tourbooking.security;

public interface PasswordEncoder {
    String encode(String rawPassword);

    boolean matches(String rawPassword, String passwordHash);
}
