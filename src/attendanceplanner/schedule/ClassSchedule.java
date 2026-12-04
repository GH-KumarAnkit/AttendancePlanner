package attendanceplanner.schedule;

import java.io.IOException;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import attendanceplanner.exceptions.InvalidFileReaderException;
import attendanceplanner.exceptions.InvalidScheduleException;
import attendanceplanner.io.ScheduleAndDatesFileReader;

/**
 * This class contains the schedule of each subject and dates when no classes
 * will be held such as holidays, exams or events
 * 
 * It contain a method "countClasses" which counts the number of classes held
 * between two dates
 */
public final class ClassSchedule {

	private static final LocalDate SEM_START = LocalDate.of(2026, 9, 7);
	private static final LocalDate SEM_END = LocalDate.of(2026, 12, 30);

	private static final Map<String, Map<DayOfWeek, Integer>> SCHEDULE;
	private static final Set<LocalDate> NO_CLASS_DATES;

	static {
		try {
			SCHEDULE = ScheduleAndDatesFileReader.loadSchedule();
			NO_CLASS_DATES = ScheduleAndDatesFileReader.loadNoClassDates();
		} catch (InvalidFileReaderException | IOException e) {
			throw new ExceptionInInitializerError(e);
		}
	}

	private ClassSchedule() {
		throw new AssertionError("Utility class, do not instantiate.");
	}

	public static LocalDate getSemStart() {
		return SEM_START;
	}

	public static LocalDate getSemEnd() {
		return SEM_END;
	}

	/**
	 * This method is responsible for counting the number of classes held for a
	 * subject from "start" to "end" dates (inclusive of both)
	 * 
	 * @param start It is the starting date from which we need to count the number
	 *              of classes that will held in future
	 * @param end   It is the end date up until which we need to count the number of
	 *              classes that will held in future
	 * @param name  It is the name of the subject
	 * @return It return the total number of classes that will be held form start
	 *         date to end date for a subject
	 * @throws InvalidScheduleException This exception is thrown when, start date or
	 *                                  end date is after the semester end or before
	 *                                  semester start, start date is after end
	 *                                  date, The name of the subject is not in the
	 *                                  schedule
	 */
	public static int countClasses(LocalDate start, LocalDate end, String name) throws InvalidScheduleException {
		if (start.isAfter(SEM_END) || start.isBefore(SEM_START)) {
			throw new InvalidScheduleException("Invalid start date.");
		}

		if (end.isAfter(SEM_END) || end.isBefore(SEM_START)) {
			throw new InvalidScheduleException("Invalid end date.");
		}

		if (start.isAfter(end)) {
			throw new InvalidScheduleException("Start date can't be after end date.");
		}

		if (!SCHEDULE.containsKey(name)) {
			throw new InvalidScheduleException("Invalid subject name.");
		}

		Map<DayOfWeek, Integer> subjectSchedule = SCHEDULE.get(name);

		int noOfClasses = 0;

		for (LocalDate d = start; !d.isAfter(end); d = d.plusDays(1)) {
			if (NO_CLASS_DATES.contains(d)) {
				continue;
			}

			DayOfWeek today = d.getDayOfWeek();

			noOfClasses += subjectSchedule.getOrDefault(today, 0);
		}

		return noOfClasses;
	}
	
	/**
	 * @return a set of all the names of the subject
	 */
	public static Set<String> getSubjectNames() {
		return new HashSet<>(SCHEDULE.keySet());
	}

}
