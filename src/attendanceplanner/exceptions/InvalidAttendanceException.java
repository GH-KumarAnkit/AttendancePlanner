package attendanceplanner.exceptions;

/**
 * Thrown when invalid Attendance input is given like: Negative value for the
 * attendance or When total classes attended is more than the total classes held
 */
public class InvalidAttendanceException extends AttendancePlannerException {

	/**
	 * @param errMessage contains the error message for the exception
	 */
	public InvalidAttendanceException(String errMessage) {
		super(errMessage);
	}
}
