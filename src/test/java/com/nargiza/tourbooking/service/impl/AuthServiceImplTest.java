package com.nargiza.tourbooking.service.impl;

import com.nargiza.tourbooking.dao.RoleDao;
import com.nargiza.tourbooking.dao.UserDao;
import com.nargiza.tourbooking.dto.LoginRequest;
import com.nargiza.tourbooking.dto.RegisterRequest;
import com.nargiza.tourbooking.exception.NotFoundException;
import com.nargiza.tourbooking.exception.ValidationException;
import com.nargiza.tourbooking.model.Role;
import com.nargiza.tourbooking.model.User;
import com.nargiza.tourbooking.model.enums.RoleName;
import com.nargiza.tourbooking.security.PasswordEncoder;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import java.util.Optional;

public class AuthServiceImplTest {
    private static final long ROLE_ID = 1L;
    private static final long USER_ID = 10L;
    private static final String FIRST_NAME = "Nargiza";
    private static final String LAST_NAME = "Test";
    private static final String EMAIL = "nargiza@test.com";
    private static final String PHONE = "+77773331010";
    private static final String RAW_PASSWORD = "Password123!";
    private static final String HASHED_PASSWORD = "hashed";

    private UserDao userDao;
    private RoleDao roleDao;
    private PasswordEncoder passwordEncoder;
    private AuthServiceImpl authService;

    private Role userRole;
    private User testUser;

    @BeforeEach
    void setUp() {
        // Use mocks so the test focuses only on AuthServiceImpl logic.
        this.userDao = Mockito.mock(UserDao.class);
        this.roleDao = Mockito.mock(RoleDao.class);
        this.passwordEncoder = Mockito.mock(PasswordEncoder.class);
        this.authService = new AuthServiceImpl(userDao, roleDao, passwordEncoder);

        this.userRole = new Role(ROLE_ID, RoleName.USER);
        this.testUser = new User(USER_ID, FIRST_NAME, LAST_NAME, EMAIL, HASHED_PASSWORD, false, PHONE, userRole);
    }

    private RegisterRequest createValidRegisterRequest() {
        RegisterRequest request = new RegisterRequest();
        request.setFirstName(FIRST_NAME);
        request.setLastName(LAST_NAME);
        request.setEmail(EMAIL);
        request.setPhoneNumber(PHONE);
        request.setPassword(RAW_PASSWORD);
        request.setRoleName(null);

        return request;
    }

    private LoginRequest createValidLoginRequest() {
        LoginRequest request = new LoginRequest();
        request.setEmail(EMAIL);
        request.setPassword(RAW_PASSWORD);

        return request;
    }

    @Test
    void registerShouldCreateUserWithDefaultUserRole() {
        // Arrange: create request.
        RegisterRequest request = createValidRegisterRequest();

        // Arrange: mock DAO behavior.
        Mockito.when(userDao.findByEmail(EMAIL)).thenReturn(Optional.empty());
        Mockito.when(userDao.findByPhoneNumber(PHONE)).thenReturn(Optional.empty());
        Mockito.when(roleDao.findByName(RoleName.USER)).thenReturn(Optional.of(userRole));
        Mockito.when(passwordEncoder.encode(RAW_PASSWORD)).thenReturn(HASHED_PASSWORD);
        Mockito.when(userDao.save(Mockito.any(User.class))).thenReturn(testUser);

        // Act: register the user.
        User result = authService.register(request);

        // Assert: the returned user has the expected values.
        Assertions.assertEquals(USER_ID, result.getId());
        Assertions.assertEquals(EMAIL, result.getEmail());
        Assertions.assertEquals(RoleName.USER, result.getRole().getName());

        // Verify: the service built the correct User before saving it.
        // Capture the User object created inside register() using ArgumentCaptor.
        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        Mockito.verify(userDao).save(userCaptor.capture());
        User savedUser = userCaptor.getValue();

        // Assert: the captured User contains the expected values.
        Assertions.assertEquals(FIRST_NAME, savedUser.getFirstName());
        Assertions.assertEquals(HASHED_PASSWORD, savedUser.getPasswordHash());
        Assertions.assertFalse(savedUser.isBlocked());
        Assertions.assertEquals(RoleName.USER, savedUser.getRole().getName());
    }

