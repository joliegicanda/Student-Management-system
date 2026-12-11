package lab3.exception;

public class NotFoundException extends UniversityException {

    public NotFoundException(String message) { super(message); }

    public NotFoundException(String message, Throwable cause) { super(message, cause); }
}
