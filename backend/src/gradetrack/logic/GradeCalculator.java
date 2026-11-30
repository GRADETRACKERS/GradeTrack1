package gradetrack.logic;

import gradetrack.exception.InvalidInputException;
import gradetrack.exception.TargetTooLowException;
import gradetrack.model.Course;

/** All grade calculations. */
public class GradeCalculator {

    /** The running grade of a course. */
    public static class Stats {
        public double gradedWeight;   // weight of the categories that already have scores
        public double totalWeight;    // weight of all categories
        public double earned;         // points earned out of totalWeight
        public Double grade;          // percent over the graded part, null when nothing is graded

        public double gradedPercent() {   // how much of the course is already graded
            if (totalWeight > 0) { return gradedWeight / totalWeight * 100; }
            return 0;
        }
    }

    public static Stats stats(Course c) {
        Stats s = new Stats();
        for (String category : c.categories()) {
            double weight = c.getWeight(category);
            double[] t = c.totals(category);   // t[0] = score, t[1] = total possible
            s.totalWeight += weight;
            if (t[1] > 0) {
                s.gradedWeight += weight;
                s.earned += t[0] / t[1] * weight;
            }
        }
        if (s.gradedWeight > 0) { s.grade = s.earned / s.gradedWeight * 100; }
        return s;
    }

    /** The four possible answers to "what do I need on the rest of the course?". */
    public enum Kind { ALL_GRADED, SECURED, IMPOSSIBLE, NEEDED }

    public static class TargetResult {
        public Kind kind;
        public double needed;         // average % needed on the ungraded work
        public double earned;         // points earned so far
        public double totalWeight;
        public double ungraded;       // % of the course still ungraded
        public double bestPossible;   // final % if every remaining item is perfect
    }

    /** Throws TargetTooLowException below the passing mark, and InvalidInputException for any other unusable target. */
    public static TargetResult target(Course c, double target) throws InvalidInputException {
        if (Double.isNaN(target)) { throw new InvalidInputException("Enter a target grade to see what you need."); }
        if (target < GradeScale.PASSING_MARK) { throw new TargetTooLowException(GradeScale.PASSING_MARK); }
        if (target > 100) { throw new InvalidInputException("Target grade can\u2019t be more than 100."); }
        Stats s = stats(c);
        if (s.totalWeight <= 0) { throw new InvalidInputException("Set the category weights for this course first."); }

        TargetResult r = new TargetResult();
        r.earned = s.earned;
        r.totalWeight = s.totalWeight;
        double remaining = s.totalWeight - s.gradedWeight;
        if (remaining <= 0) {
            r.kind = Kind.ALL_GRADED;
            r.bestPossible = s.earned / s.totalWeight * 100;
            return r;
        }
        r.ungraded = remaining / s.totalWeight * 100;
        r.bestPossible = (s.earned + remaining) / s.totalWeight * 100;
        r.needed = (target / 100 * s.totalWeight - s.earned) / remaining * 100;
        if (r.needed <= 0) {
            r.kind = Kind.SECURED;
        } else if (r.needed > 100) {
            r.kind = Kind.IMPOSSIBLE;
        } else {
            r.kind = Kind.NEEDED;
        }
        return r;
    }
}
