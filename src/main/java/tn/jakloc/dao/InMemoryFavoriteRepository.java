package tn.jakloc.dao;

import tn.jakloc.dao.interfaces.FavoriteRepository;
import tn.jakloc.model.Favorite;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * In-memory favorites repository used when MySQL is unreachable. Enforces one
 * favorite per user and vehicle, like the database unique index.
 */
public class InMemoryFavoriteRepository implements FavoriteRepository {

    private static final Comparator<Favorite> NEWEST_FIRST =
            Comparator.comparing(Favorite::getCreatedAt,
                            Comparator.nullsLast(Comparator.naturalOrder()))
                    .reversed()
                    .thenComparing(Comparator.comparingLong(Favorite::getId).reversed());

    private final Map<Long, Favorite> favoritesById = new ConcurrentHashMap<>();
    private final AtomicLong nextId = new AtomicLong();

    @Override
    public List<Favorite> findByUserId(long userId) {
        return favoritesById.values().stream()
                .filter(favorite -> favorite.getUserId() == userId)
                .sorted(NEWEST_FIRST)
                .toList();
    }

    @Override
    public Optional<Favorite> findByUserAndVehicle(long userId, long vehicleId) {
        return favoritesById.values().stream()
                .filter(favorite -> favorite.getUserId() == userId
                        && favorite.getVehicleId() == vehicleId)
                .findFirst();
    }

    @Override
    public boolean exists(long userId, long vehicleId) {
        return findByUserAndVehicle(userId, vehicleId).isPresent();
    }

    @Override
    public synchronized Favorite save(Favorite favorite) {
        if (favorite == null) {
            throw new IllegalArgumentException("Favorite must not be null.");
        }
        Optional<Favorite> existing =
                findByUserAndVehicle(favorite.getUserId(), favorite.getVehicleId());
        if (existing.isPresent()) {
            return existing.get();
        }
        if (favorite.getId() == 0L) {
            favorite.setId(nextId.incrementAndGet());
        }
        favoritesById.put(favorite.getId(), favorite);
        return favorite;
    }

    @Override
    public synchronized void delete(long userId, long vehicleId) {
        favoritesById.values().removeIf(favorite -> favorite.getUserId() == userId
                && favorite.getVehicleId() == vehicleId);
    }
}
