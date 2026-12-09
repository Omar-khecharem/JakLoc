package tn.jakloc.dao;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import tn.jakloc.dao.interfaces.BookingRepository;
import tn.jakloc.model.Booking;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public class JpaBookingRepository implements BookingRepository {

    @Override
    public List<Booking> findAll() {
        try (EntityManager em = JpaUtil.getEntityManager()) {
            return em.createQuery(
                    "SELECT b FROM Booking b ORDER BY b.createdAt DESC, b.id DESC", Booking.class)
                    .getResultList();
        }
    }

    @Override
    public List<Booking> findByUserId(long userId) {
        try (EntityManager em = JpaUtil.getEntityManager()) {
            return em.createQuery(
                    "SELECT b FROM Booking b WHERE b.userId = :userId ORDER BY b.createdAt DESC, b.id DESC",
                    Booking.class)
                    .setParameter("userId", userId)
                    .getResultList();
        }
    }

    @Override
    public List<Booking> findByVehicleId(long vehicleId) {
        try (EntityManager em = JpaUtil.getEntityManager()) {
            return em.createQuery(
                    "SELECT b FROM Booking b WHERE b.vehicleId = :vehicleId ORDER BY b.createdAt DESC, b.id DESC",
                    Booking.class)
                    .setParameter("vehicleId", vehicleId)
                    .getResultList();
        }
    }

    @Override
    public Optional<Booking> findById(long id) {
        try (EntityManager em = JpaUtil.getEntityManager()) {
            return Optional.ofNullable(em.find(Booking.class, id));
        }
    }

    @Override
    public Booking save(Booking booking) {
        if (booking == null) {
            throw new IllegalArgumentException("Booking must not be null.");
        }
        if (booking.getCreatedAt() == null) {
            booking.setCreatedAt(LocalDateTime.now());
        }
        try (EntityManager em = JpaUtil.getEntityManager()) {
            EntityTransaction tx = em.getTransaction();
            try {
                tx.begin();
                Booking saved;
                if (booking.getId() == 0L) {
                    em.persist(booking);
                    saved = booking;
                } else {
                    saved = em.merge(booking);
                }
                tx.commit();
                return saved;
            } catch (RuntimeException ex) {
                if (tx.isActive()) tx.rollback();
                throw ex;
            }
        }
    }
}
