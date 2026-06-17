package com.nargiza.tourbooking.dao.impl;

import com.nargiza.tourbooking.exception.DaoException;
import com.nargiza.tourbooking.dao.ReviewDao;
import com.nargiza.tourbooking.db.ConnectionPool;
import com.nargiza.tourbooking.model.Review;
import com.nargiza.tourbooking.model.Tour;
import com.nargiza.tourbooking.model.User;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ReviewDaoJdbcImpl implements ReviewDao {
    private final ConnectionPool connectionPool;

    private static final String BASE_SELECT = "SELECT id, user_id, tour_id, rating, comment, created_at FROM reviews ";

    private static final String FIND_BY_ID_SQL = BASE_SELECT + "WHERE id = ?";

    private static final String FIND_ALL_SQL = BASE_SELECT;

    private static final String SAVE_SQL =
            "INSERT INTO reviews (user_id, tour_id, rating, comment) VALUES (?, ?, ?, ?) RETURNING id, created_at";

    private static final String UPDATE_SQL =
            "UPDATE reviews SET user_id = ?, tour_id = ?, rating = ?, comment = ? WHERE id = ? " +
                    "RETURNING id, user_id, tour_id, rating, comment, created_at";

    private static final String DELETE_BY_ID_SQL =
            "DELETE FROM reviews WHERE id = ?";

    private static final String FIND_BY_USER_ID_SQL = BASE_SELECT + "WHERE user_id = ?";

    private static final String FIND_BY_TOUR_ID_SQL = BASE_SELECT + "WHERE tour_id = ?";

    private static final String FIND_BY_USER_ID_AND_TOUR_ID_SQL = BASE_SELECT + "WHERE user_id = ? AND tour_id = ?";

    public ReviewDaoJdbcImpl(ConnectionPool connectionPool) {
        this.connectionPool = connectionPool;
    }

    private Review mapRow(ResultSet resultSet) throws SQLException {
        Long id = resultSet.getLong("id");
        Long userId = resultSet.getLong("user_id");
        Long tourId = resultSet.getLong("tour_id");
        int rating = resultSet.getInt("rating");
        String comment = resultSet.getString("comment");
        LocalDateTime createdAt = resultSet.getObject("created_at", LocalDateTime.class);

        return new Review(id, new User(userId), new Tour(tourId), rating, comment, createdAt);
    }

    @Override
    public Optional<Review> findByUserIdAndTourId(Long userId, Long tourId) {
        Connection connection = null;

        try {
            connection = connectionPool.getConnection();

            try (PreparedStatement ps = connection.prepareStatement(FIND_BY_USER_ID_AND_TOUR_ID_SQL)) {
                ps.setLong(1, userId);
                ps.setLong(2, tourId);

                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        return Optional.of(mapRow(rs));
                    }
                }

                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new DaoException("Failed to find review by user id: " + userId + " and tour id: " + tourId, e);
        } finally {
            if (connection != null) {
                connectionPool.releaseConnection(connection);
            }
        }
    }

    @Override
    public List<Review> findByUserId(Long userId) {
        Connection connection = null;

        try {
            connection = connectionPool.getConnection();

            try (PreparedStatement ps = connection.prepareStatement(FIND_BY_USER_ID_SQL)) {
                ps.setLong(1, userId);

                try (ResultSet rs = ps.executeQuery()) {
                    List<Review> reviews = new ArrayList<>();

                    while (rs.next()) {
                        reviews.add(mapRow(rs));
                    }

                    return reviews;
                }
            }
        } catch (SQLException e) {
            throw new DaoException(
                    "Failed to find reviews by user id: " + userId, e);
        } finally {
            if (connection != null) {
                connectionPool.releaseConnection(connection);
            }
        }
    }

    @Override
    public List<Review> findByTourId(Long tourId) {
        Connection connection = null;

        try {
            connection = connectionPool.getConnection();

            try (PreparedStatement ps = connection.prepareStatement(FIND_BY_TOUR_ID_SQL)) {
                ps.setLong(1, tourId);

                try (ResultSet rs = ps.executeQuery()) {
                    List<Review> reviews = new ArrayList<>();

                    while (rs.next()) {
                        reviews.add(mapRow(rs));
                    }

                    return reviews;
                }
            }
        } catch (SQLException e) {
            throw new DaoException("Failed to find reviews by tour id: " + tourId, e);
        } finally {
            if (connection != null) {
                connectionPool.releaseConnection(connection);
            }
        }
    }

    @Override
    public Optional<Review> findById(Long id) {
        Connection connection = null;

        try {
            connection = connectionPool.getConnection();

            try (PreparedStatement ps = connection.prepareStatement(FIND_BY_ID_SQL)) {
                ps.setLong(1, id);

                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        return Optional.of(mapRow(rs));
                    }
                }

                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new DaoException("Failed to find review by id: " + id, e);
        } finally {
            if (connection != null) {
                connectionPool.releaseConnection(connection);
            }
        }
    }

    @Override
    public List<Review> findAll() {
        Connection connection = null;

        try {
            connection = connectionPool.getConnection();

            try (PreparedStatement ps = connection.prepareStatement(FIND_ALL_SQL);
                 ResultSet rs = ps.executeQuery()) {
                List<Review> reviews = new ArrayList<>();

                while (rs.next()) {
                    reviews.add(mapRow(rs));
                }

                return reviews;
            }
        } catch (SQLException e) {
            throw new DaoException(
                    "Failed to find all reviews", e);
        } finally {
            if (connection != null) {
                connectionPool.releaseConnection(connection);
            }
        }
    }

    @Override
    public Review save(Review review) {
        Connection connection = null;

        try {
            connection = connectionPool.getConnection();

            try (PreparedStatement ps = connection.prepareStatement(SAVE_SQL)) {
                ps.setLong(1, review.getUser().getId());
                ps.setLong(2, review.getTour().getId());
                ps.setInt(3, review.getRating());
                ps.setString(4, review.getComment());

                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        Long generatedId = rs.getLong("id");
                        LocalDateTime createdAt = rs.getObject("created_at", LocalDateTime.class);

                        return new Review(
                                generatedId,
                                review.getUser(),
                                review.getTour(),
                                review.getRating(),
                                review.getComment(),
                                createdAt
                        );
                    }

                    throw new DaoException("Failed to save review, no id was generated");
                }
            }
        } catch (SQLException e) {
            throw new DaoException("Failed to save review: " + review, e);
        } finally {
            if (connection != null) {
                connectionPool.releaseConnection(connection);
            }
        }
    }

    @Override
    public Review update(Review review) {
        Connection connection = null;

        try {
            connection = connectionPool.getConnection();

            try (PreparedStatement ps = connection.prepareStatement(UPDATE_SQL)) {
                ps.setLong(1, review.getUser().getId());
                ps.setLong(2, review.getTour().getId());
                ps.setInt(3, review.getRating());
                ps.setString(4, review.getComment());
                ps.setLong(5, review.getId());

                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        return mapRow(rs);
                    }

                    throw new DaoException("Failed to update review, no rows were affected: " + review.getId());
                }
            }
        } catch (SQLException e) {
            throw new DaoException("Failed to update review: " + review, e);
        } finally {
            if (connection != null) {
                connectionPool.releaseConnection(connection);
            }
        }
    }

    @Override
    public void deleteById(Long id) {
        Connection connection = null;

        try {
            connection = connectionPool.getConnection();

            try (PreparedStatement ps = connection.prepareStatement(DELETE_BY_ID_SQL)) {
                ps.setLong(1, id);

                int affectedRows = ps.executeUpdate();

                if (affectedRows == 0) {
                    throw new DaoException("Failed to delete review by id, no rows were affected: " + id);
                }
            }
        } catch (SQLException e) {
            throw new DaoException("Failed to delete review by id:  " + id, e);
        } finally {
            if (connection != null) {
                connectionPool.releaseConnection(connection);
            }
        }
    }
}
