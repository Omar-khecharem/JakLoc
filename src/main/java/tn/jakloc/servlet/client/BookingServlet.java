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

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Optional;

@WebServlet(name = "BookingServlet", urlPatterns = AppConstants.CLIENT_BOOKING_PATH)
public class BookingServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private static final String VIEW = "/WEB-INF/views/client/booking/form.jsp";

    private VehicleService vehicleService;
    private ReservationService reservationService;

    @Override
    public void init() throws ServletException {
        Object vs = getServletContext().getAttribute(AppConstants.VEHICLE_SERVICE);
        if (!(vs instanceof VehicleService)) throw new ServletException("VehicleService not available.");
        vehicleService = (VehicleService) vs;

        // ReservationService may be null if reservations.sql has not been run yet.
        Object rs = getServletContext().getAttribute(AppConstants.RESERVATION_SERVICE);
        if (rs instanceof ReservationService) {
            reservationService = (ReservationService) rs;
        }
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (reservationService == null) {
            request.setAttribute("error", "Reservation service is not available. Run database/reservations.sql first.");
            request.setAttribute("vehicle", null);
            request.getRequestDispatcher(VIEW).forward(request, response);
            return;
        }
        long vehicleId = parseLong(request.getParameter("vehicleId"));
        if (vehicleId <= 0) {
            response.sendRedirect(request.getContextPath() + AppConstants.CLIENT_VEHICLES_PATH);
            return;
        }
        Optional<Vehicle> vehicle = vehicleService.findById(vehicleId);
        if (vehicle.isEmpty() || !vehicle.get().isAvailable()) {
            response.sendRedirect(request.getContextPath() + AppConstants.CLIENT_VEHICLES_PATH);
            return;
        }
        request.setAttribute("vehicle", vehicle.get());
        request.getRequestDispatcher(VIEW).forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (reservationService == null) {
            response.sendRedirect(request.getContextPath() + AppConstants.CLIENT_VEHICLES_PATH);
            return;
        }
        long vehicleId = parseLong(request.getParameter("vehicleId"));
        String startParam = request.getParameter("startDate");
        String endParam   = request.getParameter("endDate");

        Optional<Vehicle> vehicleOpt = vehicleId > 0 ? vehicleService.findById(vehicleId) : Optional.empty();
        if (vehicleOpt.isEmpty()) {
            response.sendRedirect(request.getContextPath() + AppConstants.CLIENT_VEHICLES_PATH);
            return;
        }

        LocalDate startDate = parseDate(startParam);
        LocalDate endDate   = parseDate(endParam);

        if (startDate == null || endDate == null || !endDate.isAfter(startDate)) {
            request.setAttribute("vehicle", vehicleOpt.get());
            request.setAttribute("error", "Please choose a valid date range (end must be after start).");
            request.getRequestDispatcher(VIEW).forward(request, response);
            return;
        }

        User user = SessionUtil.getUser(request);
        try {
            reservationService.create(user.getId(), vehicleId, startDate, endDate);
            response.sendRedirect(request.getContextPath() + AppConstants.CLIENT_BOOKINGS_PATH + "?booked=1");
        } catch (IllegalStateException ex) {
            request.setAttribute("vehicle", vehicleOpt.get());
            request.setAttribute("error", ex.getMessage());
            request.getRequestDispatcher(VIEW).forward(request, response);
        }
    }

    private long parseLong(String value) {
        try { return value == null ? -1 : Long.parseLong(value.trim()); }
        catch (NumberFormatException e) { return -1; }
    }

    private LocalDate parseDate(String value) {
        try { return value == null ? null : LocalDate.parse(value.trim()); }
        catch (DateTimeParseException e) { return null; }
    }
}
