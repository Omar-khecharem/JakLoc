package tn.jakloc.servlet.admin;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import tn.jakloc.model.Reservation;
import tn.jakloc.service.ReservationService;
import tn.jakloc.util.AppConstants;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@WebServlet(name = "AdminDashboardServlet", urlPatterns = AppConstants.ADMIN_DASHBOARD_PATH)
public class AdminDashboardServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private static final String VIEW = "/WEB-INF/views/admin/dashboard.jsp";

    private ReservationService reservationService;

    @Override
    public void init() throws ServletException {
        Object rs = getServletContext().getAttribute(AppConstants.RESERVATION_SERVICE);
        if (rs instanceof ReservationService) {
            reservationService = (ReservationService) rs;
        }
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String filter = request.getParameter("filter");
        if (filter == null || filter.isBlank()) filter = "all";

        List<Reservation> reservations;
        if (reservationService == null) {
            reservations = List.of();
        } else {
            reservations = switch (filter) {
                case "pending"   -> reservationService.getAll().stream()
                        .filter(r -> "PENDING".equals(r.getStatus())).toList();
                case "confirmed" -> reservationService.getAll().stream()
                        .filter(r -> "CONFIRMED".equals(r.getStatus())).toList();
                case "rejected"  -> reservationService.getAll().stream()
                        .filter(r -> "REJECTED".equals(r.getStatus())).toList();
                default          -> reservationService.getAll();
            };
        }

        Map<String, Long> stats = new LinkedHashMap<>();
        List<Reservation> all = reservationService == null ? List.of() : reservationService.getAll();
        stats.put("pending",   all.stream().filter(r -> "PENDING".equals(r.getStatus())).count());
        stats.put("confirmed", all.stream().filter(r -> "CONFIRMED".equals(r.getStatus())).count());
        stats.put("rejected",  all.stream().filter(r -> "REJECTED".equals(r.getStatus())).count());
        stats.put("total",     (long) all.size());

        request.setAttribute("reservations", reservations);
        request.setAttribute("stats", stats);
        request.setAttribute("activeFilter", filter);
        request.getRequestDispatcher(VIEW).forward(request, response);
    }
}
