package tn.jakloc.dao;

import tn.jakloc.dao.interfaces.BookingRepository;
import tn.jakloc.model.Booking;
import tn.jakloc.model.BookingStatus;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * In-memory booking repository used when MySQL is unreachable so the booking
 * flow still works during a demo. Data is lost on restart, like the other
 * in-memory repositories.
 */
public class InMemoryBookingRepository implements BookingRepository {

    private static final Comparator<Booking> NEWEST_FIRST =
            Comparator.comparing(Booking::getCreatedAt,
                            Comparator.nullsLast(Comparator.naturalOrder()))
                    .reversed()
                    .thenComparing(Comparator.comparingLong(Booking::getId).reversed());

    private final Map<Long, Booking> bookingsById = new ConcurrentHashMap<>();
    private final AtomicLong nextId = new AtomicLong();

    @Override
    public List<Booking> findAll() {
        return bookingsById.values().stream()
                .sorted(NEWEST_FIRST)
                .toList();
    }

    @Override
    public List<Booking> findByUserId(long userId) {
        return bookingsById.values().stream()
                .filter(booking -> booking.getUserId() == userId)
                .sorted(NEWEST_FIRST)
                .toList();
    }

    @Override
    public List<Booking> findByVehicleId(long vehicleId) {
        return bookingsById.values().stream()
                .filter(booking -> booking.getVehicleId() == vehicleId)
                .sorted(NEWEST_FIRST)
                .toList();
    }

    @Override
    public Optional<Booking> findById(long id) {
        return Optional.ofNullable(bookingsById.get(id));
    }

    @Override
    public synchronized Booking save(Booking booking) {
        if (booking == null) {
            throw new IllegalArgumentException("Booking must not be null.");
        }
        if (booking.getId() == 0L) {
            booking.setId(nextId.incrementAndGet());
        }
        if (booking.getStatus() == null) {
            booking.setStatus(BookingStatus.PENDING);
        }
        bookingsById.put(booking.getId(), booking);
        return booking;
    }
}
