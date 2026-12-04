package attendanceplanner.exceptions;

/**
 * Base class for all custom exceptions in AttendancePlanner.
 * Abstract so that only specific errors (invalid attendance, invalid
 * prediction input, invalid schedule) can be thrown. This also lets
 * callers catch every project error with a single catch block.
 */
public abstract class AttendancePlannerException extends Exception {

    protected AttendancePlannerException(String message) {
        super(message);
    }
}
