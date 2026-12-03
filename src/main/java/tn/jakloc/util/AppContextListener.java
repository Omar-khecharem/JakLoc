package tn.jakloc.util;

import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;
import tn.jakloc.dao.Database;
import tn.jakloc.dao.InMemoryFavoriteRepository;
import tn.jakloc.dao.InMemoryUserRepository;
import tn.jakloc.dao.InMemoryVehicleRepository;
import tn.jakloc.dao.JdbcFavoriteRepository;
import tn.jakloc.dao.JdbcReservationRepository;
import tn.jakloc.dao.JdbcUserRepository;
import tn.jakloc.dao.JdbcVehicleRepository;
import tn.jakloc.dao.VehicleSeeder;
import tn.jakloc.dao.interfaces.FavoriteRepository;
import tn.jakloc.dao.interfaces.ReservationRepository;
import tn.jakloc.dao.interfaces.UserRepository;
import tn.jakloc.dao.interfaces.VehicleRepository;
import tn.jakloc.exception.DuplicateEmailException;
import tn.jakloc.model.Role;
import tn.jakloc.model.User;
import tn.jakloc.service.AuthService;
import tn.jakloc.service.FavoriteService;
import tn.jakloc.service.ReservationService;
import tn.jakloc.service.VehicleService;

import java.time.LocalDateTime;

@WebListener
public class AppContextListener implements ServletContextListener {

    @Override
    public void contextInitialized(ServletContextEvent event) {
        Database.configure(event.getServletContext());

        UserRepository userRepository;
        VehicleRepository vehicleRepository;
        boolean persistent = true;

        try {
            userRepository = new JdbcUserRepository();
            vehicleRepository = new JdbcVehicleRepository();
            userRepository.findAll();
            vehicleRepository.findAll();
        } catch (RuntimeException ex) {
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

        ReservationService reservationService = null;
        if (persistent) {
            try {
                ReservationRepository reservationRepository = new JdbcReservationRepository();
                reservationRepository.findAll();
                reservationService = new ReservationService(reservationRepository, vehicleRepository);
            } catch (RuntimeException ex) {
                event.getServletContext().log(
                        "The reservations table is not available. "
                        + "Run database/jakloc.sql to create it. Cause: " + ex.getMessage());
            }
        }

        FavoriteRepository favoriteRepository;
        if (persistent) {
            try {
                favoriteRepository = new JdbcFavoriteRepository();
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
        event.getServletContext().setAttribute(AppConstants.FAVORITE_REPOSITORY, favoriteRepository);
        event.getServletContext().setAttribute(AppConstants.FAVORITE_SERVICE, favoriteService);
        if (reservationService != null) {
            event.getServletContext().setAttribute(AppConstants.RESERVATION_SERVICE, reservationService);
        }
        event.getServletContext().log(persistent
                ? "JakLoc started: MySQL persistence is active."
                : "JakLoc started: in-memory storage is active.");
    }

    @Override
    public void contextDestroyed(ServletContextEvent event) {
        // Nothing to release: connections are opened per operation.
    }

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
        if (userRepository.existsByEmail(email)) return;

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
            throw new IllegalStateException("Could not seed the demo account " + email + ".", ex);
        }
    }
}