    @Test
    void registerShouldThrowExceptionWhenEmailAlreadyExists() {
        // Arrange: create request.
        RegisterRequest request = createValidRegisterRequest();

        // Arrange: mock DAO behavior.
        Mockito.when(userDao.findByEmail(EMAIL)).thenReturn(Optional.of(testUser));

        // Act: attempt to register the user.
        ValidationException exception = Assertions.assertThrows(ValidationException.class,
                () -> authService.register(request));

        // Assert: the service reports the duplicate email.
        Assertions.assertEquals("User with such email already exists", exception.getMessage());

        // Verify: registration stops immediately when a duplicate email is detected.
        Mockito.verify(userDao).findByEmail(EMAIL);
        Mockito.verify(userDao, Mockito.never()).findByPhoneNumber(Mockito.anyString());
        Mockito.verify(roleDao, Mockito.never()).findByName(Mockito.any(RoleName.class));
        Mockito.verify(passwordEncoder, Mockito.never()).encode(Mockito.anyString());
        Mockito.verify(userDao, Mockito.never()).save(Mockito.any(User.class));
    }

    @Test
    void registerShouldThrowExceptionWhenPhoneNumberAlreadyExists() {
        // Arrange: create request.
        RegisterRequest request = createValidRegisterRequest();

        // Arrange: mock DAO behavior.
        Mockito.when(userDao.findByEmail(EMAIL)).thenReturn(Optional.empty());
        Mockito.when(userDao.findByPhoneNumber(PHONE)).thenReturn(Optional.of(testUser));

        // Act: attempt to register the user.
        ValidationException exception = Assertions.assertThrows(ValidationException.class,
                () -> authService.register(request));

        // Assert: the service reports the duplicate phone number.
        Assertions.assertEquals("User with such phone number already exists", exception.getMessage());

        // Verify: registration stops immediately when a duplicate phone number is detected.
        Mockito.verify(userDao).findByEmail(EMAIL);
        Mockito.verify(userDao).findByPhoneNumber(PHONE);
        Mockito.verify(roleDao, Mockito.never()).findByName(Mockito.any(RoleName.class));
        Mockito.verify(passwordEncoder, Mockito.never()).encode(Mockito.anyString());
        Mockito.verify(userDao, Mockito.never()).save(Mockito.any(User.class));
    }

    @Test
    void registerShouldIgnoreSubmittedRoleAndCreateUserRole() {
        // Arrange: a public request tries to submit ADMIN, but public registration must still create USER.
        RegisterRequest request = createValidRegisterRequest();
        request.setRoleName(RoleName.ADMIN);

        // Arrange: mock the regular USER role and persistence.
        Mockito.when(userDao.findByEmail(EMAIL)).thenReturn(Optional.empty());
        Mockito.when(userDao.findByPhoneNumber(PHONE)).thenReturn(Optional.empty());
        Mockito.when(roleDao.findByName(RoleName.USER)).thenReturn(Optional.of(userRole));
        Mockito.when(passwordEncoder.encode(RAW_PASSWORD)).thenReturn(HASHED_PASSWORD);
        Mockito.when(userDao.save(Mockito.any(User.class))).thenReturn(testUser);

        // Act: register the user.
        User result = authService.register(request);

        // Assert: the created account has the safe default role.
        Assertions.assertEquals(RoleName.USER, result.getRole().getName());

        // Verify: ADMIN was never looked up or assigned.
        Mockito.verify(userDao).findByEmail(EMAIL);
        Mockito.verify(userDao).findByPhoneNumber(PHONE);
        Mockito.verify(roleDao).findByName(RoleName.USER);
        Mockito.verify(roleDao, Mockito.never()).findByName(RoleName.ADMIN);
        Mockito.verify(passwordEncoder).encode(RAW_PASSWORD);
        Mockito.verify(userDao).save(Mockito.any(User.class));
    }

