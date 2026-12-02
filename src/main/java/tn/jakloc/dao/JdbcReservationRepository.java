package tn.jakloc.dao;

import tn.jakloc.dao.interfaces.ReservationRepository;
import tn.jakloc.model.Reservation;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class JdbcReservationRepository implements ReservationRepository {

    private static final String SELECT =
            "SELECT r.id, r.user_id, r.vehicle_id, r.start_date, r.end_date, " +
            "r.total_price, r.status, r.created_at, " +
            "u.full_name AS client_name, u.email AS client_email, " +
            "CONCAT(v.brand, ' ', v.model) AS vehicle_name " +
            "FROM reservations r " +
            "JOIN users u ON u.id = r.user_id " +
            "JOIN vehicles v ON v.id = r.vehicle_id ";

    @Override
    public List<Reservation> findAll() {
        return query(SELECT + "ORDER BY r.created_at DESC", ps -> {});
    }

    @Override
    public List<Reservation> findByUserId(long userId) {
        return query(SELECT + "WHERE r.user_id = ? ORDER BY r.created_at DESC",
                ps -> ps.setLong(1, userId));
    }

    @Override
    public List<Reservation> findByStatus(String status) {
        return query(SELECT + "WHERE r.status = ? ORDER BY r.created_at DESC",
                ps -> ps.setString(1, status));
    }

    @Override
    public Optional<Reservation> findById(long id) {
        List<Reservation> rows = query(SELECT + "WHERE r.id = ?",
                ps -> ps.setLong(1, id));
        return rows.isEmpty() ? Optional.empty() : Optional.of(rows.get(0));
    }

    @Override
    public Reservation save(Reservation r) {
        String sql = "INSERT INTO reservations (user_id, vehicle_id, start_date, end_date, total_price, status, created_at) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, r.getUserId());
            ps.setLong(2, r.getVehicleId());
            ps.setDate(3, Date.valueOf(r.getStartDate()));
            ps.setDate(4, Date.valueOf(r.getEndDate()));
            ps.setBigDecimal(5, r.getTotalPrice());
            ps.setString(6, r.getStatus() == null ? "PENDING" : r.getStatus());
            ps.setTimestamp(7, Timestamp.valueOf(
                    r.getCreatedAt() == null ? LocalDateTime.now() : r.getCreatedAt()));
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) r.setId(keys.getLong(1));
            }
            return r;
        } catch (SQLException ex) {
            throw new IllegalStateException("Could not save reservation.", ex);
        }
    }

    @Override
    public void updateStatus(long id, String status) {
        String sql = "UPDATE reservations SET status = ? WHERE id = ?";
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setLong(2, id);
            ps.executeUpdate();
        } catch (SQLException ex) {
            throw new IllegalStateException("Could not update reservation status.", ex);
        }
    }

    private List<Reservation> query(String sql, StatementBinder binder) {
        List<Reservation> list = new ArrayList<>();
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            binder.bind(ps);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
            return list;
        } catch (SQLException ex) {
            throw new IllegalStateException("Could not query reservations.", ex);
        }
    }

    private Reservation map(ResultSet rs) throws SQLException {
        Reservation r = new Reservation();
        r.setId(rs.getLong("id"));
        r.setUserId(rs.getLong("user_id"));
        r.setVehicleId(rs.getLong("vehicle_id"));
        r.setStartDate(rs.getDate("start_date").toLocalDate());
        r.setEndDate(rs.getDate("end_date").toLocalDate());
        r.setTotalPrice(rs.getBigDecimal("total_price"));
        r.setStatus(rs.getString("status"));
        Timestamp ts = rs.getTimestamp("created_at");
        if (ts != null) r.setCreatedAt(ts.toLocalDateTime());
        r.setClientName(rs.getString("client_name"));
        r.setClientEmail(rs.getString("client_email"));
        r.setVehicleName(rs.getString("vehicle_name"));
        return r;
    }

    @FunctionalInterface
    private interface StatementBinder {
        void bind(PreparedStatement ps) throws SQLException;
    }
}
