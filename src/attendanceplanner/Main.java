package attendanceplanner;

import java.time.LocalDate;
import java.util.Scanner;

import attendanceplanner.exceptions.AttendancePlannerException;
import attendanceplanner.logic.AttendanceTracker;
import attendanceplanner.model.Prediction;
import attendanceplanner.model.Subject;
import attendanceplanner.schedule.ClassSchedule;
import attendanceplanner.utility.Helper;
import attendanceplanner.utility.PrintPrediction;

public class Main {

	public static void main(String[] args) {

		try (Scanner sc = new Scanner(System.in)) {

			AttendanceTracker tracker = null;
			LocalDate eventDate = null;
			while (tracker == null) {
				try {
					eventDate = Helper.readDate(sc, "Enter the event date: ");
					tracker = new AttendanceTracker(eventDate);
				} catch (AttendancePlannerException e) {
					System.out.println("Error: " + e.getMessage());
				}
			}
			
			boolean isGoalProvided = Helper.readIsGoalProvided(sc, "Do you want to provide a custom goal attendance? Y/N: ");

			double goalAttendance = 0;
			if (isGoalProvided) {

				goalAttendance = Helper.readGoalAttendance(sc, "Enter the goal attendance (in percentage): ");
			}
			
			System.out.println("Available Subjects:");
			for (String name : ClassSchedule.getSubjectNames()) {
				System.out.println(name);

			}

			boolean running = true;
			while (running) {

				// print the two options, read the choice
				// switch: 1 -> predict one subject, 2 -> running = false, default -> invalid
				// choice message
				System.out.println("Choices: ");
				System.out.println("   1. Predict a subject.");
				System.out.println("   2. Exit");

				int ch = Helper.readInt(sc, "Enter your choice: ");

				switch (ch) {
				case 1:

					try {
						Subject sub = Helper.readSubject(sc);

						Prediction predict;
						if (isGoalProvided) {
							predict = tracker.analyze(sub, goalAttendance);
						} else {
							predict = tracker.analyze(sub);
						}

						PrintPrediction.print(sub, predict, eventDate);

					} catch (AttendancePlannerException e) {
						System.out.println("Error: " + e.getMessage());
					}

					break;

				case 2:
					System.out.println("Exiting....");
					running = false;
					break;

				default:
					System.out.println("Enter a valid choice 1 or 2.");
				}

			}
		}
	}
}