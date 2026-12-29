package sort;

public class Merge {
	//여러번 작동시 heap을 차지하는 copy를 재활용하여 가비지 컬랙터 작동을 늦추게하였음
	public static <T extends Comparable<? super T>> void reculsiveSort(T[] input, T[] copy) {
		reculsiveSort(input, copy, 0, input.length - 1);
	}
	
	public static <T extends Comparable<? super T>> void reculsiveSortNoShared(T[] input) {
		T[] copy = (T[]) new Comparable[input.length];
		reculsiveSort(input, copy, 0, input.length - 1);
	}
	
	private static <T extends Comparable<? super T>> void reculsiveSort(
			T[] input, T[] copy, int lowIdx, int highIdx
	) {
		if(lowIdx >= highIdx) return;
		int midIdx = lowIdx + (highIdx - lowIdx)/2;
		reculsiveSort(input, copy, lowIdx, midIdx);
		reculsiveSort(input, copy, midIdx + 1, highIdx);
		merge(input, copy, lowIdx, midIdx, highIdx);
	}
	
	private static <T extends Comparable<? super T>> void merge(
			T[] input, T[] copy, int lowIdx, int midIdx, int highIdx
	) {
		int leftIdx = lowIdx, rightIdx = midIdx + 1, copyIdx = lowIdx;
		while(leftIdx <= midIdx && rightIdx <= highIdx) {
			if(isless(input[leftIdx], input[rightIdx])) 
				copy[copyIdx++] = input[leftIdx++];
			else 
				copy[copyIdx++] = input[rightIdx++];
		}
		while(leftIdx <= midIdx) 
			copy[copyIdx++] = input[leftIdx++];
		while(rightIdx <= highIdx)
			copy[copyIdx++] = input[rightIdx++];
		for(int idx = lowIdx; idx <= highIdx; idx++) input[idx] = copy[idx];
	}
	//stableSort
	protected static <T extends Comparable<? super T>> boolean isless(T standard, T other) {
		return standard.compareTo(other) <= 0;
	}
	
	protected static int min(int a, int b) {
		return a > b ? b : a;
	}
}
