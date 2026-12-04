
package attendanceplanner.model;

import java.time.LocalDate;

import attendanceplanner.exceptions.InvalidAttendanceException;

/**
 * This "Subject" class stores the information about a particular subject like:
 * name of the subject, number of classes held for that subject, and number of
 * classes attended by the student
 * 
 * It contains a method that returns the Student's attendance percentage for the
 * particular subject
 */

public class Subject {

	private String name;
	private int currentAttendance;
	private int totalClassesHeld;
	private LocalDate asOfDate;
	
	/**
	 * Creates a subject with its attendance so far.
	 *
	 * @param name              subject name, e.g. "Mathematics"
	 * 
	 * @param currentAttendance classes attended up until so far
	 * 
	 * @param totalClassesHeld  classes held till now (must be >= attended)
	 * 
	 * @throws InvalidAttendanceException if either value is negative, or attended
	 *                                    exceeds classes held
	 */
	public Subject(String name, int currentAttendance, int totalClassesHeld, LocalDate asOfDate) throws InvalidAttendanceException {

		if (currentAttendance < 0) {
			throw new InvalidAttendanceException(
					"Classes Attendance can't be negative (got " + currentAttendance + ").");
		}

		if (totalClassesHeld < 0) {
			throw new InvalidAttendanceException(
					"Total Classes held can't be negative (got " + totalClassesHeld + ").");
		}

		if (currentAttendance > totalClassesHeld) {
			throw new InvalidAttendanceException("Classes attended (" + currentAttendance
					+ ") can't exceed classes held (" + totalClassesHeld + ")");

		}

		this.name = name;
		this.currentAttendance = currentAttendance;
		this.totalClassesHeld = totalClassesHeld;
		this.asOfDate = asOfDate;
	}

	public String getName() {
		return name;
	}

	public int getCurrentAttendance() {
		return currentAttendance;
	}

	public int getTotalClassesHeld() {
		return totalClassesHeld;
	}
	
	public LocalDate getAsOfDate() {
		return asOfDate;
	}

	/**
	 * 
	 * @return the current attendance percentage for the specified subject, 0 if no
	 *         classes held so far
	 */
	public double percentage() {
		if (totalClassesHeld == 0) {
			return 0.0;
		}
		return ((double) currentAttendance / totalClassesHeld) * 100;

	}
}
