package com.nargiza.tourbooking.dao.impl;

import com.nargiza.tourbooking.exception.DaoException;
import com.nargiza.tourbooking.dao.FavoriteDao;
import com.nargiza.tourbooking.db.ConnectionPool;
import com.nargiza.tourbooking.model.Favorite;
import com.nargiza.tourbooking.model.Tour;
import com.nargiza.tourbooking.model.User;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class FavoriteDaoJdbcImpl implements FavoriteDao {
    private final ConnectionPool connectionPool;

    private static final String BASE_SELECT = "SELECT id, user_id, tour_id FROM favorites ";
    private static final String FIND_BY_ID_SQL = BASE_SELECT + "WHERE id = ?";
    private static final String FIND_ALL_SQL = BASE_SELECT;
    private static final String SAVE_SQL = "INSERT INTO favorites (user_id, tour_id) VALUES (?, ?) RETURNING id";
    private static final String UPDATE_SQL =
            "UPDATE favorites SET user_id = ?, tour_id = ? WHERE id = ? RETURNING id, user_id, tour_id";
    private static final String DELETE_BY_ID_SQL = "DELETE FROM favorites WHERE id = ?";
    private static final String FIND_BY_USER_ID_AND_TOUR_ID_SQL = BASE_SELECT + "WHERE user_id = ? AND tour_id = ?";
    private static final String FIND_BY_USER_ID_SQL = BASE_SELECT + "WHERE user_id = ?";
    private static final String DELETE_BY_USER_ID_AND_TOUR_ID_SQL =
            "DELETE FROM favorites WHERE user_id = ? AND tour_id = ?";

    public FavoriteDaoJdbcImpl(ConnectionPool connectionPool) {
        this.connectionPool = connectionPool;
    }

    private Favorite mapRow(ResultSet resultSet) throws SQLException {
        Long id = resultSet.getLong("id");
        Long userId = resultSet.getLong("user_id");
        Long tourId = resultSet.getLong("tour_id");

        return new Favorite(id, new User(userId), new Tour(tourId));
    }

    @Override
    public Optional<Favorite> findByUserIdAndTourId(Long userId, Long tourId) {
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
            throw new DaoException(
                    "Failed to find favorite by user id: " + userId +
                            " and tour id: " + tourId, e);
        } finally {
            if (connection != null) {
                connectionPool.releaseConnection(connection);
            }
        }
    }

    @Override
    public List<Favorite> findByUserId(Long userId) {
        Connection connection = null;

        try {
            connection = connectionPool.getConnection();

            try (PreparedStatement ps = connection.prepareStatement(FIND_BY_USER_ID_SQL)) {
                ps.setLong(1, userId);

                try (ResultSet rs = ps.executeQuery()) {
                    List<Favorite> favorites = new ArrayList<>();

                    while (rs.next()) {
                        favorites.add(mapRow(rs));
                    }

                    return favorites;
                }
            }
        } catch (SQLException e) {
            throw new DaoException(
                    "Failed to find favorites by user id: " + userId, e);
        } finally {
            if (connection != null) {
                connectionPool.releaseConnection(connection);
            }
        }
    }

    @Override
    public void deleteByUserIdAndTourId(Long userId, Long tourId) {
        Connection connection = null;

        try {
            connection = connectionPool.getConnection();

            try (PreparedStatement ps = connection.prepareStatement(DELETE_BY_USER_ID_AND_TOUR_ID_SQL)) {
                ps.setLong(1, userId);
                ps.setLong(2, tourId);

                ps.executeUpdate();
            }
        } catch (SQLException e) {
            throw new DaoException(
                    "Failed to delete favorite by user id: " + userId +
                            " and tour id: " + tourId, e);
        } finally {
            if (connection != null) {
                connectionPool.releaseConnection(connection);
            }
        }
    }

    @Override
    public Optional<Favorite> findById(Long id) {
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
            throw new DaoException("Failed to find favorite by id: " + id, e);
        } finally {
            if (connection != null) {
                connectionPool.releaseConnection(connection);
            }
        }
    }

    @Override
    public List<Favorite> findAll() {
        Connection connection = null;

        try {
            connection = connectionPool.getConnection();

            try (PreparedStatement ps = connection.prepareStatement(FIND_ALL_SQL);
                 ResultSet rs = ps.executeQuery()) {
                List<Favorite> favorites = new ArrayList<>();

                while (rs.next()) {
                    favorites.add(mapRow(rs));
                }

                return favorites;
            }
        } catch (SQLException e) {
            throw new DaoException(
                    "Failed to find all favorites", e);
        } finally {
            if (connection != null) {
                connectionPool.releaseConnection(connection);
            }
        }
    }

    @Override
    public Favorite save(Favorite favorite) {
        Connection connection = null;

        try {
            connection = connectionPool.getConnection();

            try (PreparedStatement ps = connection.prepareStatement(SAVE_SQL)) {
                ps.setLong(1, favorite.getUser().getId());
                ps.setLong(2, favorite.getTour().getId());

                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        Long generatedId = rs.getLong("id");

                        return new Favorite(
                                generatedId,
                                favorite.getUser(),
                                favorite.getTour()
                        );
                    }

                    throw new DaoException("Failed to save favorite, no id was generated");
                }

            }
        } catch (SQLException e) {
            throw new DaoException("Failed to save a favorite: " + favorite, e);
        } finally {
            if (connection != null) {
                connectionPool.releaseConnection(connection);
            }
        }
    }

    @Override
    public Favorite update(Favorite favorite) {
        Connection connection = null;

        try {
            connection = connectionPool.getConnection();

            try (PreparedStatement ps = connection.prepareStatement(UPDATE_SQL)) {
                ps.setLong(1, favorite.getUser().getId());
                ps.setLong(2, favorite.getTour().getId());
                ps.setLong(3, favorite.getId());

                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        return mapRow(rs);
                    }

                    throw new DaoException("Failed to update favorite, no rows were affected: " + favorite.getId());
                }
            }
        } catch (SQLException e) {
            throw new DaoException("Failed to update favorite: " + favorite, e);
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
                    throw new DaoException("Failed to delete favorite by id, no rows were affected: " + id);
                }
            }
        } catch (SQLException e) {
            throw new DaoException(
                    "Failed to delete favorite by id: " + id, e);
        } finally {
            if (connection != null) {
                connectionPool.releaseConnection(connection);
            }
        }
    }
}
