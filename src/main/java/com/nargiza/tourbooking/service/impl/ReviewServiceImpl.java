package com.nargiza.tourbooking.service.impl;

import com.nargiza.tourbooking.dao.ReviewDao;
import com.nargiza.tourbooking.model.Review;
import com.nargiza.tourbooking.service.ReviewService;

import java.util.List;
import java.util.Optional;

public class ReviewServiceImpl implements ReviewService {
    private final ReviewDao reviewDao;

    public ReviewServiceImpl(ReviewDao reviewDao) {
        this.reviewDao = reviewDao;
    }

    @Override
    public Optional<Review> findById(Long id) {
        return reviewDao.findById(id);
    }

    @Override
    public List<Review> findByTourId(Long tourId) {
        return reviewDao.findByTourId(tourId);
    }

    @Override
    public List<Review> findByUserId(Long userId) {
        return reviewDao.findByUserId(userId);
    }

    @Override
    public Review create(Review review) {
        return reviewDao.save(review);
    }

    @Override
    public Review update(Review review) {
        return reviewDao.update(review);
    }

    @Override
    public void delete(Long id) {
        reviewDao.deleteById(id);
    }
}
