package tn.jakloc.service;

import tn.jakloc.dao.interfaces.BookingRepository;
import tn.jakloc.dao.interfaces.UserRepository;
import tn.jakloc.dao.interfaces.VehicleRepository;
import tn.jakloc.exception.BookingException;
import tn.jakloc.model.Booking;
import tn.jakloc.model.BookingStatus;
import tn.jakloc.model.Vehicle;
import tn.jakloc.model.VehicleStatus;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Business rules for client bookings: rental period validation, availability,
 * overlap detection, total calculation and cancellation.
 */
public class BookingService {

    private static final int MAX_RENTAL_DAYS = 90;

    private final BookingRepository bookingRepository;
    private final VehicleRepository vehicleRepository;
    private final UserRepository userRepository;

    public BookingService(BookingRepository bookingRepository, VehicleRepository vehicleRepository) {
        this(bookingRepository, vehicleRepository, null);
    }

    public BookingService(BookingRepository bookingRepository, VehicleRepository vehicleRepository,
            UserRepository userRepository) {
        this.bookingRepository = bookingRepository;
        this.vehicleRepository = vehicleRepository;
        this.userRepository = userRepository;
    }

    public List<Booking> listAll() {
        List<Booking> bookings = new ArrayList<>();
        for (Booking booking : bookingRepository.findAll()) {
            attachDetails(booking);
            bookings.add(booking);
        }
        return bookings;
    }

    /**
     * Returns every booking of the user, newest first, with the vehicle
     * attached for display.
     */
    public List<Booking> listForUser(long userId) {
        if (userId <= 0L) {
            return List.of();
        }
        List<Booking> bookings = new ArrayList<>();
        for (Booking booking : bookingRepository.findByUserId(userId)) {
            attachDetails(booking);
            bookings.add(booking);
        }
        return bookings;
    }

    /**
     * Finds a booking only when it belongs to the given user.
     */
    public Optional<Booking> findForUser(long userId, long bookingId) {
        if (userId <= 0L || bookingId <= 0L) {
            return Optional.empty();
        }
        Optional<Booking> booking = bookingRepository.findById(bookingId);
        if (booking.isEmpty() || booking.get().getUserId() != userId) {
            return Optional.empty();
        }
        attachDetails(booking.get());
        return booking;
    }

    /**
     * Creates a pending booking for the user.
     *
     * @throws BookingException when the dates or the vehicle are not valid
     */
    public Booking create(long userId, long vehicleId, LocalDate pickupDate, LocalDate returnDate)
            throws BookingException {
        if (userId <= 0L) {
            throw new BookingException("You must be signed in to book a vehicle.");
        }
        if (vehicleId <= 0L) {
            throw new BookingException("Choose a vehicle from the catalogue before booking.");
        }
        if (pickupDate == null || returnDate == null) {
            throw new BookingException("Choose both a pickup date and a return date.");
        }

        LocalDate today = LocalDate.now();
        if (pickupDate.isBefore(today)) {
            throw new BookingException("The pickup date cannot be in the past.");
        }
        if (!returnDate.isAfter(pickupDate)) {
            throw new BookingException("The return date must be after the pickup date.");
        }

        long days = ChronoUnit.DAYS.between(pickupDate, returnDate);
        if (days > MAX_RENTAL_DAYS) {
            throw new BookingException("A booking cannot exceed " + MAX_RENTAL_DAYS + " days.");
        }

        Vehicle vehicle = vehicleRepository.findById(vehicleId)
                .orElseThrow(() -> new BookingException("This vehicle no longer exists."));
        if (!vehicle.isAvailable()) {
            throw new BookingException(
                    "This vehicle is not available for new bookings right now.");
        }
        if (vehicle.getDailyRate() == null) {
            throw new BookingException(
                    "This vehicle cannot be booked online. Please contact the agency.");
        }
        if (hasOverlap(vehicleId, pickupDate, returnDate)) {
            throw new BookingException(
                    "This vehicle is already booked for part of those dates. "
                    + "Please choose another period.");
        }

        Booking booking = new Booking();
        booking.setUserId(userId);
        booking.setVehicleId(vehicleId);
        booking.setVehicle(vehicle);
        booking.setPickupDate(pickupDate);
        booking.setReturnDate(returnDate);
        booking.setDailyRate(vehicle.getDailyRate());
        booking.setTotalAmount(calculateTotal(vehicle.getDailyRate(), days));
        booking.setPickupLocation(vehicle.getLocation());
        booking.setStatus(BookingStatus.PENDING);
        booking.setCreatedAt(LocalDateTime.now());
        return bookingRepository.save(booking);
    }

