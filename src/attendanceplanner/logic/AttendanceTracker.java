package attendanceplanner.logic;

import java.time.LocalDate;

import attendanceplanner.exceptions.InvalidPredictionInputException;
import attendanceplanner.exceptions.InvalidScheduleException;
import attendanceplanner.exceptions.InvalidTrackerException;
import attendanceplanner.model.Prediction;
import attendanceplanner.model.Subject;
import attendanceplanner.schedule.ClassSchedule;

public class AttendanceTracker {

	/** Default attendance goal, as a percentage (85.0 means 85%, not 0.85). */
	public static final double DEFAULT_GOAL = 85.0;

	private final LocalDate eventDate;

	public AttendanceTracker(LocalDate eventDate) throws InvalidTrackerException {

		if (eventDate.isBefore(ClassSchedule.getSemStart()) || eventDate.isAfter(ClassSchedule.getSemEnd())) {
			throw new InvalidTrackerException("Event date " + eventDate + " must be between "
					+ ClassSchedule.getSemStart() + " and " + ClassSchedule.getSemEnd() + ".");
		}

		this.eventDate = eventDate;

	}

	public Prediction analyze(Subject sub)
			throws InvalidPredictionInputException, InvalidScheduleException, InvalidTrackerException {
		return analyze(sub, DEFAULT_GOAL);
	}

	public Prediction analyze(Subject sub, double goal)
			throws InvalidPredictionInputException, InvalidScheduleException, InvalidTrackerException {

		AttendancePredictor.validateGoal(goal);

		if (!ClassSchedule.getSubjectNames().contains(sub.getName())) {
			throw new InvalidTrackerException("Subject '" + sub.getName()
					+ "' is not in the schedule. Available subjects: " + ClassSchedule.getSubjectNames());
		}

		if ((sub.getAsOfDate()).isBefore(ClassSchedule.getSemStart())
				|| (sub.getAsOfDate()).isAfter(ClassSchedule.getSemEnd())) {
			throw new InvalidTrackerException("Attendance date " + sub.getAsOfDate() + " is outside the semester ("
					+ ClassSchedule.getSemStart() + " to " + ClassSchedule.getSemEnd() + ").");
		}

		if (!(sub.getAsOfDate()).isBefore(eventDate)) {
			throw new InvalidTrackerException(
					"Attendance date " + sub.getAsOfDate() + " must be before the event date " + eventDate + ".");
		}

		LocalDate start = sub.getAsOfDate().plusDays(1);

		int remainingClasses = ClassSchedule.countClasses(start, eventDate, sub.getName());
		int estimatedTotalSemesterClasses = ClassSchedule.countClasses(ClassSchedule.getSemStart(),
				ClassSchedule.getSemEnd(), sub.getName());
		return AttendancePredictor.predict(sub, remainingClasses, goal, estimatedTotalSemesterClasses);

	}
}
