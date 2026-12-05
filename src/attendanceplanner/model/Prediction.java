package attendanceplanner.model;

/**
 * This class holds the information about the Prediction of attendance, and
 * performs no calculation
 */
public class Prediction {
	private final int remainingClasses;
	private final int mustAttend;

	private final double bestCasePercentage;
	private final boolean goalAchievable;

	private final double goal;

	private final int estimatedTotalSemesterClasses;

	/**
	 * Creates an immutable prediction result.
	 * 
	 * @param estimatedTotalSemesterClasses Total estimated number of classes in a
	 *                                      semester for a subject
	 * @param remainingClasses              Total number of classes left until an
	 *                                      event or a
	 *                                      specific date
	 * 
	 * @param mustAttend                    Total number of classes that must be
	 *                                      attended in
	 *                                      order to reach the desired goal, but if
	 *                                      unachievable it'll hold the remaining
	 *                                      number of
	 *                                      classes for the best possible result
	 * 
	 * @param bestCasePercentage            Stores the best case scenario
	 * 
	 * @param canAchieveGoal                whether one can achieve their desired
	 *                                      goal or not
	 */
	public Prediction(int remainingClasses, int mustAttend, double bestCasePercentage, boolean canAchieveGoal,
			double goal, int estimatedTotalSemesterClasses) {
		this.remainingClasses = remainingClasses;
		this.mustAttend = mustAttend;

		this.bestCasePercentage = bestCasePercentage;
		this.goalAchievable = canAchieveGoal;

		this.goal = goal;

		this.estimatedTotalSemesterClasses = estimatedTotalSemesterClasses;
	}

	public int getEstimatedTotalSemesterClasses() {
		return estimatedTotalSemesterClasses;
	}

	public int getEstimatedClassesToAttend() {
		return (int) Math.ceil(estimatedTotalSemesterClasses * goal / 100);
	}

	public int getRemainingClasses() {
		return remainingClasses;
	}

	public int getMustAttend() {
		return mustAttend;
	}

	/**
	 *
	 * @return maximum number of classes one can miss without changing the outcome,
	 *         Zero if goal is unachievable
	 */
	public int getCanMiss() {
		return remainingClasses - mustAttend;
	}

	public double getBestCasePercentage() {
		return bestCasePercentage;
	}

	public boolean isGoalAchievable() {
		return goalAchievable;
	}

	public double getGoal() {
		return goal;
	}
}
