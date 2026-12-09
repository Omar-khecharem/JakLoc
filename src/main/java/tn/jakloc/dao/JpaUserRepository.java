package tn.jakloc.dao;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.PersistenceException;
import tn.jakloc.dao.interfaces.UserRepository;
import tn.jakloc.exception.DuplicateEmailException;
import tn.jakloc.model.User;
import tn.jakloc.util.ValidationUtil;

import java.util.List;
import java.util.Optional;

public class JpaUserRepository implements UserRepository {

    @Override
    public Optional<User> findById(long id) {
        try (EntityManager em = JpaUtil.getEntityManager()) {
            return Optional.ofNullable(em.find(User.class, id));
        }
    }

    @Override
    public Optional<User> findByEmail(String email) {
        String normalized = ValidationUtil.normalizeEmail(email);
        if (normalized == null || normalized.isEmpty()) {
            return Optional.empty();
        }
        try (EntityManager em = JpaUtil.getEntityManager()) {
            List<User> list = em.createQuery(
                    "SELECT u FROM User u WHERE LOWER(u.email) = :email", User.class)
                    .setParameter("email", normalized)
                    .setMaxResults(1)
                    .getResultList();
            return list.isEmpty() ? Optional.empty() : Optional.of(list.get(0));
        }
    }

    @Override
    public List<User> findAll() {
        try (EntityManager em = JpaUtil.getEntityManager()) {
            return em.createQuery("SELECT u FROM User u ORDER BY u.id", User.class)
                    .getResultList();
        }
    }

    @Override
    public boolean existsByEmail(String email) {
        return findByEmail(email).isPresent();
    }

    @Override
    public User save(User user) throws DuplicateEmailException {
        if (user == null) {
            throw new IllegalArgumentException("User must not be null.");
        }
        user.setEmail(ValidationUtil.normalizeEmail(user.getEmail()));
        try (EntityManager em = JpaUtil.getEntityManager()) {
            EntityTransaction tx = em.getTransaction();
            try {
                tx.begin();
                User saved;
                if (user.getId() == 0L) {
                    em.persist(user);
                    saved = user;
                } else {
                    saved = em.merge(user);
                }
                tx.commit();
                return saved;
            } catch (PersistenceException ex) {
                if (tx.isActive()) tx.rollback();
                throw new DuplicateEmailException("An account with this email already exists.");
            } catch (RuntimeException ex) {
                if (tx.isActive()) tx.rollback();
                throw ex;
            }
        }
    }

    @Override
    public void updateAvatar(long userId, String avatarFilename) {
        try (EntityManager em = JpaUtil.getEntityManager()) {
            EntityTransaction tx = em.getTransaction();
            try {
                tx.begin();
                em.createQuery("UPDATE User u SET u.avatarFilename = :avatar WHERE u.id = :id")
                        .setParameter("avatar", avatarFilename)
                        .setParameter("id", userId)
                        .executeUpdate();
                tx.commit();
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
                User u = em.find(User.class, id);
                if (u != null) {
                    em.remove(u);
                }
                tx.commit();
            } catch (RuntimeException ex) {
                if (tx.isActive()) tx.rollback();
                throw ex;
            }
        }
    }
}
