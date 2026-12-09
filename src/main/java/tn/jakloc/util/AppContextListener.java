package tn.jakloc.util;

import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;
import tn.jakloc.dao.Database;
import tn.jakloc.dao.InMemoryBookingRepository;
import tn.jakloc.dao.InMemoryFavoriteRepository;
import tn.jakloc.dao.InMemoryUserRepository;
import tn.jakloc.dao.InMemoryVehicleRepository;
import tn.jakloc.dao.JdbcBookingRepository;
import tn.jakloc.dao.JdbcFavoriteRepository;
import tn.jakloc.dao.JdbcUserRepository;
import tn.jakloc.dao.JdbcVehicleRepository;
import tn.jakloc.dao.JpaBookingRepository;
import tn.jakloc.dao.JpaFavoriteRepository;
import tn.jakloc.dao.JpaUserRepository;
import tn.jakloc.dao.JpaUtil;
import tn.jakloc.dao.JpaVehicleRepository;
import tn.jakloc.dao.VehicleSeeder;
import tn.jakloc.dao.interfaces.BookingRepository;
import tn.jakloc.dao.interfaces.FavoriteRepository;
import tn.jakloc.dao.interfaces.UserRepository;
import tn.jakloc.dao.interfaces.VehicleRepository;
import tn.jakloc.exception.DuplicateEmailException;
import tn.jakloc.model.Role;
import tn.jakloc.model.User;
import tn.jakloc.service.AuthService;
import tn.jakloc.service.BookingService;
import tn.jakloc.service.FavoriteService;
import tn.jakloc.service.VehicleService;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;

/**
 * Application startup wiring.
 *
 * <p>One repository and one service per module are created for the whole
 * application and stored in the ServletContext. Servlets read them from there
 * instead of creating their own instances, so the in-memory data survives
 * between requests.</p>
 *
 * <p>When JDBC repositories are added later, only this class needs to change:
 * replace the in-memory implementations with the JDBC ones.</p>
 */
@WebListener
public class AppContextListener implements ServletContextListener {

    @Override
    public void contextInitialized(ServletContextEvent event) {
        Database.configure(event.getServletContext());

        UserRepository userRepository;
        VehicleRepository vehicleRepository;
        boolean persistent = true;
        boolean jpaActive = false;

        try {
            ensureUserAvatarColumn();
            if (JpaUtil.init()) {
                userRepository = new JpaUserRepository();
                vehicleRepository = new JpaVehicleRepository();
                jpaActive = true;
            } else {
                userRepository = new JdbcUserRepository();
                vehicleRepository = new JdbcVehicleRepository();
            }
            // Touch both tables so a missing database or schema triggers the fallback.
            userRepository.findAll();
            vehicleRepository.findAll();
        } catch (RuntimeException ex) {
            JpaUtil.close();
            jpaActive = false;
            Throwable cause = ex.getCause() != null ? ex.getCause() : ex;
            event.getServletContext().log(
                    "MySQL is not available, JakLoc will use in-memory storage for this run. "
                    + "Root cause: " + cause.getClass().getName() + ": " + cause.getMessage());
            userRepository = new InMemoryUserRepository();
            vehicleRepository = new InMemoryVehicleRepository();
            persistent = false;
        }

        AuthService authService = new AuthService(userRepository);
        VehicleService vehicleService = new VehicleService(vehicleRepository);

        BookingRepository bookingRepository;
        if (persistent) {
            try {
                bookingRepository = jpaActive ? new JpaBookingRepository() : new JdbcBookingRepository();
                // Touch the bookings table so a missing schema is reported clearly.
                bookingRepository.findByUserId(0L);
            } catch (RuntimeException ex) {
                event.getServletContext().log(
                        "The bookings table is not available, bookings will use in-memory storage. "
                        + "Run database/jakloc.sql to create it. Cause: " + ex.getMessage());
                bookingRepository = new InMemoryBookingRepository();
            }
        } else {
            bookingRepository = new InMemoryBookingRepository();
        }

        BookingService bookingService = new BookingService(
                bookingRepository, vehicleRepository, userRepository);

        FavoriteRepository favoriteRepository;
        if (persistent) {
            try {
                favoriteRepository = jpaActive ? new JpaFavoriteRepository() : new JdbcFavoriteRepository();
                // Touch the favorites table so a missing schema is reported clearly.
                favoriteRepository.findByUserId(0L);
            } catch (RuntimeException ex) {
                event.getServletContext().log(
                        "The favorites table is not available, favorites will use in-memory "
                        + "storage. Run database/jakloc.sql to create it. Cause: " + ex.getMessage());
                favoriteRepository = new InMemoryFavoriteRepository();
            }
        } else {
            favoriteRepository = new InMemoryFavoriteRepository();
        }

        FavoriteService favoriteService = new FavoriteService(favoriteRepository, vehicleRepository);

        seedDemoAccounts(userRepository);
        VehicleSeeder.seed(vehicleRepository);

        event.getServletContext().setAttribute(AppConstants.USER_REPOSITORY, userRepository);
        event.getServletContext().setAttribute(AppConstants.AUTH_SERVICE, authService);
        event.getServletContext().setAttribute(AppConstants.VEHICLE_REPOSITORY, vehicleRepository);
        event.getServletContext().setAttribute(AppConstants.VEHICLE_SERVICE, vehicleService);
        event.getServletContext().setAttribute(AppConstants.BOOKING_REPOSITORY, bookingRepository);
        event.getServletContext().setAttribute(AppConstants.BOOKING_SERVICE, bookingService);
        event.getServletContext().setAttribute(AppConstants.FAVORITE_REPOSITORY, favoriteRepository);
        event.getServletContext().setAttribute(AppConstants.FAVORITE_SERVICE, favoriteService);
        event.getServletContext().log(jpaActive
                ? "JakLoc started: JPA (MySQL) persistence is active."
                : persistent
                        ? "JakLoc started: JDBC (MySQL) persistence is active."
                        : "JakLoc started: in-memory storage is active.");
    }

