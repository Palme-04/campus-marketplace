package at.ac.tuwien.sepr.groupphase.backend.exception;

public class UserAlreadyTakenException extends RuntimeException {

    public UserAlreadyTakenException() {
    }

    public UserAlreadyTakenException(String message) {
        super(message);
    }


    public UserAlreadyTakenException(String message, Throwable cause) {
        super(message, cause);
    }

    public UserAlreadyTakenException(Exception e) {
        super(e);
    }
}
