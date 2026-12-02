package tn.jakloc.service;

import tn.jakloc.dao.interfaces.ReservationRepository;
import tn.jakloc.dao.interfaces.VehicleRepository;
import tn.jakloc.model.Reservation;
import tn.jakloc.model.Vehicle;
import tn.jakloc.model.VehicleStatus;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;

public class ReservationService {

    private final ReservationRepository reservationRepository;
    private final VehicleRepository vehicleRepository;

    public ReservationService(ReservationRepository reservationRepository,
                               VehicleRepository vehicleRepository) {
        this.reservationRepository = reservationRepository;
        this.vehicleRepository = vehicleRepository;
    }

    public List<Reservation> getAll() {
        return reservationRepository.findAll();
    }

    public List<Reservation> getByUser(long userId) {
        return reservationRepository.findByUserId(userId);
    }

    public List<Reservation> getPending() {
        return reservationRepository.findByStatus("PENDING");
    }

    public Optional<Reservation> findById(long id) {
        return reservationRepository.findById(id);
    }

    public Reservation create(long userId, long vehicleId, LocalDate startDate, LocalDate endDate) {
        Optional<Vehicle> vehicleOpt = vehicleRepository.findById(vehicleId);
        if (vehicleOpt.isEmpty()) {
            throw new IllegalArgumentException("Vehicle not found.");
        }
        Vehicle vehicle = vehicleOpt.get();
        if (!vehicle.isAvailable()) {
            throw new IllegalStateException("Vehicle is not available.");
        }
        if (startDate == null || endDate == null || !endDate.isAfter(startDate)) {
            throw new IllegalArgumentException("Invalid date range.");
        }

        long days = ChronoUnit.DAYS.between(startDate, endDate);
        BigDecimal total = vehicle.getDailyRate().multiply(BigDecimal.valueOf(days));

        Reservation r = new Reservation();
        r.setUserId(userId);
        r.setVehicleId(vehicleId);
        r.setStartDate(startDate);
        r.setEndDate(endDate);
        r.setTotalPrice(total);
        r.setStatus("PENDING");
        r.setCreatedAt(LocalDateTime.now());
        return reservationRepository.save(r);
    }

    public void approve(long reservationId) {
        Reservation r = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new IllegalArgumentException("Reservation not found."));
        reservationRepository.updateStatus(reservationId, "CONFIRMED");
        vehicleRepository.findById(r.getVehicleId()).ifPresent(v -> {
            v.setStatus(VehicleStatus.RENTED);
            vehicleRepository.save(v);
        });
    }

    public void reject(long reservationId) {
        Reservation r = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new IllegalArgumentException("Reservation not found."));
        reservationRepository.updateStatus(reservationId, "REJECTED");
        vehicleRepository.findById(r.getVehicleId()).ifPresent(v -> {
            if (v.getStatus() == VehicleStatus.RENTED) {
                v.setStatus(VehicleStatus.AVAILABLE);
                vehicleRepository.save(v);
            }
        });
    }

    public long countPending() {
        return reservationRepository.findByStatus("PENDING").size();
    }

    public long countConfirmed() {
        return reservationRepository.findByStatus("CONFIRMED").size();
    }

    public long countRejected() {
        return reservationRepository.findByStatus("REJECTED").size();
    }
}
