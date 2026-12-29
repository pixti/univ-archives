package sort;

public class BubbleSort {
    public static <T extends Comparable<T>> void generalSort(T[] arr) {
        int size = arr.length;

        for (int sortedSize = 0; sortedSize < size; sortedSize++) {
            for (int currIdx = 0; currIdx + 1 < size - sortedSize; currIdx++) {
                if (isless(arr[currIdx + 1], arr[currIdx])) 
                    swap(arr, currIdx, currIdx + 1);
            }
        }
    }
    
    public static <T extends Comparable<T>> void sortedCheckSort(T[] arr) {
    	int size = arr.length;
    	
    	boolean swapped = true;
    	for (int sortedSize = 0; swapped && sortedSize < size; sortedSize++) {
    		swapped = false;
    		for (int currIdx = 0; currIdx + 1 < size - sortedSize; currIdx++) {
    			if (isless(arr[currIdx + 1], arr[currIdx])) {
    				swap(arr, currIdx, currIdx + 1);
    				swapped = true;
    			}
    			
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