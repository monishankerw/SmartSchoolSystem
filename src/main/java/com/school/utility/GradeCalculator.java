package com.school.utility;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** CBSE-style nine-point grading on percentage. */
public final class GradeCalculator {

    private GradeCalculator() {
    }

    public static BigDecimal percentage(BigDecimal obtained, BigDecimal max) {
        if (obtained == null || max == null || max.signum() == 0) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
        return obtained.multiply(BigDecimal.valueOf(100)).divide(max, 2, RoundingMode.HALF_UP);
    }

    public static String grade(BigDecimal percentage) {
        double p = percentage == null ? 0 : percentage.doubleValue();
        if (p >= 91) {
            return "A1";
        } else if (p >= 81) {
            return "A2";
        } else if (p >= 71) {
            return "B1";
        } else if (p >= 61) {
            return "B2";
        } else if (p >= 51) {
            return "C1";
        } else if (p >= 41) {
            return "C2";
        } else if (p >= 33) {
            return "D";
        }
        return "E";
    }
}
