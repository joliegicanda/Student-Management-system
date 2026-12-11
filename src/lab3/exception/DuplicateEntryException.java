package lab3.exception;

public class DuplicateEntryException extends UniversityException {

    public DuplicateEntryException(String message) { super(message); }

    public DuplicateEntryException(String message, Throwable cause) { super(message, cause); }
}
