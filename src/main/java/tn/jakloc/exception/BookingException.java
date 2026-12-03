package tn.jakloc.exception;

/**
 * Raised when a booking request breaks a business rule (invalid dates,
 * unavailable vehicle, overlapping reservation, ...). Messages are user-safe
 * and can be displayed directly on the booking page.
 */
public class BookingException extends Exception {

    private static final long serialVersionUID = 1L;

    public BookingException(String message) {
        super(message);
    }
}
