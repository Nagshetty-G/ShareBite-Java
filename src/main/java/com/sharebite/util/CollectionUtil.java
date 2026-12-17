package com.sharebite.util;

import java.util.*;
import java.util.function.Predicate;

/**
 * Demonstrates Generics, Iterator, HashSet, TreeMap, and Collections utility methods.
 */
public final class CollectionUtil {

    private CollectionUtil() {}

    /** Generic utility method filtering any list with an explicit Iterator. */
    public static <T> List<T> filterWithIterator(List<T> items, Predicate<T> predicate) {
        List<T> result = new ArrayList<>();
        Iterator<T> it = items.iterator();
        while (it.hasNext()) {
            T item = it.next();
            if (predicate.test(item)) {
                result.add(item);
            }
        }
        return Collections.unmodifiableList(result);
    }

    /** Deduplicates items preserving sorted order via HashSet + TreeMap/Collections. */
    public static Set<String> uniqueSortedLabels(Collection<String> raw) {
        Set<String> unique = new HashSet<>(raw);
        return new TreeSet<>(unique);
    }
}
