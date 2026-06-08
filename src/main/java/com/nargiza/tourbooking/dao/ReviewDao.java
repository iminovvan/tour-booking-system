package com.nargiza.tourbooking.dao;

import com.nargiza.tourbooking.model.Review;

import java.util.List;
import java.util.Optional;

public interface ReviewDao extends CrudDao<Review, Long> {
    Optional<Review> findByUserIdAndTourId(Long userId, Long tourId);
    List<Review> findByUserId(Long userId);
    List<Review> findByTourId(Long tourId);
}
