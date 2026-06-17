package com.nargiza.tourbooking.service;

import com.nargiza.tourbooking.model.Favorite;

import java.util.List;

public interface FavoriteService {
    List<Favorite> findByUserId(Long userId);

    Favorite add(Long userId, Long tourId);

    void remove(Long userId, Long tourId);

    boolean exists(Long userId, Long tourId);
}
