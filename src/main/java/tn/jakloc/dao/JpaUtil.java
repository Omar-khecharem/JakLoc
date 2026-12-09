package tn.jakloc.dao;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

import java.util.HashMap;
import java.util.Map;

public final class JpaUtil {

    private static EntityManagerFactory emf;

    private JpaUtil() {
    }

    public static synchronized boolean init() {
        if (emf != null && emf.isOpen()) {
            return true;
        }
        try {
            Map<String, String> props = new HashMap<>();
            props.put("jakarta.persistence.jdbc.url", Database.getUrl());
            props.put("jakarta.persistence.jdbc.user", Database.getUser());
            emf = Persistence.createEntityManagerFactory("jaklocPU", props);
            return true;
        } catch (RuntimeException ex) {
            emf = null;
            return false;
        }
    }

    public static EntityManager getEntityManager() {
        if (emf == null || !emf.isOpen()) {
            throw new IllegalStateException("JPA EntityManagerFactory is not initialized.");
        }
        return emf.createEntityManager();
    }

    public static synchronized void close() {
        if (emf != null && emf.isOpen()) {
            emf.close();
        }
        emf = null;
    }
}
