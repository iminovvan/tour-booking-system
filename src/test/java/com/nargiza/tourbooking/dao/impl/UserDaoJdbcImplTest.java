package com.nargiza.tourbooking.dao.impl;

import com.nargiza.tourbooking.config.DatabaseProperties;
import com.nargiza.tourbooking.dao.UserDao;
import com.nargiza.tourbooking.db.ConnectionFactory;
import com.nargiza.tourbooking.db.ConnectionPool;
import com.nargiza.tourbooking.dto.PageResult;
import com.nargiza.tourbooking.exception.DaoException;
import com.nargiza.tourbooking.model.Role;
import com.nargiza.tourbooking.model.User;
import com.nargiza.tourbooking.model.enums.RoleName;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

class UserDaoJdbcImplTest {
    private static final int PAGE_SIZE = 6;
    private static final String TEST_PASSWORD_HASH = "test-password-hash";

    private ConnectionPool connectionPool;
    private UserDao userDao;
    private final List<Long> createdUserIds = new ArrayList<>();
    private Role userRole;

    @BeforeEach
    void setUp() {
        connectionPool = new ConnectionPool(new ConnectionFactory(), DatabaseProperties.load());
        userDao = new UserDaoJdbcImpl(connectionPool);
        userRole = new Role(findUserRoleId(), RoleName.USER);
    }

    @AfterEach
    void tearDown() {
        if (connectionPool == null) {
            return;
        }

        for (Long userId : createdUserIds) {
            try {
                userDao.deleteById(userId);
            } catch (DaoException ignored) {
                // A test may already delete its own user as the behavior being verified.
            }
        }
        connectionPool.close();
    }

    @Test
    void saveShouldStoreUserAndReturnGeneratedId() {
        User savedUser = saveTestUser();

        Assertions.assertNotNull(savedUser.getId());
        Assertions.assertEquals("Test", savedUser.getFirstName());
        Assertions.assertEquals("User", savedUser.getLastName());
        Assertions.assertTrue(savedUser.getEmail().startsWith("user-dao-test-"));
        Assertions.assertEquals(TEST_PASSWORD_HASH, savedUser.getPasswordHash());
        Assertions.assertFalse(savedUser.isBlocked());
        Assertions.assertEquals(RoleName.USER, savedUser.getRole().getName());
    }

    @Test
    void findByIdShouldReturnCompleteUser() {
        User savedUser = saveTestUser();

        User foundUser = userDao.findById(savedUser.getId()).orElseThrow();

        assertSameUser(savedUser, foundUser);
    }

    @Test
    void findByIdShouldReturnEmptyWhenUserDoesNotExist() {
        Assertions.assertTrue(userDao.findById(Long.MAX_VALUE).isEmpty());
    }

    @Test
    void findByEmailShouldReturnUserAndMissingEmailShouldReturnEmpty() {
        User savedUser = saveTestUser();

        User foundUser = userDao.findByEmail(savedUser.getEmail()).orElseThrow();

        assertSameUser(savedUser, foundUser);
        Assertions.assertTrue(userDao.findByEmail("missing-user@example.com").isEmpty());
    }

    @Test
    void findByPhoneNumberShouldReturnUserAndMissingPhoneShouldReturnEmpty() {
        User savedUser = saveTestUser();

        User foundUser = userDao.findByPhoneNumber(savedUser.getPhoneNumber()).orElseThrow();

        assertSameUser(savedUser, foundUser);
        Assertions.assertTrue(userDao.findByPhoneNumber("+79999999999").isEmpty());
    }

    @Test
    void findAllAndFindByRoleNameShouldContainSavedUser() {
        User savedUser = saveTestUser();

        List<User> allUsers = userDao.findAll();
        List<User> usersWithUserRole = userDao.findByRoleName(RoleName.USER);

        Assertions.assertTrue(allUsers.stream().anyMatch(user -> user.getId().equals(savedUser.getId())));
        Assertions.assertTrue(usersWithUserRole.stream().anyMatch(user -> user.getId().equals(savedUser.getId())));
        Assertions.assertTrue(usersWithUserRole.stream().allMatch(user -> user.getRole().getName() == RoleName.USER));
    }

    @Test
    void findPageShouldReturnRequestedPageOfUsers() {
        for (int index = 0; index < PAGE_SIZE + 1; index++) {
            saveTestUser();
        }

        PageResult<User> firstPage = userDao.findPage(0, PAGE_SIZE);
        PageResult<User> secondPage = userDao.findPage(1, PAGE_SIZE);

        Assertions.assertEquals(0, firstPage.getPage());
        Assertions.assertTrue(firstPage.getContent().size() <= PAGE_SIZE);
        Assertions.assertTrue(firstPage.getTotalPages() >= 2);
        Assertions.assertTrue(secondPage.getContent().size() >= 1);
        Assertions.assertTrue(secondPage.getContent().size() <= PAGE_SIZE);
    }

