package com.gtnewhorizon.gtnhlib.util;

import java.util.function.IntPredicate;

public class MathUtil {

    /// I think this does the [Math#floorMod(int, int)] thing to floats. I'm sure it's implemented *somewhere*, but I
    /// don't know where.
    public static float mod(float a, float b) {
        if (a < 0) {
            final var ret = b - (-a % b);
            return ret == b ? 0 : ret; // when -a == b, should return 0, not b
        }
        return a % b;
    }

    public static int binarySearch(int from, int to, IntPredicate condition) {
        int len = to - from;

        while (len > 0) {
            int half = len / 2;
            int middle = from + half;
            if (condition.test(middle)) {
                len = half;
            } else {
                from = middle + 1;
                len -= half + 1;
            }
        }

        return from;
    }

    public static float catmullrom(float alpha, float p0, float p1, float p2, float p3) {
        return 0.5F * (2.0F * p1 + (p2 - p0) * alpha
                + (2.0F * p0 - 5.0F * p1 + 4.0F * p2 - p3) * alpha * alpha
                + (3.0F * p1 - p0 - 3.0F * p2 + p3) * alpha * alpha * alpha);
    }

}
