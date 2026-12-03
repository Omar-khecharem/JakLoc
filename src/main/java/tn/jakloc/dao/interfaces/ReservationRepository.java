package tn.jakloc.dao.interfaces;

import tn.jakloc.model.Reservation;

import java.util.List;
import java.util.Optional;

public interface ReservationRepository {

    List<Reservation> findAll();

    List<Reservation> findByUserId(long userId);

    List<Reservation> findByStatus(String status);

    Optional<Reservation> findById(long id);

    Reservation save(Reservation reservation);

    void updateStatus(long id, String status);
}
