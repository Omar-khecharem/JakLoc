package tn.jakloc.dao;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import tn.jakloc.dao.interfaces.VehicleRepository;
import tn.jakloc.model.Vehicle;
import tn.jakloc.model.VehicleStatus;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public class JpaVehicleRepository implements VehicleRepository {

    @Override
    public List<Vehicle> findAll() {
        try (EntityManager em = JpaUtil.getEntityManager()) {
            return em.createQuery("SELECT v FROM Vehicle v ORDER BY v.id", Vehicle.class)
                    .getResultList();
        }
    }

    @Override
    public Optional<Vehicle> findById(long id) {
        try (EntityManager em = JpaUtil.getEntityManager()) {
            return Optional.ofNullable(em.find(Vehicle.class, id));
        }
    }

    @Override
    public List<Vehicle> findByStatus(VehicleStatus status) {
        if (status == null) {
            return List.of();
        }
        try (EntityManager em = JpaUtil.getEntityManager()) {
            return em.createQuery(
                    "SELECT v FROM Vehicle v WHERE v.status = :status ORDER BY v.id", Vehicle.class)
                    .setParameter("status", status)
                    .getResultList();
        }
    }

    @Override
    public Vehicle save(Vehicle vehicle) {
        if (vehicle == null) {
            throw new IllegalArgumentException("Vehicle must not be null.");
        }
        if (vehicle.getCreatedAt() == null) {
            vehicle.setCreatedAt(LocalDateTime.now());
        }
        try (EntityManager em = JpaUtil.getEntityManager()) {
            EntityTransaction tx = em.getTransaction();
            try {
                tx.begin();
                Vehicle saved;
                if (vehicle.getId() == 0L) {
                    em.persist(vehicle);
                    saved = vehicle;
                } else {
                    saved = em.merge(vehicle);
                }
                tx.commit();
                return saved;
            } catch (RuntimeException ex) {
                if (tx.isActive()) tx.rollback();
                throw ex;
            }
        }
    }

    @Override
    public void delete(long id) {
        try (EntityManager em = JpaUtil.getEntityManager()) {
            EntityTransaction tx = em.getTransaction();
            try {
                tx.begin();
                Vehicle v = em.find(Vehicle.class, id);
                if (v != null) {
                    em.remove(v);
                }
                tx.commit();
            } catch (RuntimeException ex) {
                if (tx.isActive()) tx.rollback();
                throw ex;
            }
        }
    }
}