    @Test
    void updateShouldStoreChangedUserValues() {
        User savedUser = saveTestUser();
        savedUser.setFirstName("Updated");
        savedUser.setLastName("Person");
        savedUser.setEmail(uniqueEmail());
        savedUser.setPhoneNumber(uniquePhoneNumber());
        savedUser.setPasswordHash("updated-password-hash");
        savedUser.setBlocked(true);

        User updatedUser = userDao.update(savedUser);

        Assertions.assertEquals("Updated", updatedUser.getFirstName());
        Assertions.assertEquals("Person", updatedUser.getLastName());
        Assertions.assertEquals(savedUser.getEmail(), updatedUser.getEmail());
        Assertions.assertEquals(savedUser.getPhoneNumber(), updatedUser.getPhoneNumber());
        Assertions.assertEquals("updated-password-hash", updatedUser.getPasswordHash());
        Assertions.assertTrue(updatedUser.isBlocked());
        Assertions.assertEquals(RoleName.USER, updatedUser.getRole().getName());
    }

    @Test
    void blockAndUnblockShouldChangeOnlyBlockStatus() {
        User savedUser = saveTestUser();

        userDao.blockById(savedUser.getId());
        Assertions.assertTrue(userDao.findById(savedUser.getId()).orElseThrow().isBlocked());

        userDao.unblockById(savedUser.getId());
        Assertions.assertFalse(userDao.findById(savedUser.getId()).orElseThrow().isBlocked());
    }

    @Test
    void deleteByIdShouldRemoveUser() {
        User savedUser = saveTestUser();

        userDao.deleteById(savedUser.getId());
        createdUserIds.remove(savedUser.getId());

        Assertions.assertTrue(userDao.findById(savedUser.getId()).isEmpty());
    }

    @Test
    void mutatingMethodsShouldThrowWhenUserDoesNotExist() {
        Assertions.assertThrows(DaoException.class, () -> userDao.blockById(Long.MAX_VALUE));
        Assertions.assertThrows(DaoException.class, () -> userDao.unblockById(Long.MAX_VALUE));
        Assertions.assertThrows(DaoException.class, () -> userDao.deleteById(Long.MAX_VALUE));
    }

    private User saveTestUser() {
        User user = new User();
        user.setFirstName("Test");
        user.setLastName("User");
        user.setEmail(uniqueEmail());
        user.setPasswordHash(TEST_PASSWORD_HASH);
        user.setPhoneNumber(uniquePhoneNumber());
        user.setBlocked(false);
        user.setRole(userRole);

        User savedUser = userDao.save(user);
        createdUserIds.add(savedUser.getId());
        return savedUser;
    }

    private String uniqueEmail() {
        return "user-dao-test-" + UUID.randomUUID() + "@example.com";
    }

    private String uniquePhoneNumber() {
        long digits = Math.floorMod(UUID.randomUUID().getLeastSignificantBits(), 10_000_000_000L);
        return "+7" + String.format("%010d", digits);
    }

    private Long findUserRoleId() {
        Connection connection = connectionPool.getConnection();
        try (PreparedStatement statement = connection.prepareStatement("SELECT id FROM roles WHERE name = 'USER'");
                ResultSet resultSet = statement.executeQuery()) {
            if (!resultSet.next()) {
                throw new IllegalStateException("USER role was not found for the DAO integration test.");
            }
            return resultSet.getLong(1);
        } catch (SQLException exception) {
            throw new IllegalStateException("Failed to prepare UserDaoJdbcImpl integration test data.", exception);
        } finally {
            connectionPool.releaseConnection(connection);
        }
    }

    private void assertSameUser(User expected, User actual) {
        Assertions.assertEquals(expected.getId(), actual.getId());
        Assertions.assertEquals(expected.getFirstName(), actual.getFirstName());
        Assertions.assertEquals(expected.getLastName(), actual.getLastName());
        Assertions.assertEquals(expected.getEmail(), actual.getEmail());
        Assertions.assertEquals(expected.getPasswordHash(), actual.getPasswordHash());
        Assertions.assertEquals(expected.getPhoneNumber(), actual.getPhoneNumber());
        Assertions.assertEquals(expected.isBlocked(), actual.isBlocked());
        Assertions.assertEquals(expected.getRole().getId(), actual.getRole().getId());
        Assertions.assertEquals(expected.getRole().getName(), actual.getRole().getName());
    }
}
