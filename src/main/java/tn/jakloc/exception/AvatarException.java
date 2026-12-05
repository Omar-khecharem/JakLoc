package tn.jakloc.exception;

/**
 * Thrown when an uploaded profile picture fails validation or cannot be stored.
 */
public class AvatarException extends Exception {

    public AvatarException(String message) {
        super(message);
    }

    public AvatarException(String message, Throwable cause) {
        super(message, cause);
    }
}