package attendanceplanner.exceptions;

/**
 * This exception class is to catch exception that are caused in Prediction
 * input such as a target of > 100%, negative remaining (event before the
 * current date), and so on
 */
public class InvalidPredictionInputException extends AttendancePlannerException {

	/**
	 * @param errMessage contain the error message
	 */
	public InvalidPredictionInputException(String errMessage) {
		super(errMessage);
	}
}