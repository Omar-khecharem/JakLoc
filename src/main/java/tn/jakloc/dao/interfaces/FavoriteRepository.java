package tn.jakloc.dao.interfaces;

import tn.jakloc.model.Favorite;

import java.util.List;
import java.util.Optional;

/**
 * Persistence contract for a client's saved vehicles.
 *
 * <p>Composed of the user id and vehicle id; the vehicle details themselves are
 * resolved by the service layer.</p>
 */
public interface FavoriteRepository {

    List<Favorite> findByUserId(long userId);

    Optional<Favorite> findByUserAndVehicle(long userId, long vehicleId);

    boolean exists(long userId, long vehicleId);

    Favorite save(Favorite favorite);

    void delete(long userId, long vehicleId);
}