    @Test
    void registerShouldThrowExceptionWhenRoleNotFound() {
        // Arrange: create request.
        RegisterRequest request = createValidRegisterRequest();

        // Arrange: mock DAO behavior, including a missing default role.
        Mockito.when(userDao.findByEmail(EMAIL)).thenReturn(Optional.empty());
        Mockito.when(userDao.findByPhoneNumber(PHONE)).thenReturn(Optional.empty());
        Mockito.when(roleDao.findByName(RoleName.USER)).thenReturn(Optional.empty());

        // Act: attempt to register the user.
        NotFoundException exception = Assertions.assertThrows(NotFoundException.class,
                () -> authService.register(request));

        // Assert: the service reports the missing role.
        Assertions.assertEquals("Role not found", exception.getMessage());

        // Verify: registration stops before password encoding and saving.
        Mockito.verify(userDao).findByEmail(EMAIL);
        Mockito.verify(userDao).findByPhoneNumber(PHONE);
        Mockito.verify(roleDao).findByName(RoleName.USER);
        Mockito.verify(passwordEncoder, Mockito.never()).encode(Mockito.anyString());
        Mockito.verify(userDao, Mockito.never()).save(Mockito.any(User.class));
    }

    @Test
    void loginShouldReturnExistingUser() {
        // Arrange: create request.
        LoginRequest request = createValidLoginRequest();

        // Arrange: mock DAO behavior.
        Mockito.when(userDao.findByEmail(EMAIL)).thenReturn(Optional.of(testUser));
        Mockito.when(passwordEncoder.matches(RAW_PASSWORD, HASHED_PASSWORD)).thenReturn(true);

        // Act: log in.
        User result = authService.login(request);

        // Assert: the returned user has the expected values.
        Assertions.assertEquals(testUser, result);
        Assertions.assertEquals(EMAIL, result.getEmail());
        Assertions.assertFalse(result.isBlocked());

        // Verify: dependencies received the expected values.
        Mockito.verify(userDao).findByEmail(EMAIL);
        Mockito.verify(passwordEncoder).matches(RAW_PASSWORD, HASHED_PASSWORD);
    }

    @Test
    void loginShouldThrowExceptionWhenUserDoesNotExist() {
        // Arrange: create request.
        LoginRequest request = createValidLoginRequest();

        // Arrange: mock a missing user.
        Mockito.when(userDao.findByEmail(EMAIL)).thenReturn(Optional.empty());

        // Act: attempt to log in.
        ValidationException exception = Assertions.assertThrows(ValidationException.class,
                () -> authService.login(request));

        // Assert: the service reports the missing user.
        Assertions.assertEquals("User does not exist", exception.getMessage());

        // Verify: login stops before checking the password.
        Mockito.verify(userDao).findByEmail(EMAIL);
        Mockito.verify(passwordEncoder, Mockito.never()).matches(Mockito.anyString(), Mockito.anyString());
    }

    @Test
    void loginShouldThrowExceptionWhenUserIsBlocked() {
        // Arrange: create a blocked user and login request.
        LoginRequest request = createValidLoginRequest();
        testUser.setBlocked(true);

        // Arrange: mock DAO behavior.
        Mockito.when(userDao.findByEmail(EMAIL)).thenReturn(Optional.of(testUser));

        // Act: attempt to log in.
        ValidationException exception = Assertions.assertThrows(ValidationException.class,
                () -> authService.login(request));

        // Assert: the service reports the blocked user.
        Assertions.assertEquals("User is blocked", exception.getMessage());

        // Verify: login stops before checking the password.
        Mockito.verify(userDao).findByEmail(EMAIL);
        Mockito.verify(passwordEncoder, Mockito.never()).matches(Mockito.anyString(), Mockito.anyString());
    }

    @Test
    void loginShouldThrowExceptionWhenPasswordIsIncorrect() {
        // Arrange: create request.
        LoginRequest request = createValidLoginRequest();

        // Arrange: mock an existing user with a non-matching password.
        Mockito.when(userDao.findByEmail(EMAIL)).thenReturn(Optional.of(testUser));
        Mockito.when(passwordEncoder.matches(RAW_PASSWORD, HASHED_PASSWORD)).thenReturn(false);

        // Act: attempt to log in.
        ValidationException exception = Assertions.assertThrows(ValidationException.class,
                () -> authService.login(request));

        // Assert: the service rejects the incorrect password.
        Assertions.assertEquals("Incorrect password", exception.getMessage());

        // Verify: dependencies received the expected values.
        Mockito.verify(userDao).findByEmail(EMAIL);
        Mockito.verify(passwordEncoder).matches(RAW_PASSWORD, HASHED_PASSWORD);
    }

}
