package com.nargiza.tourbooking.dao.impl;

import com.nargiza.tourbooking.exception.DaoException;
import com.nargiza.tourbooking.dao.TourDao;
import com.nargiza.tourbooking.db.ConnectionPool;
import com.nargiza.tourbooking.dto.PageResult;
import com.nargiza.tourbooking.model.Location;
import com.nargiza.tourbooking.model.Tour;
import com.nargiza.tourbooking.model.TourStatus;
import com.nargiza.tourbooking.model.User;
import com.nargiza.tourbooking.model.enums.TourStatusName;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class TourDaoJdbcImpl implements TourDao {
    private final ConnectionPool connectionPool;

    private static final String BASE_SELECT =
            "SELECT t.id, t.title, t.description, t.price, t.duration_days, t.available_seats, t.start_date, " +
                    "l.id AS location_id, l.country AS location_country, l.city AS location_city, " +
                    "ts.id AS status_id, ts.name AS status_name, t.manager_id " +
                    "FROM tours t " +
                    "JOIN locations l ON t.location_id = l.id " +
                    "JOIN tour_statuses ts ON t.status_id = ts.id ";

    private static final String FIND_BY_ID_SQL = BASE_SELECT + "WHERE t.id = ?";
    private static final String FIND_ALL_SQL = BASE_SELECT;
    private static final String FIND_BY_LOCATION_ID_SQL = BASE_SELECT + "WHERE t.location_id = ?";
    private static final String FIND_BY_MANAGER_ID_SQL = BASE_SELECT + "WHERE t.manager_id = ?";
    private static final String FIND_BY_STATUS_NAME_SQL = BASE_SELECT + "WHERE ts.name = ?";

    // LIMIT selects one page; OFFSET skips tours from earlier pages.
    private static final String FIND_PAGE_BY_STATUS_NAME_SQL = BASE_SELECT +
            "WHERE ts.name = ? ORDER BY t.start_date NULLS LAST, t.id LIMIT ? OFFSET ?";
    private static final String COUNT_BY_STATUS_NAME_SQL =
            "SELECT COUNT(*) FROM tours t JOIN tour_statuses ts ON t.status_id = ts.id WHERE ts.name = ?";
    private static final String FIND_PAGE_BY_MANAGER_ID_SQL = BASE_SELECT +
            "WHERE t.manager_id = ? ORDER BY t.start_date NULLS LAST, t.id LIMIT ? OFFSET ?";
    private static final String COUNT_BY_MANAGER_ID_SQL = "SELECT COUNT(*) FROM tours WHERE manager_id = ?";
    private static final String FIND_PAGE_SQL = BASE_SELECT + "ORDER BY t.start_date NULLS LAST, t.id LIMIT ? OFFSET ?";
    private static final String COUNT_ALL_SQL = "SELECT COUNT(*) FROM tours";

    private static final String SAVE_SQL =
            "INSERT INTO tours (title, description, price, duration_days, available_seats, start_date, location_id, status_id, manager_id) " +
                    "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?) RETURNING id";

    private static final String UPDATE_SQL =
            "UPDATE tours SET title = ?, description = ?, price = ?, duration_days = ?, available_seats = ?, start_date = ?, " +
                    "location_id = ?, status_id = ? WHERE id = ?";

    private static final String DELETE_BY_ID_SQL = "DELETE FROM tours WHERE id = ?";

    private static final String UPDATE_STATUS_SQL =
            "UPDATE tours SET status_id = ? WHERE id = ?";

    public TourDaoJdbcImpl(ConnectionPool connectionPool) {
        this.connectionPool = connectionPool;
    }

    private Tour mapRow(ResultSet rs) throws SQLException {
        Long id = rs.getLong("id");
        String title = rs.getString("title");
        String description = rs.getString("description");
        BigDecimal price = rs.getBigDecimal("price");
        int durationDays = rs.getInt("duration_days");
        int availableSeats = rs.getInt("available_seats");
        LocalDate startDate = rs.getObject("start_date", LocalDate.class);
        Long locationId = rs.getLong("location_id");
        String locationCountry = rs.getString("location_country");
        String locationCity = rs.getString("location_city");
        Long statusId = rs.getLong("status_id");
        TourStatusName statusName = TourStatusName.valueOf(rs.getString("status_name"));
        Long managerId = rs.getLong("manager_id");

        Tour tour = new Tour(
                id,
                title,
                description,
                price,
                durationDays,
                availableSeats,
                new Location(locationId, locationCountry, locationCity),
                new TourStatus(statusId, statusName)
        );
        tour.setStartDate(startDate);
        tour.setManager(new User(managerId));
        return tour;
    }

    @Override
    public List<Tour> findByLocationId(Long locationId) {
        return findListByLong(FIND_BY_LOCATION_ID_SQL, locationId, "location id");
    }

    @Override
    public List<Tour> findByManagerId(Long managerId) {
        return findListByLong(FIND_BY_MANAGER_ID_SQL, managerId, "manager id");
    }

    @Override
    public List<Tour> findByStatusName(TourStatusName statusName) {
        Connection connection = null;

        try {
            connection = connectionPool.getConnection();

            try (PreparedStatement ps = connection.prepareStatement(FIND_BY_STATUS_NAME_SQL)) {
                ps.setString(1, statusName.name());

                try (ResultSet rs = ps.executeQuery()) {
                    List<Tour> tours = new ArrayList<>();

                    while (rs.next()) {
                        tours.add(mapRow(rs));
                    }

                    return tours;
                }
            }
        } catch (SQLException e) {
            throw new DaoException("Failed to find tours by status name: " + statusName, e);
        } finally {
            if (connection != null) {
                connectionPool.releaseConnection(connection);
            }
        }
    }

    @Override
    public PageResult<Tour> findPageByStatusName(TourStatusName statusName, int requestedPage, int requestedSize) {
        int size = Math.max(1, requestedSize);
        int page = Math.max(0, requestedPage);
        Connection connection = null;

        try {
            connection = connectionPool.getConnection();
            int totalTours = countToursByStatus(connection, statusName);
            int totalPages = (int) Math.ceil((double) totalTours / size);

            // A stale link such as ?page=9 should show the last page, not an empty page.
            page = totalPages > 0 ? Math.min(page, totalPages - 1) : 0;

            try (PreparedStatement ps = connection.prepareStatement(FIND_PAGE_BY_STATUS_NAME_SQL)) {
                ps.setString(1, statusName.name());
                ps.setInt(2, size);
                ps.setInt(3, page * size);

                try (ResultSet rs = ps.executeQuery()) {
                    List<Tour> tours = new ArrayList<>();
                    while (rs.next()) {
                        tours.add(mapRow(rs));
                    }
                    return new PageResult<>(tours, page, totalPages);
                }
            }
        } catch (SQLException e) {
            throw new DaoException("Failed to find a page of tours by status: " + statusName, e);
        } finally {
            if (connection != null) {
                connectionPool.releaseConnection(connection);
            }
        }
    }

    @Override
    public PageResult<Tour> findPageByManagerId(Long managerId, int requestedPage, int requestedSize) {
        int size = Math.max(1, requestedSize);
        int page = Math.max(0, requestedPage);
        Connection connection = null;

        try {
            connection = connectionPool.getConnection();
            int totalTours = countToursByManager(connection, managerId);
            int totalPages = (int) Math.ceil((double) totalTours / size);
            page = totalPages > 0 ? Math.min(page, totalPages - 1) : 0;

            try (PreparedStatement ps = connection.prepareStatement(FIND_PAGE_BY_MANAGER_ID_SQL)) {
                ps.setLong(1, managerId);
                ps.setInt(2, size);
                ps.setInt(3, page * size);

                try (ResultSet rs = ps.executeQuery()) {
                    List<Tour> tours = new ArrayList<>();
                    while (rs.next()) {
                        tours.add(mapRow(rs));
                    }
                    return new PageResult<>(tours, page, totalPages);
                }
            }
        } catch (SQLException e) {
            throw new DaoException("Failed to find a page of tours by manager id: " + managerId, e);
        } finally {
            if (connection != null) {
                connectionPool.releaseConnection(connection);
            }
        }
    }

    @Override
    public PageResult<Tour> findPage(int requestedPage, int requestedSize) {
        int size = Math.max(1, requestedSize);
        int page = Math.max(0, requestedPage);
        Connection connection = null;

        try {
            connection = connectionPool.getConnection();
            int totalTours = countAllTours(connection);
            int totalPages = (int) Math.ceil((double) totalTours / size);
            page = totalPages > 0 ? Math.min(page, totalPages - 1) : 0;

            try (PreparedStatement ps = connection.prepareStatement(FIND_PAGE_SQL)) {
                ps.setInt(1, size);
                ps.setInt(2, page * size);

                try (ResultSet rs = ps.executeQuery()) {
                    List<Tour> tours = new ArrayList<>();
                    while (rs.next()) {
                        tours.add(mapRow(rs));
                    }
                    return new PageResult<>(tours, page, totalPages);
                }
            }
        } catch (SQLException e) {
            throw new DaoException("Failed to find a page of all tours", e);
        } finally {
            if (connection != null) {
                connectionPool.releaseConnection(connection);
            }
        }
    }

    private int countToursByStatus(Connection connection, TourStatusName statusName) throws SQLException {
        try (PreparedStatement ps = connection.prepareStatement(COUNT_BY_STATUS_NAME_SQL)) {
            ps.setString(1, statusName.name());

            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    private int countToursByManager(Connection connection, Long managerId) throws SQLException {
        try (PreparedStatement ps = connection.prepareStatement(COUNT_BY_MANAGER_ID_SQL)) {
            ps.setLong(1, managerId);

            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    private int countAllTours(Connection connection) throws SQLException {
        try (PreparedStatement ps = connection.prepareStatement(COUNT_ALL_SQL);
             ResultSet rs = ps.executeQuery()) {
            rs.next();
            return rs.getInt(1);
        }
    }

    private List<Tour> findListByLong(String sql, Long value, String fieldName) {
        Connection connection = null;

        try {
            connection = connectionPool.getConnection();

            try (PreparedStatement ps = connection.prepareStatement(sql)) {
                ps.setLong(1, value);

                try (ResultSet rs = ps.executeQuery()) {
                    List<Tour> tours = new ArrayList<>();

                    while (rs.next()) {
                        tours.add(mapRow(rs));
                    }

                    return tours;
                }
            }
        } catch (SQLException e) {
            throw new DaoException("Failed to find tours by " + fieldName + ": " + value, e);
        } finally {
            if (connection != null) {
                connectionPool.releaseConnection(connection);
            }
        }
    }

    @Override
    public Optional<Tour> findById(Long id) {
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
            throw new DaoException("Failed to find tour by id: " + id, e);
        } finally {
            if (connection != null) {
                connectionPool.releaseConnection(connection);
            }
        }
    }

    @Override
    public List<Tour> findAll() {
        Connection connection = null;

        try {
            connection = connectionPool.getConnection();

            try (PreparedStatement ps = connection.prepareStatement(FIND_ALL_SQL);
                 ResultSet rs = ps.executeQuery()) {
                List<Tour> tours = new ArrayList<>();

                while (rs.next()) {
                    tours.add(mapRow(rs));
                }

                return tours;
            }
        } catch (SQLException e) {
            throw new DaoException("Failed to find all tours", e);
        } finally {
            if (connection != null) {
                connectionPool.releaseConnection(connection);
            }
        }
    }

    @Override
    public Tour save(Tour tour) {
        Connection connection = null;

        try {
            connection = connectionPool.getConnection();

            try (PreparedStatement ps = connection.prepareStatement(SAVE_SQL)) {
                ps.setString(1, tour.getTitle());
                ps.setString(2, tour.getDescription());
                ps.setBigDecimal(3, tour.getPrice());
                ps.setInt(4, tour.getDurationDays());
                ps.setInt(5, tour.getAvailableSeats());
                ps.setObject(6, tour.getStartDate());
                ps.setLong(7, tour.getLocation().getId());
                ps.setLong(8, tour.getStatus().getId());
                ps.setLong(9, tour.getManager().getId());

                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        Tour savedTour = new Tour(
                                rs.getLong("id"),
                                tour.getTitle(),
                                tour.getDescription(),
                                tour.getPrice(),
                                tour.getDurationDays(),
                                tour.getAvailableSeats(),
                                tour.getLocation(),
                                tour.getStatus()
                        );
                        savedTour.setStartDate(tour.getStartDate());
                        savedTour.setManager(tour.getManager());
                        return savedTour;
                    }

                    throw new DaoException("Failed to save tour, no id was generated");
                }
            }
        } catch (SQLException e) {
            throw new DaoException("Failed to save tour: " + tour, e);
        } finally {
            if (connection != null) {
                connectionPool.releaseConnection(connection);
            }
        }
    }

    @Override
    public Tour update(Tour tour) {
        Connection connection = null;

        try {
            connection = connectionPool.getConnection();

            try (PreparedStatement ps = connection.prepareStatement(UPDATE_SQL)) {
                ps.setString(1, tour.getTitle());
                ps.setString(2, tour.getDescription());
                ps.setBigDecimal(3, tour.getPrice());
                ps.setInt(4, tour.getDurationDays());
                ps.setInt(5, tour.getAvailableSeats());
                ps.setObject(6, tour.getStartDate());
                ps.setLong(7, tour.getLocation().getId());
                ps.setLong(8, tour.getStatus().getId());
                ps.setLong(9, tour.getId());

                int affectedRows = ps.executeUpdate();

                if (affectedRows == 0) {
                    throw new DaoException("Failed to update tour, no rows were affected: " + tour.getId());
                }
            }
        } catch (SQLException e) {
            throw new DaoException("Failed to update tour: " + tour, e);
        } finally {
            if (connection != null) {
                connectionPool.releaseConnection(connection);
            }
        }

        return findById(tour.getId())
                .orElseThrow(() -> new DaoException("Updated tour was not found: " + tour.getId()));
    }

    @Override
    public void updateStatus(Long tourId, Long statusId) {
        Connection connection = null;

        try {
            connection = connectionPool.getConnection();

            try (PreparedStatement ps = connection.prepareStatement(UPDATE_STATUS_SQL)) {
                ps.setLong(1, statusId);
                ps.setLong(2, tourId);

                int affectedRows = ps.executeUpdate();

                if (affectedRows == 0) {
                    throw new DaoException("Failed to update tour status, no rows were affected: " + tourId);
                }
            }
        } catch (SQLException e) {
            throw new DaoException("Failed to update tour status by tour id: " + tourId, e);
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
                    throw new DaoException("Failed to delete tour, no rows were affected: " + id);
                }
            }
        } catch (SQLException e) {
            throw new DaoException("Failed to delete tour by id: " + id, e);
        } finally {
            if (connection != null) {
                connectionPool.releaseConnection(connection);
            }
        }
    }
}
