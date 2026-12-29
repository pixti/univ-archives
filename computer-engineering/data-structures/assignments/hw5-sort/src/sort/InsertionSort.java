package sort;

public class InsertionSort {
    public static <T extends Comparable<T>> void sort(T[] arr) {
        int size = arr.length;

        for (int curr = 1; curr < size; curr++) {
            T target = arr[curr];
            int prev = curr - 1;

            while (prev >= 0 && isless(target, arr[prev])) {
                arr[prev + 1] = arr[prev];
                prev--;
            }

            arr[prev + 1] = target;
        }
    }

    private static <T extends Comparable<T>> boolean isless(T val1, T val2) {
        return val1.compareTo(val2) < 0;
    }
}