package sportsclub.util;

import java.util.Comparator;
import java.util.List;

/**
 * Generic sorting methods (Liang, "Generics" chapter).
 * <p>
 * Used to sort the sports activities (by price, through {@code Comparable}) and
 * schedules (by day and time). The same code works for ANY type, which is the point
 * of generics: it sorts {@code SportsActivity[]}, {@code Schedule[]}, {@code Integer[]}, ...
 * <p>
 * The bound {@code E extends Comparable<? super E>} also lets us sort a {@code Swimming[]}
 * even though {@code compareTo} is defined in the superclass {@code SportsActivity}.
 */
public final class GenericSort {

    private GenericSort() {
        // utility class - no instances
    }

    /** Sorts an array in ascending natural order (selection sort). */
    public static <E extends Comparable<? super E>> void sort(E[] list) {
        for (int i = 0; i < list.length - 1; i++) {
            int minIndex = i;
            for (int j = i + 1; j < list.length; j++) {
                if (list[j].compareTo(list[minIndex]) < 0) {
                    minIndex = j;
                }
            }
            swap(list, i, minIndex);
        }
    }

    /** Sorts an array using the given comparator (selection sort). */
    public static <E> void sort(E[] list, Comparator<? super E> comparator) {
        for (int i = 0; i < list.length - 1; i++) {
            int minIndex = i;
            for (int j = i + 1; j < list.length; j++) {
                if (comparator.compare(list[j], list[minIndex]) < 0) {
                    minIndex = j;
                }
            }
            swap(list, i, minIndex);
        }
    }

    /** Sorts a list in ascending natural order (insertion sort, in place, stable). */
    public static <E extends Comparable<? super E>> void sort(List<E> list) {
        for (int i = 1; i < list.size(); i++) {
            E current = list.get(i);
            int k = i - 1;
            while (k >= 0 && list.get(k).compareTo(current) > 0) {
                list.set(k + 1, list.get(k));
                k--;
            }
            list.set(k + 1, current);
        }
    }

    /** Sorts a list using the given comparator (insertion sort, in place, stable). */
    public static <E> void sort(List<E> list, Comparator<? super E> comparator) {
        for (int i = 1; i < list.size(); i++) {
            E current = list.get(i);
            int k = i - 1;
            while (k >= 0 && comparator.compare(list.get(k), current) > 0) {
                list.set(k + 1, list.get(k));
                k--;
            }
            list.set(k + 1, current);
        }
    }

    private static <E> void swap(E[] list, int i, int j) {
        if (i != j) {
            E temp = list[i];
            list[i] = list[j];
            list[j] = temp;
        }
    }
}
