package com.nargiza.tourbooking.service.impl;

import com.nargiza.tourbooking.dao.FavoriteDao;
import com.nargiza.tourbooking.dao.TourDao;
import com.nargiza.tourbooking.dao.UserDao;
import com.nargiza.tourbooking.exception.NotFoundException;
import com.nargiza.tourbooking.exception.ValidationException;
import com.nargiza.tourbooking.model.Favorite;
import com.nargiza.tourbooking.model.Tour;
import com.nargiza.tourbooking.model.User;
import com.nargiza.tourbooking.service.FavoriteService;

import java.util.List;

public class FavoriteServiceImpl implements FavoriteService {
    private final FavoriteDao favoriteDao;
    private final UserDao userDao;
    private final TourDao tourDao;

    public FavoriteServiceImpl(FavoriteDao favoriteDao, UserDao userDao, TourDao tourDao) {
        this.favoriteDao = favoriteDao;
        this.userDao = userDao;
        this.tourDao = tourDao;
    }

    @Override
    public List<Favorite> findByUserId(Long userId) {
        return favoriteDao.findByUserId(userId);
    }

    @Override
    public Favorite add(Long userId, Long tourId) {
        if (exists(userId, tourId)) {
            throw new ValidationException("Tour with id: " + tourId + " already added to the favorite list");
        }

        Favorite favorite = new Favorite();
        User user = userDao.findById(userId)
                .orElseThrow(() -> new NotFoundException("User with id: " + userId + " not found."));
        Tour tour = tourDao.findById(tourId)
                .orElseThrow(() -> new NotFoundException("Tour with id: " + tourId + " not found."));

        favorite.setUser(user);
        favorite.setTour(tour);

        return favoriteDao.save(favorite);
    }

    @Override
    public void remove(Long userId, Long tourId) {
        favoriteDao.deleteByUserIdAndTourId(userId, tourId);
    }

    @Override
    public boolean exists(Long userId, Long tourId) {
        return favoriteDao.findByUserIdAndTourId(userId, tourId).isPresent();
    }
}
