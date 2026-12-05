package tn.jakloc.util;

import java.util.Set;

/**
 * Central place for attribute names and route paths shared by servlets,
 * filters and JSP pages. Using constants avoids typos such as
 * "authUser" versus "authenticatedUser".
 */
public final class AppConstants {

    /** ServletContext attribute that holds the single AuthService instance. */
    public static final String AUTH_SERVICE = "authService";

    /** ServletContext attribute that holds the shared UserRepository. */
    public static final String USER_REPOSITORY = "userRepository";

    /** ServletContext attribute that holds the shared VehicleService. */
    public static final String VEHICLE_SERVICE = "vehicleService";

    /** ServletContext attribute that holds the shared VehicleRepository. */
    public static final String VEHICLE_REPOSITORY = "vehicleRepository";

    /** ServletContext attribute that holds the shared BookingService. */
    public static final String BOOKING_SERVICE = "bookingService";

    /** ServletContext attribute that holds the shared BookingRepository. */
    public static final String BOOKING_REPOSITORY = "bookingRepository";

    /** ServletContext attribute that holds the shared FavoriteService. */
    public static final String FAVORITE_SERVICE = "favoriteService";

    /** ServletContext attribute that holds the shared FavoriteRepository. */
    public static final String FAVORITE_REPOSITORY = "favoriteRepository";

    /** Session attribute that holds the authenticated {@code User}. */
    public static final String SESSION_USER = "authenticatedUser";

    /** Session attribute that holds the authenticated user's {@code Role}. */
    public static final String SESSION_ROLE = "userRole";

    public static final String LOGIN_PATH = "/login";
    public static final String REGISTER_PATH = "/register";
    public static final String LOGOUT_PATH = "/logout";
    public static final String CLIENT_DASHBOARD_PATH = "/client/dashboard";
    public static final String CLIENT_VEHICLES_PATH = "/client/vehicles";
    public static final String CLIENT_VEHICLE_DETAILS_PATTERN = CLIENT_VEHICLES_PATH + "/*";
    public static final String CLIENT_BOOKINGS_PATH = "/client/bookings";
    public static final String CLIENT_FAVORITES_PATH = "/client/favorites";
    public static final String CLIENT_PROFILE_PATH = "/client/profile";
    public static final String ADMIN_DASHBOARD_PATH = "/admin/dashboard";
    public static final String ADMIN_RESERVATION_ACTION_PATH = "/admin/reservations/action";
    public static final String CLIENT_BOOKING_PATH = "/client/booking";

    /** ServletContext attribute that holds the shared ReservationService. */
    public static final String RESERVATION_SERVICE = "reservationService";
    public static final String RESERVATION_REPOSITORY = "reservationRepository";

    /** Demo account created at application startup. Documented in README.md. */
    public static final String DEMO_ADMIN_EMAIL = "admin@jakloc.tn";
    public static final String DEMO_ADMIN_PASSWORD = "Admin@123";

    /** Demo client account created at application startup. Documented in README.md. */
    public static final String DEMO_CLIENT_EMAIL = "client@jakloc.tn";
    public static final String DEMO_CLIENT_PASSWORD = "Client@123";
    //Define upload constraints and directory paths
    public static final String AVATAR_UPLOAD_DIR = "uploads/avatars";
    public static final long MAX_AVATAR_BYTES = 2 * 1024 * 1024; // 2 MB
    public static final Set<String> ALLOWED_AVATAR_TYPES = Set.of("image/jpeg", "image/png", "image/webp");
    
    private AppConstants() {
        // Utility class: do not instantiate.
    }
}
