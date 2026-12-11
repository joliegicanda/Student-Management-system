package lab3.exception;

public class DataAccessException extends UniversityException {

    public DataAccessException(String message) { super(message); }

    public DataAccessException(String message, Throwable cause) { super(message, cause); }
}
