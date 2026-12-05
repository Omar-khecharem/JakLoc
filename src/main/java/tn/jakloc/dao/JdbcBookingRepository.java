package tn.jakloc.dao;

import tn.jakloc.dao.interfaces.BookingRepository;
import tn.jakloc.model.Booking;
import tn.jakloc.model.BookingStatus;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * MySQL-backed booking repository. Booking status is stored by enum name
 * ({@code PENDING}, {@code CONFIRMED}, ...). The vehicle reference is stored as
 * an id; the service attaches the vehicle object for display.
 */
public class JdbcBookingRepository implements BookingRepository {

    private static final String COLUMNS =
            "id, user_id, vehicle_id, pickup_date, return_date, daily_rate, "
            + "total_amount, pickup_location, status, created_at";

    @Override
    public List<Booking> findAll() {
        String sql = "SELECT " + COLUMNS + " FROM bookings ORDER BY created_at DESC, id DESC";
        return query(sql, null);
    }

    @Override
    public List<Booking> findByUserId(long userId) {
        String sql = "SELECT " + COLUMNS + " FROM bookings WHERE user_id = ? "
                + "ORDER BY created_at DESC, id DESC";
        return query(sql, userId);
    }

    @Override
    public List<Booking> findByVehicleId(long vehicleId) {
        String sql = "SELECT " + COLUMNS + " FROM bookings WHERE vehicle_id = ? "
                + "ORDER BY created_at DESC, id DESC";
        return query(sql, vehicleId);
    }

    @Override
    public Optional<Booking> findById(long id) {
        String sql = "SELECT " + COLUMNS + " FROM bookings WHERE id = ?";
        try (Connection connection = Database.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, id);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next() ? Optional.of(map(resultSet)) : Optional.empty();
            }
        } catch (SQLException ex) {
            throw new IllegalStateException("Could not find booking by id.", ex);
        }
    }

    @Override
    public Booking save(Booking booking) {
        if (booking == null) {
            throw new IllegalArgumentException("Booking must not be null.");
        }
        try {
            if (booking.getId() == 0L) {
                return insert(booking);
            }
            return update(booking);
        } catch (SQLException ex) {
            throw new IllegalStateException("Could not save booking.", ex);
        }
    }

    private List<Booking> query(String sql, Long id) {
        List<Booking> bookings = new ArrayList<>();
        try (Connection connection = Database.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            if (id != null) {
                statement.setLong(1, id);
            }
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    bookings.add(map(resultSet));
                }
            }
            return bookings;
        } catch (SQLException ex) {
            throw new IllegalStateException("Could not list bookings.", ex);
        }
    }

    private Booking insert(Booking booking) throws SQLException {
        String sql = "INSERT INTO bookings (user_id, vehicle_id, pickup_date, return_date, "
                + "daily_rate, total_amount, pickup_location, status, created_at) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection connection = Database.getConnection();
                PreparedStatement statement = connection.prepareStatement(
                        sql, Statement.RETURN_GENERATED_KEYS)) {
            bind(statement, booking);
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) {
                    booking.setId(keys.getLong(1));
                }
            }
            return booking;
        }
    }

    private Booking update(Booking booking) throws SQLException {
        String sql = "UPDATE bookings SET user_id = ?, vehicle_id = ?, pickup_date = ?, "
                + "return_date = ?, daily_rate = ?, total_amount = ?, pickup_location = ?, "
                + "status = ?, created_at = ? WHERE id = ?";
        try (Connection connection = Database.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            bind(statement, booking);
            statement.setLong(10, booking.getId());
            statement.executeUpdate();
            return booking;
        }
    }

    private void bind(PreparedStatement statement, Booking booking) throws SQLException {
        statement.setLong(1, booking.getUserId());
        statement.setLong(2, booking.getVehicleId());
        statement.setDate(3, booking.getPickupDate() == null
                ? null : Date.valueOf(booking.getPickupDate()));
        statement.setDate(4, booking.getReturnDate() == null
                ? null : Date.valueOf(booking.getReturnDate()));
        statement.setBigDecimal(5,
                booking.getDailyRate() == null ? BigDecimal.ZERO : booking.getDailyRate());
        statement.setBigDecimal(6,
                booking.getTotalAmount() == null ? BigDecimal.ZERO : booking.getTotalAmount());
        statement.setString(7, booking.getPickupLocation() == null ? "" : booking.getPickupLocation());
        statement.setString(8, booking.getStatus() == null
                ? BookingStatus.PENDING.name() : booking.getStatus().name());
        LocalDateTime createdAt = booking.getCreatedAt() == null
                ? LocalDateTime.now() : booking.getCreatedAt();
        statement.setTimestamp(9, Timestamp.valueOf(createdAt));
    }

    private Booking map(ResultSet resultSet) throws SQLException {
        Booking booking = new Booking();
        booking.setId(resultSet.getLong("id"));
        booking.setUserId(resultSet.getLong("user_id"));
        booking.setVehicleId(resultSet.getLong("vehicle_id"));
        Date pickupDate = resultSet.getDate("pickup_date");
        if (pickupDate != null) {
            booking.setPickupDate(pickupDate.toLocalDate());
        }
        Date returnDate = resultSet.getDate("return_date");
        if (returnDate != null) {
            booking.setReturnDate(returnDate.toLocalDate());
        }
        booking.setDailyRate(resultSet.getBigDecimal("daily_rate"));
        booking.setTotalAmount(resultSet.getBigDecimal("total_amount"));
        booking.setPickupLocation(resultSet.getString("pickup_location"));
        String status = resultSet.getString("status");
        if (status != null) {
            booking.setStatus(BookingStatus.valueOf(status));
        }
        Timestamp createdAt = resultSet.getTimestamp("created_at");
        if (createdAt != null) {
            booking.setCreatedAt(createdAt.toLocalDateTime());
        }
        return booking;
    }
}
