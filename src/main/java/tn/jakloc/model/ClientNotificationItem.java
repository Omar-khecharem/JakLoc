package tn.jakloc.model;

public class ClientNotificationItem {
    private final long bookingId;
    private final String vehicleName;
    private final String status;
    private final String statusLabel;
    private final String message;

    public ClientNotificationItem(long bookingId, String vehicleName, String status, String statusLabel, String message) {
        this.bookingId = bookingId;
        this.vehicleName = vehicleName;
        this.status = status;
        this.statusLabel = statusLabel;
        this.message = message;
    }

    public long getBookingId() { return bookingId; }
    public String getVehicleName() { return vehicleName; }
    public String getStatus() { return status; }
    public String getStatusLabel() { return statusLabel; }
    public String getMessage() { return message; }
}