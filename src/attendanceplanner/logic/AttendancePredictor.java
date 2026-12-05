package attendanceplanner.logic;

import attendanceplanner.exceptions.InvalidPredictionInputException;
import attendanceplanner.exceptions.InvalidScheduleException;
import attendanceplanner.model.Prediction;
import attendanceplanner.model.Subject;

/**
 * This class is responsible to calculate the future attendance possibility for
 * one subject
 */
public class AttendancePredictor {

	public static void validateGoal(double goalAttendance) throws InvalidPredictionInputException {

		if (!(goalAttendance >= 0) || !(goalAttendance <= 100)) {
			throw new InvalidPredictionInputException("Target attendance must be between 0 and 100");
		}

	}

	/**
	 * 
	 * @param subject          It is object of the Subject class containing the
	 *                         information on one specific subject
	 * @param remainingClasses It is the total number of classes left until the
	 *                         event
	 * @param goalAttendance   It is the target Attendance one is trying to achieve
	 * @throws InvalidPredictionInputException if the target is outside 0-100,
	 *                                         remaining classes is negative, or
	 *                                         there are no classes at all
	 * @return a Prediction object that contains the future planning of the subject
	 *         attendance
	 * @throws InvalidScheduleException
	 */
	public static Prediction predict(Subject subject, int remainingClasses, double goalAttendance,
			int estimatedTotalSemesterClasses)
			throws InvalidPredictionInputException {

		validateGoal(goalAttendance);

		if (remainingClasses < 0) {
			throw new InvalidPredictionInputException(
					"Remaining classes can't be negative. Is the event date in the past?");
		}

		// a is the total classes held so far
		int a = subject.getTotalClassesHeld();

		// b is the total classes the student attended till now
		int b = subject.getCurrentAttendance();

		if ((a + remainingClasses) == 0) {
			throw new InvalidPredictionInputException(
					"No classes held and none remaining, so there is nothing to predict. Check the subject's data.");
		}

		double bestPossibleAttendance = (((double) b + remainingClasses) / (a + remainingClasses)) * 100;

		// x is the total number of classes that must be attended by the end to reach
		// the target
		// (rounded up, because partial classes don't count)
		int x = (int) Math.ceil((a + remainingClasses) * goalAttendance / 100);

		if (b >= x) {

			// Already at or above the target: no more classes need to be attended
			return new Prediction(remainingClasses, 0, bestPossibleAttendance, true, goalAttendance,
					estimatedTotalSemesterClasses);

		} else if ((x - b) > remainingClasses) {

			// Even attending every remaining class isn't enough to reach the target
			return new Prediction(remainingClasses, remainingClasses, bestPossibleAttendance, false, goalAttendance,
					estimatedTotalSemesterClasses);

		} else {

			// Reachable: attend x - b of the remaining classes, the rest can be missed
			return new Prediction(remainingClasses, (x - b), bestPossibleAttendance, true, goalAttendance,
					estimatedTotalSemesterClasses);
		}
	}
}
