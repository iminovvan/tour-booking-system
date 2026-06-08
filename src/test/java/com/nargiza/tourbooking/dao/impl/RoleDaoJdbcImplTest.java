package com.nargiza.tourbooking.dao.impl;

import com.nargiza.tourbooking.config.DatabaseProperties;
import com.nargiza.tourbooking.dao.RoleDao;
import com.nargiza.tourbooking.db.ConnectionFactory;
import com.nargiza.tourbooking.db.ConnectionPool;
import com.nargiza.tourbooking.model.Role;
import com.nargiza.tourbooking.model.enums.RoleName;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

public class RoleDaoJdbcImplTest {
    private ConnectionPool connectionPool;
    private RoleDao roleDao;

    @BeforeEach
    void setUp() {
        DatabaseProperties databaseProperties =DatabaseProperties.load();
        ConnectionFactory connectionFactory = new ConnectionFactory();
        connectionPool = new ConnectionPool(connectionFactory, databaseProperties);
        roleDao = new RoleDaoJdbcImpl(connectionPool);
    }

    @AfterEach
    void close() {
        connectionPool.close();
    }

    @Test
    void shouldFindRoleByName() {
        Optional<Role> role = roleDao.findByName(RoleName.USER);

        Assertions.assertTrue(role.isPresent());
        Assertions.assertEquals(RoleName.USER, role.get().getName());
    }

    @Test
    void shouldFindRoleById() {
        Long id = roleDao.findByName(RoleName.USER)
                .orElseThrow()
                .getId();

        Optional<Role> role = roleDao.findById(id);

        Assertions.assertTrue(role.isPresent());
        Assertions.assertEquals(RoleName.USER, role.get().getName());
    }

    @Test
    void shouldFindAllRoles() {
        List<Role> roles = roleDao.findAll();
        List<RoleName> roleNames = roles.stream().map(Role::getName).toList();

        Assertions.assertEquals(3, roles.size());
        Assertions.assertTrue(roleNames.contains(RoleName.USER));
        Assertions.assertTrue(roleNames.contains(RoleName.ADMIN));
        Assertions.assertTrue(roleNames.contains(RoleName.MANAGER));
    }
}
