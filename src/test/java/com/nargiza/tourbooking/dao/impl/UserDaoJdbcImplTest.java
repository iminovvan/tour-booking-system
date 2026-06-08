package com.nargiza.tourbooking.dao.impl;

import com.nargiza.tourbooking.config.DatabaseProperties;
import com.nargiza.tourbooking.dao.UserDao;
import com.nargiza.tourbooking.db.ConnectionFactory;
import com.nargiza.tourbooking.db.ConnectionPool;
import com.nargiza.tourbooking.model.User;
import com.nargiza.tourbooking.model.enums.RoleName;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

public class UserDaoJdbcImplTest {
    private UserDao userDao;

    @BeforeEach
    void setUp() {
        DatabaseProperties databaseProperties = DatabaseProperties.load();
        ConnectionFactory connectionFactory = new ConnectionFactory();
        ConnectionPool connectionPool = new ConnectionPool(connectionFactory, databaseProperties);

        userDao = new UserDaoJdbcImpl(connectionPool);
    }

    @Test
    void shouldFindUserByEmail() {
        Optional<User> user = userDao.findByEmail("test.user@example.com");

        Assertions.assertTrue(user.isPresent());
        Assertions.assertEquals("Test", user.get().getFirstName());
        Assertions.assertEquals("User", user.get().getLastName());
        Assertions.assertEquals("+77000000001", user.get().getPhoneNumber());
    }

    @Test
    void shouldReturnEmptyWhenUserEmailDoesNotExist() {
        Optional<User> user = userDao.findByEmail("missing.user@example.com");

        Assertions.assertTrue(user.isEmpty());
    }

    @Test
    void shouldFindUserByPhoneNumber() {
        Optional<User> user = userDao.findByPhoneNumber("+77000000001");

        Assertions.assertTrue(user.isPresent());
        Assertions.assertEquals("Test", user.get().getFirstName());
        Assertions.assertEquals("User", user.get().getLastName());
        Assertions.assertEquals("test.user@example.com", user.get().getEmail());
    }

    @Test
    void shouldReturnEmptyWhenPhoneNumberDoesNotExist() {
        Optional<User> user = userDao.findByPhoneNumber("+7700");

        Assertions.assertTrue(user.isEmpty());
    }

    @Test
    void shouldFindUserById() {
        Optional<User> user = userDao.findById(1L);

        Assertions.assertTrue(user.isPresent());
        Assertions.assertEquals("Test", user.get().getFirstName());
        Assertions.assertEquals("User", user.get().getLastName());
        Assertions.assertEquals("test.user@example.com", user.get().getEmail());
        Assertions.assertEquals("+77000000001", user.get().getPhoneNumber());
    }

    @Test
    void shouldReturnEmptyWhenUserIdDoesNotExist() {
        Optional<User> user = userDao.findById(1000L);

        Assertions.assertTrue(user.isEmpty());
    }

    @Test
    void shouldFindUserByRoleName() {
        List<User> users = userDao.findByRoleName(RoleName.USER);

        Assertions.assertFalse(users.isEmpty());
        Assertions.assertTrue(
                users.stream().anyMatch(user -> user.getEmail().equals("test.user@example.com"))
        );
    }

    @Test
    void shouldBlockAndUnblockUserById() {
        Long id = userDao.findByEmail("test.user@example.com")
                .orElseThrow()
                .getId();

        userDao.blockById(id);
        Assertions.assertTrue(userDao.findById(id).orElseThrow().isBlocked());

        userDao.unblockById(id);
        Assertions.assertFalse(userDao.findById(id).orElseThrow().isBlocked());
    }

    @Test
    void shouldFindAllUsers() {
        List<User> users = userDao.findAll();

        Assertions.assertFalse(users.isEmpty());
        Assertions.assertTrue(
                users.stream().anyMatch(user -> user.getEmail().equals("test.user@example.com"))
        );
    }
}
