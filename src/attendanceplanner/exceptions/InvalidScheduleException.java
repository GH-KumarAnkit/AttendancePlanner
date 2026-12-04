package attendanceplanner.exceptions;

/**
 * This exception class is for when some exception occurs in the class --
 * ClassSchedule
 * 
 * This is thrown when: 
 * The subject name is not in the schedule 
 * A subject is added more than once 
 * The start date is not in between semester start date and semester end date 
 * The event date lies before or after semester start date and semester end date
 */
public class InvalidScheduleException extends AttendancePlannerException {

	/**
	 * @param errMessage contain the error message
	 */
	public InvalidScheduleException(String errMessage) {
		super(errMessage);
	}

}