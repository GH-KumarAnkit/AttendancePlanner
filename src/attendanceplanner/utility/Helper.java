package attendanceplanner.utility;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Locale;
import java.util.Scanner;
import java.util.Set;

import attendanceplanner.exceptions.InvalidAttendanceException;
import attendanceplanner.exceptions.InvalidPredictionInputException;
import attendanceplanner.exceptions.InvalidScheduleException;
import attendanceplanner.logic.AttendancePredictor;
import attendanceplanner.model.Subject;
import attendanceplanner.schedule.ClassSchedule;

public final class Helper {

	private Helper() {
		throw new AssertionError("Utility class");
	}

	public static String readString(Scanner sc, String message) {
		while (true) {
			System.out.print(message);
			String input = sc.nextLine().trim();

			if (input.isBlank()) {
				continue;
			} else {
				return input;
			}
		}

	}

	public static int readInt(Scanner sc, String message) {

		while (true) {

			String input = readString(sc, message);

			try {
				return Integer.parseInt(input);
			} catch (NumberFormatException e) {
				System.out.println("Invalid input for an integer: " + input);
			}
		}
	}

	public static double readDouble(Scanner sc, String message) {

		while (true) {

			String input = readString(sc, message);

			try {
				double value = Double.parseDouble(input);

				if (Double.isFinite(value)) {
					return value;
				}

				System.out.println("Please enter a finite number.");

			} catch (NumberFormatException e) {
				System.out.println("Please enter a number.");
			}
		}
	}

	public static LocalDate readDate(Scanner sc, String message) {

		while (true) {

			String input = readString(sc, message);

			try {
				return LocalDate.parse(input);
			} catch (DateTimeParseException e) {
				System.out.println("Invalid Date: " + input + ", Expected format: YYYY-MM-DD.");
			}
		}
	}

	public static String selectSubject(Scanner sc, Set<String> subjectNames, String message) {

		while (true) {

			String input = readString(sc, message).toUpperCase(Locale.ROOT);

			if (subjectNames.contains(input)) {
				return input;
			} else {
				System.out.println("Invalid subject name: " + input);
			}
		}
	}

	public static Subject readSubject(Scanner sc) throws InvalidScheduleException, InvalidAttendanceException {

		String name = selectSubject(sc, ClassSchedule.getSubjectNames(), "Enter subject name: ");

		LocalDate date = readDate(sc, "Enter the date up to which the attendance is known: ");

		int totalClassesHeld = readInt(sc, "Enter the total classes held as of " + date + " : ");
		int totalClassesAttended = readInt(sc, "Enter the total classes attended as of " + date + " : ");

		return new Subject(name, totalClassesAttended, totalClassesHeld, date);
	}

	public static boolean readIsGoalProvided(Scanner sc, String message) {

		while (true) {
			String answer = readString(sc, message);

			if (answer.equalsIgnoreCase("Y")) {
				return true;
			} else if (answer.equalsIgnoreCase("N")) {
				return false;
			} else {
				System.out.println("Invalid input! Provide either Y or N (case insensitive)");
			}

		}
	}

	public static double readGoalAttendance(Scanner sc, String message) {

		while (true) {
			try {

				double goalAttendance = readDouble(sc, message);
				AttendancePredictor.validateGoal(goalAttendance);
				return goalAttendance;

			} catch (InvalidPredictionInputException e) {
				System.out.println(e.getMessage());
			}
		}
	}
}
