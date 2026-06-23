package com.nargiza.tourbooking.dao.impl;

import com.nargiza.tourbooking.exception.DaoException;
import com.nargiza.tourbooking.dao.UserDao;
import com.nargiza.tourbooking.db.ConnectionPool;
import com.nargiza.tourbooking.dto.PageResult;
import com.nargiza.tourbooking.model.Role;
import com.nargiza.tourbooking.model.User;
import com.nargiza.tourbooking.model.enums.RoleName;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class UserDaoJdbcImpl implements UserDao {
    private final ConnectionPool connectionPool;

    private static final String BASE_SELECT = "SELECT u.id, u.first_name, u.last_name, u.email, u.password_hash, "
            + "u.phone_number, u.is_blocked, r.id AS role_id, r.name AS role_name " + "FROM users u "
            + "JOIN roles r ON u.role_id = r.id ";

    private static final String FIND_BY_ID_SQL = BASE_SELECT + "WHERE u.id = ?";
    private static final String FIND_ALL_SQL = BASE_SELECT;
    private static final String FIND_BY_EMAIL_SQL = BASE_SELECT + "WHERE u.email = ?";
    private static final String FIND_BY_PHONE_SQL = BASE_SELECT + "WHERE u.phone_number = ?";
    private static final String FIND_BY_ROLE_NAME_SQL = BASE_SELECT + "WHERE r.name = ?";
    private static final String FIND_PAGE_SQL = BASE_SELECT + "ORDER BY u.id LIMIT ? OFFSET ?";
    private static final String COUNT_ALL_SQL = "SELECT COUNT(*) FROM users";

    private static final String SAVE_SQL = "INSERT INTO users (first_name, last_name, email, password_hash, phone_number, is_blocked, role_id) "
            + "VALUES (?, ?, ?, ?, ?, ?, ?) RETURNING id";

    private static final String UPDATE_SQL = "UPDATE users SET first_name = ?, last_name = ?, email = ?, password_hash = ?, "
            + "phone_number = ?, is_blocked = ?, role_id = ? WHERE id = ?";

    private static final String DELETE_BY_ID_SQL = "DELETE FROM users WHERE id = ?";
    private static final String BLOCK_BY_ID_SQL = "UPDATE users SET is_blocked = true WHERE id = ?";
    private static final String UNBLOCK_BY_ID_SQL = "UPDATE users SET is_blocked = false WHERE id = ?";

    public UserDaoJdbcImpl(ConnectionPool connectionPool) {
        this.connectionPool = connectionPool;
    }

    /**
     * Finds a user by email address.
     *
     * @param email email address to search for
     * @return an {@link Optional} containing the found user, or an empty {@link Optional} if no user exists
     * with the specified email
     * @throws DaoException if a database access error occurs
     */
    @Override
    public Optional<User> findByEmail(String email) {
        return findOneByString(FIND_BY_EMAIL_SQL, email, "email");
    }

    /**
     * Finds a user by phone number.
     *
     * @param phoneNumber phone number to search for
     * @return an {@link Optional} containing the found user, or an empty {@link Optional} if no user exists
     * with the specified phone number
     * @throws DaoException if a database access error occurs
     */
    @Override
    public Optional<User> findByPhoneNumber(String phoneNumber) {
        return findOneByString(FIND_BY_PHONE_SQL, phoneNumber, "phone number");
    }

    @Override
    public List<User> findByRoleName(RoleName roleName) {
        Connection connection = null;

        try {
            connection = connectionPool.getConnection();

            try (PreparedStatement ps = connection.prepareStatement(FIND_BY_ROLE_NAME_SQL)) {
                ps.setString(1, roleName.name());

                try (ResultSet rs = ps.executeQuery()) {
                    List<User> users = new ArrayList<>();

                    while (rs.next()) {
                        users.add(mapRow(rs));
                    }

                    return users;
                }
            }
        } catch (SQLException e) {
            throw new DaoException("Failed to find users by role name: " + roleName, e);
        } finally {
            if (connection != null) {
                connectionPool.releaseConnection(connection);
            }
        }
    }

    @Override
    public PageResult<User> findPage(int requestedPage, int requestedSize) {
        int size = Math.max(1, requestedSize);
        int page = Math.max(0, requestedPage);
        Connection connection = null;

        try {
            connection = connectionPool.getConnection();
            int totalUsers = countUsers(connection);
            int totalPages = (int) Math.ceil((double) totalUsers / size);
            page = totalPages > 0 ? Math.min(page, totalPages - 1) : 0;

            try (PreparedStatement ps = connection.prepareStatement(FIND_PAGE_SQL)) {
                ps.setInt(1, size);
                ps.setInt(2, page * size);

                try (ResultSet rs = ps.executeQuery()) {
                    List<User> users = new ArrayList<>();
                    while (rs.next()) {
                        users.add(mapRow(rs));
                    }
                    return new PageResult<>(users, page, totalPages);
                }
            }
        } catch (SQLException e) {
            throw new DaoException("Failed to find a page of users", e);
        } finally {
            if (connection != null) {
                connectionPool.releaseConnection(connection);
            }
        }
    }

    @Override
    public void blockById(Long id) {
        updateBlockStatus(BLOCK_BY_ID_SQL, id, "block");
    }

    @Override
    public void unblockById(Long id) {
        updateBlockStatus(UNBLOCK_BY_ID_SQL, id, "unblock");
    }

    @Override
    public Optional<User> findById(Long id) {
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
            throw new DaoException("Failed to find user by id: " + id, e);
        } finally {
            if (connection != null) {
                connectionPool.releaseConnection(connection);
            }
        }
    }

    @Override
    public List<User> findAll() {
        Connection connection = null;

        try {
            connection = connectionPool.getConnection();

            try (PreparedStatement ps = connection.prepareStatement(FIND_ALL_SQL);
                    ResultSet rs = ps.executeQuery()) {
                List<User> users = new ArrayList<>();

                while (rs.next()) {
                    users.add(mapRow(rs));
                }

                return users;
            }
        } catch (SQLException e) {
            throw new DaoException("Failed to find all users", e);
        } finally {
            if (connection != null) {
                connectionPool.releaseConnection(connection);
            }
        }
    }

    /**
     * Saves a new user to the database using JDBC.
     * <p>
     * Obtains a connection from the {@link ConnectionPool}, prepare and executes the user INSERT statement,
     * maps the generated identifier from the {@link ResultSet}, creates a new {@link User} instance
     * containing the generated id and the persisted data, and releases the database connection back to the pool.
     * </p>
     *
     * @param user user entity to persist
     * @return the saved user containing the generated database identifier
     * @throws DaoException if the user cannot be saved or a database access error occurs
     */
    @Override
    public User save(User user) {
        Connection connection = null;

        try {
            connection = connectionPool.getConnection();

            try (PreparedStatement ps = connection.prepareStatement(SAVE_SQL)) {
                ps.setString(1, user.getFirstName());
                ps.setString(2, user.getLastName());
                ps.setString(3, user.getEmail());
                ps.setString(4, user.getPasswordHash());
                ps.setString(5, user.getPhoneNumber());
                ps.setBoolean(6, user.isBlocked());
                ps.setLong(7, user.getRole().getId());

                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        return new User(rs.getLong("id"), user.getFirstName(), user.getLastName(), user.getEmail(),
                                user.getPasswordHash(), user.isBlocked(), user.getPhoneNumber(), user.getRole());
                    }

                    throw new DaoException("Failed to save user, no id was generated");
                }
            }
        } catch (SQLException e) {
            throw new DaoException("Failed to save user: " + user, e);
        } finally {
            if (connection != null) {
                connectionPool.releaseConnection(connection);
            }
        }
    }

    @Override
    public User update(User user) {
        Connection connection = null;

        try {
            connection = connectionPool.getConnection();

            try (PreparedStatement ps = connection.prepareStatement(UPDATE_SQL)) {
                ps.setString(1, user.getFirstName());
                ps.setString(2, user.getLastName());
                ps.setString(3, user.getEmail());
                ps.setString(4, user.getPasswordHash());
                ps.setString(5, user.getPhoneNumber());
                ps.setBoolean(6, user.isBlocked());
                ps.setLong(7, user.getRole().getId());
                ps.setLong(8, user.getId());

                int affectedRows = ps.executeUpdate();

                if (affectedRows == 0) {
                    throw new DaoException("Failed to update user, no rows were affected: " + user.getId());
                }
            }
        } catch (SQLException e) {
            throw new DaoException("Failed to update user: " + user, e);
        } finally {
            if (connection != null) {
                connectionPool.releaseConnection(connection);
            }
        }

        return findById(user.getId())
                .orElseThrow(() -> new DaoException("Updated user was not found: " + user.getId()));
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
                    throw new DaoException("Failed to delete user, no rows were affected: " + id);
                }
            }
        } catch (SQLException e) {
            throw new DaoException("Failed to delete user by id: " + id, e);
        } finally {
            if (connection != null) {
                connectionPool.releaseConnection(connection);
            }
        }
    }

    private User mapRow(ResultSet rs) throws SQLException {
        return new User(rs.getLong("id"), rs.getString("first_name"), rs.getString("last_name"), rs.getString("email"),
                rs.getString("password_hash"), rs.getBoolean("is_blocked"), rs.getString("phone_number"),
                new Role(rs.getLong("role_id"), RoleName.valueOf(rs.getString("role_name"))));
    }

    private Optional<User> findOneByString(String sql, String value, String fieldName) {
        Connection connection = null;

        try {
            connection = connectionPool.getConnection();

            try (PreparedStatement ps = connection.prepareStatement(sql)) {
                ps.setString(1, value);

                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        return Optional.of(mapRow(rs));
                    }

                    return Optional.empty();
                }
            }
        } catch (SQLException e) {
            throw new DaoException("Failed to find user by " + fieldName + ": " + value, e);
        } finally {
            if (connection != null) {
                connectionPool.releaseConnection(connection);
            }
        }
    }

    private int countUsers(Connection connection) throws SQLException {
        try (PreparedStatement ps = connection.prepareStatement(COUNT_ALL_SQL);
             ResultSet rs = ps.executeQuery()) {
            rs.next();
            return rs.getInt(1);
        }
    }

    private void updateBlockStatus(String sql, Long id, String action) {
        Connection connection = null;

        try {
            connection = connectionPool.getConnection();

            try (PreparedStatement ps = connection.prepareStatement(sql)) {
                ps.setLong(1, id);

                int affectedRows = ps.executeUpdate();

                if (affectedRows == 0) {
                    throw new DaoException("Failed to " + action + " user, no rows were affected: " + id);
                }
            }
        } catch (SQLException e) {
            throw new DaoException("Failed to " + action + " user by id: " + id, e);
        } finally {
            if (connection != null) {
                connectionPool.releaseConnection(connection);
            }
        }
    }
}
