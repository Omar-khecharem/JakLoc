package tn.jakloc.model;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * Link between a client and a saved vehicle. A user can save a vehicle once.
 */
public class Favorite implements Serializable {

    private static final long serialVersionUID = 1L;

    private long id;
    private long userId;
    private long vehicleId;
    private LocalDateTime createdAt;

    public Favorite() {
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public long getVehicleId() {
        return vehicleId;
    }

    public void setVehicleId(long vehicleId) {
        this.vehicleId = vehicleId;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
