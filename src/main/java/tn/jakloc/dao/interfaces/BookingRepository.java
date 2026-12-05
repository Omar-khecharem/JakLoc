package tn.jakloc.dao.interfaces;

import tn.jakloc.model.Booking;

import java.util.List;
import java.util.Optional;

/**
 * Persistence contract for client bookings.
 *
 * <p>The service layer is the only caller. It resolves vehicle details and
 * enforces the rental rules before a booking reaches this interface.</p>
 */
public interface BookingRepository {

    List<Booking> findAll();

    List<Booking> findByUserId(long userId);

    List<Booking> findByVehicleId(long vehicleId);

    Optional<Booking> findById(long id);

    Booking save(Booking booking);
}
