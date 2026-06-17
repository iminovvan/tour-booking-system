package com.nargiza.tourbooking.service;

import com.nargiza.tourbooking.model.Review;

import java.util.List;
import java.util.Optional;

public interface ReviewService {
    Optional<Review> findById(Long id);

    List<Review> findByTourId(Long tourId);

    List<Review> findByUserId(Long userId);

    Review create(Review review);

    Review update(Review review);

    void delete(Long id);
}
