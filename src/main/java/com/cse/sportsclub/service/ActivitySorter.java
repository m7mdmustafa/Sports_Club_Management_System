package com.cse.sportsclub.service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

/**
 * Generic sorting helper.
 *
 * <p>The project statement requires the bold objects (sports activities) to be
 * sorted with a generic sort method. Every method here is generic and bounded
 * by {@code Comparable}, so the same code sorts members, coaches, activities or
 * any future entity without a single cast.</p>
 */
public final class ActivitySorter {

    private ActivitySorter() {
        // utility class
    }

    /**
     * Returns a new list ordered by the natural ordering of {@code T}.
     *
     * @param <T> element type, which must be comparable to itself
     * @param items the source list, left untouched
     */
    public static <T extends Comparable<? super T>> List<T> sort(List<T> items) {
        Objects.requireNonNull(items, "items must not be null");
        List<T> copy = new ArrayList<>(items);
        Collections.sort(copy);
        return copy;
    }

    /**
     * Returns a new list ordered by the supplied comparator.
     *
     * @param <T> element type
     * @param items the source list, left untouched
     * @param order the comparison rule
     */
    public static <T> List<T> sort(List<T> items, Comparator<? super T> order) {
        Objects.requireNonNull(items, "items must not be null");
        Objects.requireNonNull(order, "order must not be null");
        List<T> copy = new ArrayList<>(items);
        copy.sort(order);
        return copy;
    }

    /**
     * Binary search on an already sorted list, returning the index or a
     * negative insertion point.
     */
    public static <T extends Comparable<? super T>> int indexOf(List<T> sorted, T key) {
        return Collections.binarySearch(sorted, key);
    }
}
