package attendanceplanner.utility;

import java.time.LocalDate;

import attendanceplanner.model.Prediction;
import attendanceplanner.model.Subject;

/**
 * This class holds a static method to print the Prediction data of one subject
 */
public class PrintPrediction {

	/**
	 * Prints a formatted summary of one subject’s attendance and its prediction to
	 * the console
	 * 
	 * @param sub        is the subject, which holds the information up until a date
	 * @param prediction holds the prediction data for a subject
	 * @param eventDate  is the date for which the user wants to know the
	 *                   prediction data
	 */
	public static void print(Subject sub, Prediction prediction, LocalDate eventDate) {

		System.out.println("Subject: " + sub.getName());
		System.out.println("\t\tEstimated classes in the semester*: " + prediction.getEstimatedTotalSemesterClasses());
		System.out.println("\t\tEstimated classes to attend in the semester*: " + prediction.getEstimatedClassesToAttend());
		System.out.println("\t\t* Estimates for the whole semester; actual numbers may differ due to extra classes or unannounced holidays.\n");
		System.out.println("\tAs of date: " + sub.getAsOfDate() + " :");
		System.out.println("\t\tTotal classes held: " + sub.getTotalClassesHeld());
		System.out.println("\t\tTotal classes attended: " + sub.getCurrentAttendance());
		System.out.printf("\t\tCurrent attendance: %.2f%%\n\n", sub.percentage());

		System.out.print("\tEvent Date: " + eventDate + ",\t");
		System.out.printf("Goal attendance: %.2f%%\n", prediction.getGoal());
		System.out.println("\t\tClasses Remaining: " + prediction.getRemainingClasses());
		System.out.printf("\t\tBest case attendance scenario: %.2f%%\n", prediction.getBestCasePercentage());

		if (prediction.isGoalAchievable()) {
			System.out.printf("\t\tThe goal of %.2f%% is achievable\n", prediction.getGoal());
			System.out.println("\t\tNumber of classes you need to attend: " + prediction.getMustAttend());
			System.out.println("\t\tNumber of classes that can be missed without changing the outcome: "
					+ prediction.getCanMiss());
		} else {
			System.out.printf("\t\tThe goal of %.2f%% is not achievable\n", prediction.getGoal());
		}

		System.out.print(
				"\n------------------------------------------------------------------------------------------------\n");
	}
}