    /**
     * Cancels one of the user's bookings when its status still allows it.
     *
     * @throws BookingException when the booking is missing or not cancellable
     */
    public Booking cancel(long userId, long bookingId) throws BookingException {
        Booking booking = findForUser(userId, bookingId)
                .orElseThrow(() -> new BookingException(
                        "This booking was not found on your account."));
        if (booking.getStatus() == null || !booking.getStatus().isCancellable()) {
            throw new BookingException("This booking can no longer be cancelled.");
        }
        booking.setStatus(BookingStatus.CANCELLED);
        Booking saved = bookingRepository.save(booking);
        vehicleRepository.findById(booking.getVehicleId()).ifPresent(vehicle -> {
            if (vehicle.getStatus() == VehicleStatus.RENTED) {
                vehicle.setStatus(VehicleStatus.AVAILABLE);
                vehicleRepository.save(vehicle);
            }
        });
        return saved;
    }

    public Booking approve(long bookingId) throws BookingException {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new BookingException("Booking not found."));
        if (booking.getStatus() != BookingStatus.PENDING) {
            throw new BookingException("Only pending bookings can be approved.");
        }
        booking.setStatus(BookingStatus.CONFIRMED);
        Booking saved = bookingRepository.save(booking);
        vehicleRepository.findById(booking.getVehicleId()).ifPresent(vehicle -> {
            vehicle.setStatus(VehicleStatus.RENTED);
            vehicleRepository.save(vehicle);
        });
        return saved;
    }

    public Booking reject(long bookingId) throws BookingException {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new BookingException("Booking not found."));
        if (booking.getStatus() != BookingStatus.PENDING) {
            throw new BookingException("Only pending bookings can be rejected.");
        }
        booking.setStatus(BookingStatus.REJECTED);
        Booking saved = bookingRepository.save(booking);
        vehicleRepository.findById(booking.getVehicleId()).ifPresent(vehicle -> {
            if (vehicle.getStatus() == VehicleStatus.RENTED) {
                vehicle.setStatus(VehicleStatus.AVAILABLE);
                vehicleRepository.save(vehicle);
            }
        });
        return saved;
    }

    /**
     * Returns the estimated total for a date range, or {@code null} when the
     * dates are missing or invalid. Used to pre-fill the booking summary.
     */
    public BigDecimal estimateTotal(Vehicle vehicle, LocalDate pickupDate, LocalDate returnDate) {
        if (vehicle == null || vehicle.getDailyRate() == null
                || pickupDate == null || returnDate == null) {
            return null;
        }
        long days = ChronoUnit.DAYS.between(pickupDate, returnDate);
        if (days <= 0L || days > MAX_RENTAL_DAYS) {
            return null;
        }
        return calculateTotal(vehicle.getDailyRate(), days);
    }

    private boolean hasOverlap(long vehicleId, LocalDate pickupDate, LocalDate returnDate) {
        for (Booking existing : bookingRepository.findByVehicleId(vehicleId)) {
            if (existing.getStatus() == null
                    || existing.getStatus() == BookingStatus.CANCELLED
                    || existing.getStatus() == BookingStatus.COMPLETED
                    || existing.getStatus() == BookingStatus.REJECTED) {
                continue;
            }
            LocalDate existingPickup = existing.getPickupDate();
            LocalDate existingReturn = existing.getReturnDate();
            if (existingPickup == null || existingReturn == null) {
                continue;
            }
            if (pickupDate.isBefore(existingReturn) && existingPickup.isBefore(returnDate)) {
                return true;
            }
        }
        return false;
    }

    private BigDecimal calculateTotal(BigDecimal dailyRate, long days) {
        return dailyRate.multiply(BigDecimal.valueOf(days)).setScale(2, RoundingMode.HALF_UP);
    }

    private void attachDetails(Booking booking) {
        if (booking == null) {
            return;
        }
        if (booking.getVehicleId() > 0L) {
            vehicleRepository.findById(booking.getVehicleId())
                    .ifPresent(booking::setVehicle);
        }
        if (userRepository != null && booking.getUserId() > 0L) {
            userRepository.findById(booking.getUserId()).ifPresent(user -> {
                booking.setClientName(user.getFullName());
                booking.setClientEmail(user.getEmail());
                booking.setClientAvatarFilename(user.getAvatarFilename());
            });
        }
    }
}
