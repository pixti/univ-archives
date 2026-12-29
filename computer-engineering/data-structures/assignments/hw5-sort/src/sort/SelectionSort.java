package sort;

public class SelectionSort {
    public static <T extends Comparable<T>> void sort(T[] arr) {
        int size = arr.length;

        for (int curr = 0; curr < size - 1; curr++) {
            int minIdx = curr;

            for (int next = curr + 1; next < size; next++) {
                if (isless(arr[next], arr[minIdx])) {
                    minIdx = next;
                }
            }

            if (minIdx != curr) {
                swap(arr, curr, minIdx);
            }
        }
    }

    private static <T extends Comparable<T>> boolean isless(T val1, T val2) {
        return val1.compareTo(val2) < 0;
    }

    private static <T> void swap(T[] arr, int idx1, int idx2) {
        T temp = arr[idx1];
        arr[idx1] = arr[idx2];
        arr[idx2] = temp;
    }
}