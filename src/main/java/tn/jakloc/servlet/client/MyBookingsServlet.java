package tn.jakloc.servlet.client;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import tn.jakloc.model.User;
import tn.jakloc.model.Vehicle;
import tn.jakloc.service.ReservationService;
import tn.jakloc.service.VehicleService;
import tn.jakloc.util.AppConstants;
import tn.jakloc.util.SessionUtil;
import tn.jakloc.util.ValidationUtil;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Optional;

@WebServlet(name = "MyBookingsServlet", urlPatterns = AppConstants.CLIENT_BOOKINGS_PATH)
public class MyBookingsServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private static final String VIEW = "/WEB-INF/views/client/bookings/list.jsp";

    private ReservationService reservationService;
    private VehicleService vehicleService;

    @Override
    public void init() throws ServletException {
        Object rs = getServletContext().getAttribute(AppConstants.RESERVATION_SERVICE);
        Object vs = getServletContext().getAttribute(AppConstants.VEHICLE_SERVICE);
        if (!(rs instanceof ReservationService) || !(vs instanceof VehicleService)) {
            throw new ServletException("ReservationService or VehicleService not available.");
        }
        reservationService = (ReservationService) rs;
        vehicleService = (VehicleService) vs;
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User user = SessionUtil.getUser(request);
        if (user == null) {
            response.sendRedirect(request.getContextPath() + AppConstants.LOGIN_PATH + "?authRequired=1");
            return;
        }

        long vehicleId = parseId(request.getParameter("vehicleId"));
        if (vehicleId > 0) {
            Optional<Vehicle> vehicle = vehicleService.findById(vehicleId);
            if (vehicle.isPresent() && vehicle.get().isAvailable()) {
                request.setAttribute("bookingVehicle", vehicle.get());
            }
        }

        request.setAttribute("today", LocalDate.now().toString());
        request.setAttribute("reservations", reservationService.getByUser(user.getId()));
        request.getRequestDispatcher(VIEW).forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User user = SessionUtil.getUser(request);
        if (user == null) {
            response.sendRedirect(request.getContextPath() + AppConstants.LOGIN_PATH + "?authRequired=1");
            return;
        }

        String action = ValidationUtil.trimToEmpty(request.getParameter("action"));
        if ("cancel".equals(action)) {
            handleCancel(request, response, user);
        } else {
            handleCreate(request, response, user);
        }
    }

    private void handleCreate(HttpServletRequest request, HttpServletResponse response, User user)
            throws ServletException, IOException {
        long vehicleId = parseId(request.getParameter("vehicleId"));
        LocalDate startDate = parseDate(request.getParameter("startDate"));
        LocalDate endDate   = parseDate(request.getParameter("endDate"));

        Optional<Vehicle> vehicle = vehicleId > 0 ? vehicleService.findById(vehicleId) : Optional.empty();
        vehicle.ifPresent(v -> request.setAttribute("bookingVehicle", v));
        request.setAttribute("today", LocalDate.now().toString());

        if (startDate == null || endDate == null || !endDate.isAfter(startDate)) {
            request.setAttribute("formError", "Please choose a valid date range (end must be after start).");
            request.setAttribute("reservations", reservationService.getByUser(user.getId()));
            request.getRequestDispatcher(VIEW).forward(request, response);
            return;
        }

        try {
            reservationService.create(user.getId(), vehicleId, startDate, endDate);
            response.sendRedirect(request.getContextPath() + AppConstants.CLIENT_BOOKINGS_PATH + "?created=1");
        } catch (IllegalStateException | IllegalArgumentException ex) {
            request.setAttribute("formError", ex.getMessage());
            request.setAttribute("reservations", reservationService.getByUser(user.getId()));
            request.getRequestDispatcher(VIEW).forward(request, response);
        }
    }

    private void handleCancel(HttpServletRequest request, HttpServletResponse response, User user)
            throws ServletException, IOException {
        long reservationId = parseId(request.getParameter("reservationId"));
        try {
            reservationService.reject(reservationId);
            response.sendRedirect(request.getContextPath() + AppConstants.CLIENT_BOOKINGS_PATH + "?cancelled=1");
        } catch (IllegalArgumentException ex) {
            request.setAttribute("formError", ex.getMessage());
            request.setAttribute("reservations", reservationService.getByUser(user.getId()));
            request.setAttribute("today", LocalDate.now().toString());
            request.getRequestDispatcher(VIEW).forward(request, response);
        }
    }

    private long parseId(String value) {
        String cleaned = ValidationUtil.trimToEmpty(value);
        if (cleaned.isEmpty()) return -1L;
        try {
            long id = Long.parseLong(cleaned);
            return id > 0L ? id : -1L;
        } catch (NumberFormatException ex) { return -1L; }
    }

    private LocalDate parseDate(String value) {
        String cleaned = ValidationUtil.trimToEmpty(value);
        if (cleaned.isEmpty()) return null;
        try { return LocalDate.parse(cleaned); }
        catch (DateTimeParseException ex) { return null; }
    }
}
