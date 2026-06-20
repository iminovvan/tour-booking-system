package com.nargiza.tourbooking.config;

import com.nargiza.tourbooking.dao.BookingDao;
import com.nargiza.tourbooking.dao.BookingStatusDao;
import com.nargiza.tourbooking.dao.FavoriteDao;
import com.nargiza.tourbooking.dao.LocationDao;
import com.nargiza.tourbooking.dao.ReviewDao;
import com.nargiza.tourbooking.dao.RoleDao;
import com.nargiza.tourbooking.dao.TourDao;
import com.nargiza.tourbooking.dao.TourStatusDao;
import com.nargiza.tourbooking.dao.UserDao;
import com.nargiza.tourbooking.dao.impl.BookingDaoJdbcImpl;
import com.nargiza.tourbooking.dao.impl.BookingStatusDaoJdbcImpl;
import com.nargiza.tourbooking.dao.impl.FavoriteDaoJdbcImpl;
import com.nargiza.tourbooking.dao.impl.LocationDaoJdbcImpl;
import com.nargiza.tourbooking.dao.impl.ReviewDaoJdbcImpl;
import com.nargiza.tourbooking.dao.impl.RoleDaoJdbcImpl;
import com.nargiza.tourbooking.dao.impl.TourDaoJdbcImpl;
import com.nargiza.tourbooking.dao.impl.TourStatusDaoJdbcImpl;
import com.nargiza.tourbooking.dao.impl.UserDaoJdbcImpl;
import com.nargiza.tourbooking.db.ConnectionFactory;
import com.nargiza.tourbooking.db.ConnectionPool;
import com.nargiza.tourbooking.security.PasswordEncoder;
import com.nargiza.tourbooking.security.Sha256PasswordEncoder;
import com.nargiza.tourbooking.service.AuthService;
import com.nargiza.tourbooking.service.BookingService;
import com.nargiza.tourbooking.service.FavoriteService;
import com.nargiza.tourbooking.service.ReviewService;
import com.nargiza.tourbooking.service.TourService;
import com.nargiza.tourbooking.service.UserService;
import com.nargiza.tourbooking.service.impl.AuthServiceImpl;
import com.nargiza.tourbooking.service.impl.BookingServiceImpl;
import com.nargiza.tourbooking.service.impl.FavoriteServiceImpl;
import com.nargiza.tourbooking.service.impl.ReviewServiceImpl;
import com.nargiza.tourbooking.service.impl.TourServiceImpl;
import com.nargiza.tourbooking.service.impl.UserServiceImpl;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RootConfig {

    @Bean
    public DatabaseProperties databaseProperties() {
        // Load the database settings from the application.properties.
        return DatabaseProperties.load();
    }

    @Bean
    public ConnectionFactory connectionFactory() {
        // Create connections to the PostgreSQL db.
        return new ConnectionFactory();
    }

    @Bean(destroyMethod = "close") // When this bean is destroyed, call its close() method.
    public ConnectionPool connectionPool(ConnectionFactory connectionFactory,
                                         DatabaseProperties databaseProperties) {
        // Create one shared pool and close its connections when the app stops.
        return new ConnectionPool(connectionFactory, databaseProperties);
    }

    @Bean
    public UserDao userDao(ConnectionPool connectionPool) {
        return new UserDaoJdbcImpl(connectionPool);
    }

    @Bean
    public RoleDao roleDao(ConnectionPool connectionPool) {
        return new RoleDaoJdbcImpl(connectionPool);
    }

    @Bean
    public TourDao tourDao(ConnectionPool connectionPool) {
        return new TourDaoJdbcImpl(connectionPool);
    }

    @Bean
    public TourStatusDao tourStatusDao(ConnectionPool connectionPool) {
        return new TourStatusDaoJdbcImpl(connectionPool);
    }

    @Bean
    public LocationDao locationDao(ConnectionPool connectionPool) {
        return new LocationDaoJdbcImpl(connectionPool);
    }

    @Bean
    public BookingDao bookingDao(ConnectionPool connectionPool) {
        return new BookingDaoJdbcImpl(connectionPool);
    }

    @Bean
    public BookingStatusDao bookingStatusDao(ConnectionPool connectionPool) {
        return new BookingStatusDaoJdbcImpl(connectionPool);
    }

    @Bean
    public FavoriteDao favoriteDao(ConnectionPool connectionPool) {
        return new FavoriteDaoJdbcImpl(connectionPool);
    }

    @Bean
    public ReviewDao reviewDao(ConnectionPool connectionPool) {
        return new ReviewDaoJdbcImpl(connectionPool);
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        // Provide one password encoder for the authentication service.
        return new Sha256PasswordEncoder();
    }

    @Bean
    public AuthService authService(UserDao userDao, RoleDao roleDao, PasswordEncoder passwordEncoder) {
        return new AuthServiceImpl(userDao, roleDao, passwordEncoder);
    }

    @Bean
    public UserService userService(UserDao userDao) {
        return new UserServiceImpl(userDao);
    }

    @Bean
    public TourService tourService(TourDao tourDao, TourStatusDao tourStatusDao) {
        return new TourServiceImpl(tourDao, tourStatusDao);
    }

    @Bean
    public BookingService bookingService(BookingDao bookingDao, BookingStatusDao bookingStatusDao) {
        return new BookingServiceImpl(bookingDao, bookingStatusDao);
    }

    @Bean
    public FavoriteService favoriteService(FavoriteDao favoriteDao, UserDao userDao, TourDao tourDao) {
        return new FavoriteServiceImpl(favoriteDao, userDao, tourDao);
    }

    @Bean
    public ReviewService reviewService(ReviewDao reviewDao) {
        return new ReviewServiceImpl(reviewDao);
    }
}