    @Override
    public void contextDestroyed(ServletContextEvent event) {
        JpaUtil.close();
    }

    private void ensureUserAvatarColumn() {
        String checkSql = "SELECT 1 FROM information_schema.COLUMNS "
                + "WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'users' AND COLUMN_NAME = 'avatar'";
        String alterSql = "ALTER TABLE users ADD COLUMN avatar VARCHAR(100) NULL AFTER full_name";
        try (Connection connection = Database.getConnection();
                PreparedStatement check = connection.prepareStatement(checkSql);
                ResultSet rs = check.executeQuery()) {
            if (!rs.next()) {
                try (Statement alter = connection.createStatement()) {
                    alter.executeUpdate(alterSql);
                }
            }
        } catch (SQLException ex) {
            throw new IllegalStateException("Could not verify users.avatar column.", ex);
        }
    }

    /**
     * Creates the demo ADMIN and CLIENT accounts when they are missing so both
     * areas can be demonstrated. Credentials are documented in README.
     */
    private void seedDemoAccounts(UserRepository userRepository) {
        seedUser(userRepository, AppConstants.DEMO_ADMIN_EMAIL,
                AppConstants.DEMO_ADMIN_PASSWORD, "JakLoc Administrator",
                "+216 000 000 000", Role.ADMIN);
        seedUser(userRepository, AppConstants.DEMO_CLIENT_EMAIL,
                AppConstants.DEMO_CLIENT_PASSWORD, "Demo Client",
                "+216 200 000 000", Role.CLIENT);
    }

    private void seedUser(UserRepository userRepository, String email, String rawPassword,
            String fullName, String phone, Role role) {
        if (userRepository.existsByEmail(email)) {
            return;
        }

        User user = new User();
        user.setFullName(fullName);
        user.setEmail(email);
        user.setPhone(phone);
        user.setPasswordHash(PasswordUtil.hash(rawPassword));
        user.setRole(role);
        user.setCreatedAt(LocalDateTime.now());

        try {
            userRepository.save(user);
        } catch (DuplicateEmailException ex) {
            // Cannot happen at startup, but never let it break deployment.
            throw new IllegalStateException("Could not seed the demo account " + email + ".", ex);
        }
    }
}