package tn.jakloc.servlet.admin;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import tn.jakloc.model.Booking;
import tn.jakloc.model.BookingStatus;
import tn.jakloc.service.BookingService;
import tn.jakloc.util.AppConstants;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@WebServlet(name = "AdminDashboardServlet", urlPatterns = AppConstants.ADMIN_DASHBOARD_PATH)
public class AdminDashboardServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private static final String VIEW = "/WEB-INF/views/admin/dashboard.jsp";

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
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String filter = request.getParameter("filter");
        if (filter == null || filter.isBlank()) {
            filter = "all";
        }

        List<Booking> all = bookingService.listAll();
        List<Booking> filtered = switch (filter) {
            case "pending"   -> all.stream().filter(b -> b.getStatus() == BookingStatus.PENDING).toList();
            case "confirmed" -> all.stream().filter(b -> b.getStatus() == BookingStatus.CONFIRMED).toList();
            case "rejected"  -> all.stream().filter(b -> b.getStatus() == BookingStatus.REJECTED).toList();
            case "cancelled" -> all.stream().filter(b -> b.getStatus() == BookingStatus.CANCELLED).toList();
            default          -> all;
        };

        Map<String, Long> stats = new LinkedHashMap<>();
        stats.put("pending",   all.stream().filter(b -> b.getStatus() == BookingStatus.PENDING).count());
        stats.put("confirmed", all.stream().filter(b -> b.getStatus() == BookingStatus.CONFIRMED).count());
        stats.put("rejected",  all.stream().filter(b -> b.getStatus() == BookingStatus.REJECTED).count());
        stats.put("cancelled", all.stream().filter(b -> b.getStatus() == BookingStatus.CANCELLED).count());
        stats.put("total",     (long) all.size());

        request.setAttribute("bookings", filtered);
        request.setAttribute("stats", stats);
        request.setAttribute("activeFilter", filter);
        request.getRequestDispatcher(VIEW).forward(request, response);
    }
}
