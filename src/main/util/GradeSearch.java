package com.mycompany.schoolmanagement.util;

import com.mycompany.schoolmanagement.model.Grade;

import java.util.Comparator;
import java.util.List;

/**
 * Binary search over grades. The list must be sorted by KEY_ORDER
 * (studentId first, then courseId). IDs are compared as upper-case text.
 */
public final class GradeSearch {
    private GradeSearch() { }

    public static final Comparator<Grade> KEY_ORDER =
            Comparator.comparing(Grade::getStudentId).thenComparing(Grade::getCourseId);

    /**
     * @return the index of the matching grade, or {@code -(insertionPoint) - 1} if there is none
     *         (same convention as java.util.Collections.binarySearch).
     */
    public static int binarySearch(List<Grade> sorted, String studentId, String courseId) {
        int lo = 0, hi = sorted.size() - 1;
        while (lo <= hi) {
            int mid = (lo + hi) >>> 1;
            Grade g = sorted.get(mid);
            int c = g.getStudentId().compareTo(studentId);
            if (c == 0) c = g.getCourseId().compareTo(courseId);
            if (c == 0) return mid;
            if (c < 0) lo = mid + 1; else hi = mid - 1;
        }
        return -(lo + 1);
    }
}
