package tn.jakloc.service;

import tn.jakloc.dao.interfaces.FavoriteRepository;
import tn.jakloc.dao.interfaces.VehicleRepository;
import tn.jakloc.model.Favorite;
import tn.jakloc.model.Vehicle;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Business logic for saved vehicles: idempotent add/remove, membership lookups
 * and resolving favorite vehicles for the client pages.
 */
public class FavoriteService {

    private final FavoriteRepository favoriteRepository;
    private final VehicleRepository vehicleRepository;

    public FavoriteService(FavoriteRepository favoriteRepository,
            VehicleRepository vehicleRepository) {
        this.favoriteRepository = favoriteRepository;
        this.vehicleRepository = vehicleRepository;
    }

    /**
     * Returns the user's favorite vehicles, newest favorite first. Vehicles
     * that no longer exist are skipped.
     */
    public List<Vehicle> listForUser(long userId) {
        if (userId <= 0L) {
            return List.of();
        }
        List<Vehicle> vehicles = new ArrayList<>();
        for (Favorite favorite : favoriteRepository.findByUserId(userId)) {
            vehicleRepository.findById(favorite.getVehicleId())
                    .ifPresent(vehicles::add);
        }
        return vehicles;
    }

    /**
     * Returns the ids of the user's favorite vehicles, for marking catalogue
     * cards without a query per card.
     */
    public Set<Long> vehicleIdsForUser(long userId) {
        if (userId <= 0L) {
            return Set.of();
        }
        Set<Long> ids = new LinkedHashSet<>();
        for (Favorite favorite : favoriteRepository.findByUserId(userId)) {
            ids.add(favorite.getVehicleId());
        }
        return ids;
    }

    public boolean isFavorite(long userId, long vehicleId) {
        return userId > 0L && vehicleId > 0L
                && favoriteRepository.exists(userId, vehicleId);
    }

    /**
     * Saves a vehicle for the user. Returns {@code true} when a new favorite
     * was created, {@code false} when it was already saved or invalid.
     */
    public boolean add(long userId, long vehicleId) {
        if (userId <= 0L || vehicleId <= 0L) {
            return false;
        }
        if (favoriteRepository.exists(userId, vehicleId)) {
            return false;
        }
        if (vehicleRepository.findById(vehicleId).isEmpty()) {
            return false;
        }

        Favorite favorite = new Favorite();
        favorite.setUserId(userId);
        favorite.setVehicleId(vehicleId);
        favorite.setCreatedAt(LocalDateTime.now());
        favoriteRepository.save(favorite);
        return true;
    }

    /**
     * Removes a vehicle from the user's favorites. Returns {@code true} when a
     * favorite was actually removed.
     */
    public boolean remove(long userId, long vehicleId) {
        if (userId <= 0L || vehicleId <= 0L) {
            return false;
        }
        if (!favoriteRepository.exists(userId, vehicleId)) {
            return false;
        }
        favoriteRepository.delete(userId, vehicleId);
        return true;
    }
}
