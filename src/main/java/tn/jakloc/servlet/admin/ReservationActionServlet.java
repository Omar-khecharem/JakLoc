package tn.jakloc.servlet.admin;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import tn.jakloc.exception.BookingException;
import tn.jakloc.service.BookingService;
import tn.jakloc.util.AppConstants;

import java.io.IOException;

@WebServlet(name = "ReservationActionServlet", urlPatterns = AppConstants.ADMIN_RESERVATION_ACTION_PATH)
public class ReservationActionServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private BookingService bookingService;

    @Override
    public void init() throws ServletException {
        Object bs = getServletContext().getAttribute(AppConstants.BOOKING_SERVICE);
        if (!(bs instanceof BookingService)) {
            throw new ServletException("BookingService not available.");
        }
        bookingService = (BookingService) bs;
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        long id = parseLong(request.getParameter("id"));
        String action = request.getParameter("action");

        if (id > 0 && action != null) {
            try {
                if ("approve".equals(action)) {
                    bookingService.approve(id);
                } else if ("reject".equals(action)) {
                    bookingService.reject(id);
                }
            } catch (BookingException ignored) {
                // Booking missing or already processed — redirect back.
            }
        }
        response.sendRedirect(request.getContextPath() + AppConstants.ADMIN_DASHBOARD_PATH);
    }

    private long parseLong(String value) {
        try { return value == null ? -1 : Long.parseLong(value.trim()); }
        catch (NumberFormatException e) { return -1; }
    }
}
