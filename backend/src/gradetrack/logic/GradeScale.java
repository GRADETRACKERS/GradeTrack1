package gradetrack.logic;

import gradetrack.model.Course;

import java.util.List;

/** The school grading scale (1.00 is the highest) and the GPA formula. */
public class GradeScale {
    public static final int PASSING_MARK = 75;

    // Three arrays that go together: the same position in each array is one row of the scale.
    private static final int[] LOWEST_PERCENT = {97, 94, 91, 88, 85, 82, 79, 76, 75, 0};
    private static final double[] GRADE = {1.00, 1.25, 1.50, 1.75, 2.00, 2.25, 2.50, 2.75, 3.00, 5.00};
    private static final String[] DESCRIPTION = {"Excellent", "Excellent", "Very Good", "Very Good", "Good",
        "Good", "Satisfactory", "Passing", "Passing", "Failed"};

    /** The first row whose lowest percent is reached. */
    private static int rowOf(double percent) {
        for (int i = 0; i < LOWEST_PERCENT.length; i++) {
            if (percent >= LOWEST_PERCENT[i]) { return i; }
        }
        return LOWEST_PERCENT.length - 1;
    }

    public static double points(double percent) { return GRADE[rowOf(percent)]; }

    public static String describe(double percent) { return DESCRIPTION[rowOf(percent)]; }

    /** GPA weighted by credits, or NaN when no course has a grade yet. */
    public static double gpa(List<Course> courses) {
        double totalPoints = 0;
        double totalCredits = 0;
        for (Course c : courses) {
            Double grade = GradeCalculator.stats(c).grade;
            if (grade != null) {
                totalPoints += points(grade) * c.getCredits();
                totalCredits += c.getCredits();
            }
        }
        if (totalCredits == 0) { return Double.NaN; }
        return totalPoints / totalCredits;
    }
}
