package com.nargiza.tourbooking.security;

import com.nargiza.tourbooking.dao.UserDao;
import com.nargiza.tourbooking.model.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

// Load application users from the database for Spring Security authentication.
public class DatabaseUserDetailsService implements UserDetailsService {
    private final UserDao userDao;

    public DatabaseUserDetailsService(UserDao userDao) {
        this.userDao = userDao;
    }

    @Override
    public UserDetails loadUserByUsername(String email) {
        User user = userDao.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));

        return org.springframework.security.core.userdetails.User
                .withUsername(user.getEmail())
                .password(user.getPasswordHash())
                .authorities("ROLE_" + user.getRole().getName().name())
                .disabled(user.isBlocked())
                .build();
    }
}
