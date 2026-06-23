package com.nargiza.tourbooking.dao.impl;

import com.nargiza.tourbooking.exception.DaoException;
import com.nargiza.tourbooking.dao.RoleDao;
import com.nargiza.tourbooking.db.ConnectionPool;
import com.nargiza.tourbooking.model.Role;
import com.nargiza.tourbooking.model.enums.RoleName;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class RoleDaoJdbcImpl implements RoleDao {
    private final ConnectionPool connectionPool;

    private static final String FIND_BY_ID_SQL = "SELECT id, name FROM roles WHERE id = ?";
    private static final String FIND_BY_NAME_SQL = "SELECT id, name FROM roles WHERE name = ?";
    private static final String FIND_ALL_SQL = "SELECT id, name FROM roles";

    public RoleDaoJdbcImpl(ConnectionPool connectionPool) {
        this.connectionPool = connectionPool;
    }

    private Role mapRow(ResultSet resultSet) throws SQLException {
        Long id = resultSet.getLong("id");
        RoleName name = RoleName.valueOf(resultSet.getString("name"));

        return new Role(id, name);
    }

    @Override
    public Optional<Role> findByName(RoleName name) {
        Connection connection = null;

        try {
            connection = connectionPool.getConnection();

            try (PreparedStatement ps = connection.prepareStatement(FIND_BY_NAME_SQL)) {
                ps.setString(1, name.name());

                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        return Optional.of(mapRow(rs));
                    }

                    return Optional.empty();
                }
            }
        } catch (SQLException e) {
            throw new DaoException("Failed to find role by name: " + name, e);
        } finally {
            if (connection != null) {
                connectionPool.releaseConnection(connection);
            }
        }
    }

    @Override
    public Optional<Role> findById(Long id) {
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
            throw new DaoException("Failed to find role by id: " + id, e);
        } finally {
            if (connection != null) {
                connectionPool.releaseConnection(connection);
            }
        }
    }

    @Override
    public List<Role> findAll() {
        Connection connection = null;

        try {
            connection = connectionPool.getConnection();

            try (PreparedStatement ps = connection.prepareStatement(FIND_ALL_SQL);
                    ResultSet rs = ps.executeQuery()) {
                List<Role> roles = new ArrayList<>();

                while (rs.next()) {
                    roles.add(mapRow(rs));
                }

                return roles;
            }
        } catch (SQLException e) {
            throw new DaoException("Failed to find all roles", e);
        } finally {
            if (connection != null) {
                connectionPool.releaseConnection(connection);
            }
        }
    }

    @Override
    public Role save(Role role) {
        throw new UnsupportedOperationException("Roles are fixed reference data");
    }

    @Override
    public Role update(Role role) {
        throw new UnsupportedOperationException("Roles are fixed reference data");
    }

    @Override
    public void deleteById(Long id) {
        throw new UnsupportedOperationException("Roles are fixed reference data");
    }
}
