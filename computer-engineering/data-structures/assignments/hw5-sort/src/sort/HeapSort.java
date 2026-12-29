package sort;

import utility.MyQueue;

public class HeapSort {

    // Max Heap Sort 
    public static <T extends Comparable<T>> void maxHeapSort(T[] arr) {
        if (arr.length <= 1) return;

        for (int parentIdx = arr.length / 2 - 1; parentIdx >= 0; parentIdx--) {
            downheapMax(arr, parentIdx, arr.length);
        }

        for (int leafIdx = arr.length - 1; leafIdx > 0; leafIdx--) {
            swap(arr, 0, leafIdx);
            downheapMax(arr, 0, leafIdx);
        }
    }

    private static <T extends Comparable<T>> void downheapMax(T[] arr, int parentIdx, int heapSize) {
    	boolean isCont = true;
    	for(int childIdx = 2*parentIdx + 1
    		; isCont && childIdx < heapSize; childIdx = 2*parentIdx + 1) {
    		
    		if (childIdx + 1 < heapSize && isless(arr[childIdx], arr[childIdx + 1])) {
                childIdx++;
            }
    		
            if(isless(arr[parentIdx], arr[childIdx])) {
            	swap(arr, parentIdx, childIdx);
            	parentIdx = childIdx;
            }else {
            	isCont = false;
            }
    	}
    }

    // Min Heap Sort 
    public static <T extends Comparable<T>> void minHeapSort(T[] arr) {
        if (arr.length <= 1) return;
        
        MyQueue<T> queue = new MyQueue<>();
        
        for (int parentIdx = arr.length / 2 - 1; parentIdx >= 0; parentIdx--) {
            downheapMin(arr, parentIdx, arr.length);
        }
        
        for (int leafIdx = arr.length - 1; leafIdx >= 0; leafIdx--) {
            swap(arr, 0, leafIdx);
            queue.enqueue(arr[leafIdx]);
            downheapMin(arr, 0, leafIdx);
        }
        
        int idx = 0;
        for(T item : queue) {
        	 arr[idx++] = item;
        }
    }

    private static <T extends Comparable<T>> void downheapMin(T[] arr, int parentIdx, int heapSize) {
    	boolean isCont = true;
    	for(int childIdx = 2*parentIdx + 1
    		; isCont && childIdx < heapSize; childIdx = 2*parentIdx + 1) {
    		
    		if (childIdx + 1 < heapSize && !isless(arr[childIdx], arr[childIdx + 1])) {
                childIdx++;
            }
    		
            if(!isless(arr[parentIdx], arr[childIdx])) {
            	swap(arr, parentIdx, childIdx);
            	parentIdx = childIdx;
            }else {
            	isCont = false;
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