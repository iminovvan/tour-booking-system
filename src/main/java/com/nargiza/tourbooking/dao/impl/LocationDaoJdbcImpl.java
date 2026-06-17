package com.nargiza.tourbooking.dao.impl;

import com.nargiza.tourbooking.exception.DaoException;
import com.nargiza.tourbooking.dao.LocationDao;
import com.nargiza.tourbooking.db.ConnectionPool;
import com.nargiza.tourbooking.model.Location;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class LocationDaoJdbcImpl implements LocationDao {
    private final ConnectionPool connectionPool;

    private static final String FIND_BY_ID_SQL = "SELECT id, country, city FROM locations WHERE id = ?";
    private static final String FIND_ALL_SQL = "SELECT id, country, city FROM locations";
    private static final String FIND_BY_COUNTRY_AND_CITY_SQL =
            "SELECT id, country, city FROM locations WHERE country = ? AND city = ?";
    private static final String SAVE_SQL = "INSERT INTO locations(country, city) VALUES(?, ?) RETURNING id";
    private static final String UPDATE_SQL =
            "UPDATE locations SET country = ?, city = ? WHERE id = ? RETURNING id, country, city";

    public LocationDaoJdbcImpl(ConnectionPool connectionPool) {
        this.connectionPool = connectionPool;
    }

    private Location mapRow(ResultSet resultSet) throws SQLException {
        Long id = resultSet.getLong("id");
        String country = resultSet.getString("country");
        String city = resultSet.getString("city");

        return new Location(id, country, city);
    }

    @Override
    public Optional<Location> findByCountryAndCity(String country, String city) {
        Connection connection = null;

        try {
            connection = connectionPool.getConnection();

            try (PreparedStatement ps = connection.prepareStatement(FIND_BY_COUNTRY_AND_CITY_SQL)) {
                ps.setString(1, country);
                ps.setString(2, city);

                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        return Optional.of(mapRow(rs));
                    }
                }

                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new DaoException("Failed to find by country: " + country + " and city: " + city, e);
        } finally {
            if (connection != null) {
                connectionPool.releaseConnection(connection);
            }
        }
    }

    @Override
    public Optional<Location> findById(Long id) {
        Connection connection = null;

        try {
            connection = connectionPool.getConnection();

            try (PreparedStatement ps = connection.prepareStatement(FIND_BY_ID_SQL)) {
                ps.setLong(1, id);

                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        return Optional.of(mapRow(rs));
                    }

                    return Optional.empty();
                }
            }
        } catch (SQLException e) {
            throw new DaoException("Failed to find location by id: " + id, e);
        } finally {
            if (connection != null) {
                connectionPool.releaseConnection(connection);
            }
        }
    }

    @Override
    public List<Location> findAll() {
        Connection connection = null;

        try {
            connection = connectionPool.getConnection();

            try (PreparedStatement ps = connection.prepareStatement(FIND_ALL_SQL);
                 ResultSet rs = ps.executeQuery()) {
                List<Location> locations = new ArrayList<>();

                while (rs.next()) {
                    locations.add(mapRow(rs));
                }

                return locations;
            }
        } catch (SQLException e) {
            throw new DaoException("Failed to find all locations", e);
        } finally {
            if (connection != null) {
                connectionPool.releaseConnection(connection);
            }
        }
    }

    @Override
    public Location save(Location location) {
        Connection connection = null;

        try {
            connection = connectionPool.getConnection();

            try (PreparedStatement ps = connection.prepareStatement(SAVE_SQL)) {
                ps.setString(1, location.getCountry());
                ps.setString(2, location.getCity());

                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        Long generatedId = rs.getLong("id");
                        return new Location(generatedId, location.getCountry(), location.getCity());
                    }
                }

                throw new DaoException("Failed to save the location, no ID was returned");
            }
        } catch (SQLException e) {
            throw new DaoException("Failed to save location: " + location, e);
        } finally {
            if (connection != null) {
                connectionPool.releaseConnection(connection);
            }
        }
    }

    @Override
    public Location update(Location location) {
        Connection connection = null;

        try {
            connection = connectionPool.getConnection();

            try (PreparedStatement ps = connection.prepareStatement(UPDATE_SQL)) {
                ps.setString(1, location.getCountry());
                ps.setString(2, location.getCity());
                ps.setLong(3, location.getId());

                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        return mapRow(rs);
                    }

                    throw new DaoException("Failed to update location, no rows were affected: " + location.getId());
                }
            }
        } catch (SQLException e) {
            throw new DaoException("Failed to update location: " + location, e);
        } finally {
            if (connection != null) {
                connectionPool.releaseConnection(connection);
            }
        }
    }

    @Override
    public void deleteById(Long id) {
        throw new UnsupportedOperationException("Locations cannot be deleted");
    }
}
