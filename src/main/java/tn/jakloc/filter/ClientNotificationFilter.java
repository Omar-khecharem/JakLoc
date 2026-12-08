package tn.jakloc.filter;


import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import tn.jakloc.dao.Database;
import tn.jakloc.model.ClientNotificationItem;
import tn.jakloc.model.User;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

@WebFilter("/client/*")
public class ClientNotificationFilter implements Filter {

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("dd MMM yyyy");

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {

        if (req instanceof HttpServletRequest request) {
            HttpSession session = request.getSession(false);
            Object attr = (session != null) ? session.getAttribute("authenticatedUser") : null;

            if (attr instanceof User user) {
                List<ClientNotificationItem> items = fetchRecentBookingUpdates(user.getId());
                long unreadCount = items.stream()
                        .filter(i -> "PENDING".equalsIgnoreCase(i.getStatus())
                                  || "CONFIRMED".equalsIgnoreCase(i.getStatus())
                                  || "REJECTED".equalsIgnoreCase(i.getStatus())
                                  || "CANCELLED".equalsIgnoreCase(i.getStatus()))
                        .count();

                request.setAttribute("clientNotifications", items);
                request.setAttribute("clientNotificationCount", unreadCount);
            }
        }

        chain.doFilter(req, res);
    }

    private List<ClientNotificationItem> fetchRecentBookingUpdates(long userId) {
        String sql = """
                SELECT b.id, b.status, b.pickup_date, b.pickup_location,
                       CONCAT(v.brand, ' ', v.model) AS vehicle_name
                FROM bookings b
                JOIN vehicles v ON v.id = b.vehicle_id
                WHERE b.user_id = ?
                  AND b.status IN ('PENDING', 'CONFIRMED', 'ACTIVE', 'REJECTED', 'CANCELLED')
                ORDER BY b.created_at DESC, b.id DESC
                LIMIT 5
                """;

        List<ClientNotificationItem> list = new ArrayList<>();
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setLong(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    long id = rs.getLong("id");
                    String status = rs.getString("status");
                    String vehicle = rs.getString("vehicle_name");
                    String pickupDate = rs.getDate("pickup_date").toLocalDate().format(DATE_FMT);
                    String location = rs.getString("pickup_location");

                    String label = switch (status.toUpperCase()) {
                        case "PENDING" -> "Pending";
                        case "CONFIRMED" -> "Confirmed";
                        case "ACTIVE" -> "Active";
                        case "REJECTED" -> "Rejected";
                        case "CANCELLED" -> "Cancelled";
                        default -> status;
                    };

                    String message = switch (status.toUpperCase()) {
                        case "PENDING" -> "Awaiting approval · Pickup " + pickupDate;
                        case "CONFIRMED" -> "Approved for " + pickupDate + " (" + location + ")";
                        case "ACTIVE" -> "Rental currently active";
                        case "REJECTED" -> "Request declined · Booking #" + id;
                        case "CANCELLED" -> "Request cancelled · Booking #" + id;
                        default -> "Booking #" + id + " · " + pickupDate;
                    };

                    list.add(new ClientNotificationItem(id, vehicle, status, label, message));
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }
}
