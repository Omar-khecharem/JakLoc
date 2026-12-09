package tn.jakloc.dao;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import tn.jakloc.dao.interfaces.FavoriteRepository;
import tn.jakloc.model.Favorite;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public class JpaFavoriteRepository implements FavoriteRepository {

    @Override
    public List<Favorite> findByUserId(long userId) {
        try (EntityManager em = JpaUtil.getEntityManager()) {
            return em.createQuery(
                    "SELECT f FROM Favorite f WHERE f.userId = :userId ORDER BY f.createdAt DESC, f.id DESC",
                    Favorite.class)
                    .setParameter("userId", userId)
                    .getResultList();
        }
    }

    @Override
    public Optional<Favorite> findByUserAndVehicle(long userId, long vehicleId) {
        try (EntityManager em = JpaUtil.getEntityManager()) {
            List<Favorite> list = em.createQuery(
                    "SELECT f FROM Favorite f WHERE f.userId = :userId AND f.vehicleId = :vehicleId",
                    Favorite.class)
                    .setParameter("userId", userId)
                    .setParameter("vehicleId", vehicleId)
                    .setMaxResults(1)
                    .getResultList();
            return list.isEmpty() ? Optional.empty() : Optional.of(list.get(0));
        }
    }

    @Override
    public boolean exists(long userId, long vehicleId) {
        return findByUserAndVehicle(userId, vehicleId).isPresent();
    }

    @Override
    public Favorite save(Favorite favorite) {
        if (favorite == null) {
            throw new IllegalArgumentException("Favorite must not be null.");
        }
        if (favorite.getCreatedAt() == null) {
            favorite.setCreatedAt(LocalDateTime.now());
        }
        try (EntityManager em = JpaUtil.getEntityManager()) {
            EntityTransaction tx = em.getTransaction();
            try {
                tx.begin();
                Favorite saved;
                if (favorite.getId() == 0L) {
                    em.persist(favorite);
                    saved = favorite;
                } else {
                    saved = em.merge(favorite);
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
    public void delete(long userId, long vehicleId) {
        try (EntityManager em = JpaUtil.getEntityManager()) {
            EntityTransaction tx = em.getTransaction();
            try {
                tx.begin();
                em.createQuery(
                        "DELETE FROM Favorite f WHERE f.userId = :userId AND f.vehicleId = :vehicleId")
                        .setParameter("userId", userId)
                        .setParameter("vehicleId", vehicleId)
                        .executeUpdate();
                tx.commit();
            } catch (RuntimeException ex) {
                if (tx.isActive()) tx.rollback();
                throw ex;
            }
        }
    }
}
