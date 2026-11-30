package com.mycompany.schoolmanagement.util;

import java.util.Comparator;
import java.util.List;

/** Stable merge sort, O(n log n). Used to order student names, course lists and rankings. */
public final class MergeSort {
    private MergeSort() { }

    public static <T> void sort(List<T> list, Comparator<? super T> cmp) {
        int n = list.size();
        if (n < 2) return;
        @SuppressWarnings("unchecked")
        T[] a = (T[]) list.toArray();
        T[] tmp = a.clone();
        sort(a, tmp, 0, n - 1, cmp);
        for (int i = 0; i < n; i++) list.set(i, a[i]);
    }

    private static <T> void sort(T[] a, T[] tmp, int lo, int hi, Comparator<? super T> cmp) {
        if (lo >= hi) return;
        int mid = (lo + hi) >>> 1;
        sort(a, tmp, lo, mid, cmp);
        sort(a, tmp, mid + 1, hi, cmp);
        int i = lo, j = mid + 1, k = lo;
        while (i <= mid && j <= hi) tmp[k++] = cmp.compare(a[j], a[i]) < 0 ? a[j++] : a[i++];
        while (i <= mid) tmp[k++] = a[i++];
        while (j <= hi) tmp[k++] = a[j++];
        for (k = lo; k <= hi; k++) a[k] = tmp[k];
    }
}
