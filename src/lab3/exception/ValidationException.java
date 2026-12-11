package lab3.exception;

public class ValidationException extends UniversityException {

    public ValidationException(String message) { super(message); }

    public ValidationException(String message, Throwable cause) { super(message, cause); }
}
