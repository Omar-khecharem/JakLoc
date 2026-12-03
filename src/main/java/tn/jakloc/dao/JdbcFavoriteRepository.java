package tn.jakloc.dao;

import tn.jakloc.dao.interfaces.FavoriteRepository;
import tn.jakloc.model.Favorite;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * MySQL-backed favorites repository. The unique key
 * {@code (user_id, vehicle_id)} guarantees one row per saved vehicle.
 */
public class JdbcFavoriteRepository implements FavoriteRepository {

    private static final String COLUMNS = "id, user_id, vehicle_id, created_at";

    @Override
    public List<Favorite> findByUserId(long userId) {
        String sql = "SELECT " + COLUMNS + " FROM favorites WHERE user_id = ? "
                + "ORDER BY created_at DESC, id DESC";
        List<Favorite> favorites = new ArrayList<>();
        try (Connection connection = Database.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, userId);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    favorites.add(map(resultSet));
                }
            }
            return favorites;
        } catch (SQLException ex) {
            throw new IllegalStateException("Could not list favorites.", ex);
        }
    }

    @Override
    public Optional<Favorite> findByUserAndVehicle(long userId, long vehicleId) {
        String sql = "SELECT " + COLUMNS + " FROM favorites WHERE user_id = ? AND vehicle_id = ?";
        try (Connection connection = Database.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, userId);
            statement.setLong(2, vehicleId);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next() ? Optional.of(map(resultSet)) : Optional.empty();
            }
        } catch (SQLException ex) {
            throw new IllegalStateException("Could not find favorite.", ex);
        }
    }

    @Override
    public boolean exists(long userId, long vehicleId) {
        String sql = "SELECT 1 FROM favorites WHERE user_id = ? AND vehicle_id = ? LIMIT 1";
        try (Connection connection = Database.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, userId);
            statement.setLong(2, vehicleId);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next();
            }
        } catch (SQLException ex) {
            throw new IllegalStateException("Could not check favorite.", ex);
        }
    }

    @Override
    public Favorite save(Favorite favorite) {
        if (favorite == null) {
            throw new IllegalArgumentException("Favorite must not be null.");
        }
        try {
            if (favorite.getId() == 0L) {
                return insert(favorite);
            }
            return update(favorite);
        } catch (SQLException ex) {
            throw new IllegalStateException("Could not save favorite.", ex);
        }
    }

    @Override
    public void delete(long userId, long vehicleId) {
        String sql = "DELETE FROM favorites WHERE user_id = ? AND vehicle_id = ?";
        try (Connection connection = Database.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, userId);
            statement.setLong(2, vehicleId);
            statement.executeUpdate();
        } catch (SQLException ex) {
            throw new IllegalStateException("Could not delete favorite.", ex);
        }
    }

    private Favorite insert(Favorite favorite) throws SQLException {
        String sql = "INSERT INTO favorites (user_id, vehicle_id, created_at) VALUES (?, ?, ?)";
        try (Connection connection = Database.getConnection();
                PreparedStatement statement = connection.prepareStatement(
                        sql, Statement.RETURN_GENERATED_KEYS)) {
            bind(statement, favorite);
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) {
                    favorite.setId(keys.getLong(1));
                }
            }
            return favorite;
        }
    }

    private Favorite update(Favorite favorite) throws SQLException {
        String sql = "UPDATE favorites SET user_id = ?, vehicle_id = ?, created_at = ? WHERE id = ?";
        try (Connection connection = Database.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            bind(statement, favorite);
            statement.setLong(4, favorite.getId());
            statement.executeUpdate();
            return favorite;
        }
    }

    private void bind(PreparedStatement statement, Favorite favorite) throws SQLException {
        statement.setLong(1, favorite.getUserId());
        statement.setLong(2, favorite.getVehicleId());
        LocalDateTime createdAt = favorite.getCreatedAt() == null
                ? LocalDateTime.now() : favorite.getCreatedAt();
        statement.setTimestamp(3, Timestamp.valueOf(createdAt));
    }

    private Favorite map(ResultSet resultSet) throws SQLException {
        Favorite favorite = new Favorite();
        favorite.setId(resultSet.getLong("id"));
        favorite.setUserId(resultSet.getLong("user_id"));
        favorite.setVehicleId(resultSet.getLong("vehicle_id"));
        Timestamp createdAt = resultSet.getTimestamp("created_at");
        if (createdAt != null) {
            favorite.setCreatedAt(createdAt.toLocalDateTime());
        }
        return favorite;
    }
}
