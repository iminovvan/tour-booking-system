package com.nargiza.tourbooking.dao;

import com.nargiza.tourbooking.model.Favorite;
import com.nargiza.tourbooking.model.Tour;
import com.nargiza.tourbooking.model.User;

import java.util.List;
import java.util.Optional;

public interface FavoriteDao extends CrudDao<Favorite, Long> {
    Optional<Favorite> findByUserIdAndTourId(Long userId, Long tourId);
    List<Favorite> findByUserId(Long userId);
    void deleteByUserIdAndTourId(Long userId, Long tourId);
}
