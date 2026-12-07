package tn.jakloc.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class AdminAnalyticsDao {

    public Map<String, Object> loadDashboardAnalytics() {
        Map<String, Object> data = new LinkedHashMap<>();

        try (Connection conn = Database.getConnection()) {
            // 1. Monthly Revenue & Bookings (Last 6 months)
            List<String> monthLabels = new ArrayList<>();
            List<Double> monthlyRevenue = new ArrayList<>();
            List<Integer> monthlyCounts = new ArrayList<>();

            String revSql = """
                SELECT DATE_FORMAT(pickup_date, '%b %Y') AS ym_label,
                       DATE_FORMAT(pickup_date, '%Y-%m') AS ym_sort,
                       COUNT(*) AS booking_count,
                       COALESCE(SUM(total_amount), 0) AS revenue
                FROM bookings
                WHERE status IN ('CONFIRMED', 'ACTIVE', 'COMPLETED')
                GROUP BY ym_sort, ym_label
                ORDER BY ym_sort ASC
                LIMIT 6
            """;
            try (PreparedStatement ps = conn.prepareStatement(revSql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    monthLabels.add(rs.getString("ym_label"));
                    monthlyCounts.add(rs.getInt("booking_count"));
                    monthlyRevenue.add(rs.getDouble("revenue"));
                }
            }
            data.put("monthLabels", monthLabels);
            data.put("monthlyRevenue", monthlyRevenue);
            data.put("monthlyCounts", monthlyCounts);

            // 2. Most Loyal Clients (Top 5 by completed/confirmed trips & spend)
            List<String> loyalNames = new ArrayList<>();
            List<Integer> loyalTrips = new ArrayList<>();
            List<Double> loyalSpend = new ArrayList<>();

            String loyalSql = """
                SELECT u.full_name,
                       COUNT(b.id) AS trips,
                       COALESCE(SUM(b.total_amount), 0) AS spend
                FROM users u
                JOIN bookings b ON b.user_id = u.id
                WHERE b.status IN ('CONFIRMED', 'ACTIVE', 'COMPLETED')
                GROUP BY u.id, u.full_name
                ORDER BY trips DESC, spend DESC
                LIMIT 5
            """;
            try (PreparedStatement ps = conn.prepareStatement(loyalSql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    loyalNames.add(rs.getString("full_name"));
                    loyalTrips.add(rs.getInt("trips"));
                    loyalSpend.add(rs.getDouble("spend"));
                }
            }
            data.put("loyalNames", loyalNames);
            data.put("loyalTrips", loyalTrips);
            data.put("loyalSpend", loyalSpend);

            // 3. Fleet Category Mix
            List<String> catLabels = new ArrayList<>();
            List<Integer> catCounts = new ArrayList<>();

            String catSql = """
                SELECT COALESCE(category, 'Other') AS cat, COUNT(*) AS cnt
                FROM vehicles
                GROUP BY category
                ORDER BY cnt DESC
            """;
            try (PreparedStatement ps = conn.prepareStatement(catSql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    catLabels.add(rs.getString("cat"));
                    catCounts.add(rs.getInt("cnt"));
                }
            }
            data.put("catLabels", catLabels);
            data.put("catCounts", catCounts);

            // 4. Booking Pipeline Breakdown (by status)
            List<String> statusLabels = new ArrayList<>();
            List<Integer> statusCounts = new ArrayList<>();

            String statusSql = """
                SELECT status, COUNT(*) AS cnt
                FROM bookings
                GROUP BY status
                ORDER BY FIELD(status, 'PENDING', 'CONFIRMED', 'ACTIVE', 'COMPLETED', 'CANCELLED')
            """;
            try (PreparedStatement ps = conn.prepareStatement(statusSql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    statusLabels.add(rs.getString("status"));
                    statusCounts.add(rs.getInt("cnt"));
                }
            }
            data.put("statusLabels", statusLabels);
            data.put("statusCounts", statusCounts);

        } catch (Exception e) {
            e.printStackTrace();
        }
        return data;
    }
}