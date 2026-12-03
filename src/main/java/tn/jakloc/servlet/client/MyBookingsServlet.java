package tn.jakloc.servlet.client;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import tn.jakloc.exception.BookingException;
import tn.jakloc.model.User;
import tn.jakloc.model.Vehicle;
import tn.jakloc.service.BookingService;
import tn.jakloc.service.VehicleService;
import tn.jakloc.util.AppConstants;
import tn.jakloc.util.SessionUtil;
import tn.jakloc.util.ValidationUtil;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.util.Optional;

/**
 * Client bookings route.
 *
 * <p>{@code GET} lists the signed-in client's bookings and, when a
 * {@code vehicleId} is supplied, shows the booking form for that vehicle.
 * {@code POST} creates a booking request or cancels an existing one, then
 * redirects to keep the page refresh-safe.</p>
 */
@WebServlet(name = "MyBookingsServlet", urlPatterns = AppConstants.CLIENT_BOOKINGS_PATH)
public class MyBookingsServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private static final String VIEW = "/WEB-INF/views/client/bookings/list.jsp";

    private static final String ACTION_CREATE = "create";
    private static final String ACTION_CANCEL = "cancel";

    private BookingService bookingService;
    private VehicleService vehicleService;

    @Override
    public void init() throws ServletException {
        Object bookings = getServletContext().getAttribute(AppConstants.BOOKING_SERVICE);
        Object vehicles = getServletContext().getAttribute(AppConstants.VEHICLE_SERVICE);
        if (!(bookings instanceof BookingService) || !(vehicles instanceof VehicleService)) {
            throw new ServletException("Booking service is not available.");
        }
        bookingService = (BookingService) bookings;
        vehicleService = (VehicleService) vehicles;
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User user = SessionUtil.getUser(request);
        if (user == null) {
            response.sendRedirect(request.getContextPath()
                    + AppConstants.LOGIN_PATH + "?authRequired=1");
            return;
        }

        prepareBookingForm(request);
        forwardToList(request, response, user);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User user = SessionUtil.getUser(request);
        if (user == null) {
            response.sendRedirect(request.getContextPath()
                    + AppConstants.LOGIN_PATH + "?authRequired=1");
            return;
        }

        String action = ValidationUtil.trimToEmpty(request.getParameter("action"));
        if (ACTION_CANCEL.equals(action)) {
            handleCancel(request, response, user);
        } else {
            handleCreate(request, response, user);
        }
    }

    private void handleCreate(HttpServletRequest request, HttpServletResponse response, User user)
            throws ServletException, IOException {
        long vehicleId = parseId(request.getParameter("vehicleId"));
        String pickupValue = ValidationUtil.trimToEmpty(request.getParameter("pickupDate"));
        String returnValue = ValidationUtil.trimToEmpty(request.getParameter("returnDate"));

        LocalDate pickupDate = parseDate(pickupValue);
        LocalDate returnDate = parseDate(returnValue);

        request.setAttribute("pickupDate", pickupValue);
        request.setAttribute("returnDate", returnValue);
        request.setAttribute("today", LocalDate.now().toString());

        Optional<Vehicle> vehicle = vehicleService.findById(vehicleId);
        vehicle.ifPresent(value -> request.setAttribute("bookingVehicle", value));
        if (vehicle.isPresent()) {
            BigDecimal estimate = bookingService.estimateTotal(vehicle.get(), pickupDate, returnDate);
            if (estimate != null) {
                request.setAttribute("estimatedTotal", estimate);
                request.setAttribute("estimatedDays",
                        (int) ChronoUnit.DAYS.between(pickupDate, returnDate));
            }
        }

        if ((!pickupValue.isEmpty() && pickupDate == null)
                || (!returnValue.isEmpty() && returnDate == null)) {
            request.setAttribute("formError",
                    "Enter valid dates using the date pickers.");
            forwardToList(request, response, user);
            return;
        }

        try {
            bookingService.create(user.getId(), vehicleId, pickupDate, returnDate);
            response.sendRedirect(request.getContextPath()
                    + AppConstants.CLIENT_BOOKINGS_PATH + "?created=1");
        } catch (BookingException ex) {
            request.setAttribute("formError", ex.getMessage());
            forwardToList(request, response, user);
        } catch (RuntimeException ex) {
            getServletContext().log("Could not create booking.", ex);
            request.setAttribute("formError",
                    "We could not save your booking. Please try again.");
            forwardToList(request, response, user);
        }
    }

    private void handleCancel(HttpServletRequest request, HttpServletResponse response, User user)
            throws ServletException, IOException {
        long bookingId = parseId(request.getParameter("bookingId"));
        try {
            bookingService.cancel(user.getId(), bookingId);
            response.sendRedirect(request.getContextPath()
                    + AppConstants.CLIENT_BOOKINGS_PATH + "?cancelled=1");
        } catch (BookingException ex) {
            request.setAttribute("formError", ex.getMessage());
            forwardToList(request, response, user);
        } catch (RuntimeException ex) {
            getServletContext().log("Could not cancel booking.", ex);
            request.setAttribute("formError",
                    "We could not cancel this booking. Please try again.");
            forwardToList(request, response, user);
        }
    }

    /**
     * Fills the booking form when the request carries a vehicle id. Dates
     * default to today and tomorrow, and an estimate is computed for them.
     */
    private void prepareBookingForm(HttpServletRequest request) {
        request.setAttribute("today", LocalDate.now().toString());

        long vehicleId = parseId(request.getParameter("vehicleId"));
        if (vehicleId <= 0L) {
            return;
        }

        Optional<Vehicle> vehicle = vehicleService.findById(vehicleId);
        if (vehicle.isEmpty()) {
            request.setAttribute("formError",
                    "This vehicle does not exist or is no longer part of the fleet.");
            return;
        }
        if (!vehicle.get().isAvailable()) {
            request.setAttribute("formError",
                    "This vehicle is not available for new bookings right now.");
            return;
        }

        LocalDate pickupDate = LocalDate.now();
        LocalDate returnDate = LocalDate.now().plusDays(1);

        request.setAttribute("bookingVehicle", vehicle.get());
        request.setAttribute("pickupDate", pickupDate.toString());
        request.setAttribute("returnDate", returnDate.toString());

        BigDecimal estimate = bookingService.estimateTotal(vehicle.get(), pickupDate, returnDate);
        if (estimate != null) {
            request.setAttribute("estimatedTotal", estimate);
            request.setAttribute("estimatedDays", 1);
        }
    }

    private void forwardToList(HttpServletRequest request, HttpServletResponse response, User user)
            throws ServletException, IOException {
        request.setAttribute("bookings", bookingService.listForUser(user.getId()));
        request.getRequestDispatcher(VIEW).forward(request, response);
    }

    private long parseId(String value) {
        String cleaned = ValidationUtil.trimToEmpty(value);
        if (cleaned.isEmpty()) {
            return -1L;
        }
        try {
            long id = Long.parseLong(cleaned);
            return id > 0L ? id : -1L;
        } catch (NumberFormatException ex) {
            return -1L;
        }
    }

    private LocalDate parseDate(String value) {
        String cleaned = ValidationUtil.trimToEmpty(value);
        if (cleaned.isEmpty()) {
            return null;
        }
        try {
            return LocalDate.parse(cleaned);
        } catch (DateTimeParseException ex) {
            return null;
        }
    }
}
