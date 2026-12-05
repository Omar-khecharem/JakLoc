package tn.jakloc.model;

public enum BookingStatus {
    PENDING("Pending confirmation", "pending",
            "We received your request. It is waiting for confirmation from the JakLoc team."),
    CONFIRMED("Confirmed", "confirmed",
            "Your booking is confirmed. Bring your documents at pickup."),
    ACTIVE("In progress", "active",
            "This rental is currently active."),
    COMPLETED("Completed", "completed",
            "This rental has been completed."),
    CANCELLED("Cancelled", "cancelled",
            "This booking was cancelled."),
    REJECTED("Rejected", "rejected",
            "This booking request was declined.");

    private final String label;
    private final String cssClass;
    private final String description;

    BookingStatus(String label, String cssClass, String description) {
        this.label = label;
        this.cssClass = cssClass;
        this.description = description;
    }

    public String getLabel() {
        return label;
    }

    public String getCssClass() {
        return cssClass;
    }

    public String getDescription() {
        return description;
    }

    public boolean isCancellable() {
        return this == PENDING || this == CONFIRMED;
    }
}
