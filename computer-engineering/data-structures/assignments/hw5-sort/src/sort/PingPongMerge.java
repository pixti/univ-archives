package sort;

public class PingPongMerge extends Merge {
	
	public static <T extends Comparable<? super T>> void reculsiveSort(T[] input) {
		T[] copy = input.clone(); 
		reculsiveSort(copy, input, 0, input.length - 1);
	}
	
	private static <T extends Comparable<? super T>> void reculsiveSort(
			T[] src, T[] dst, int lowIdx, int highIdx
	) {
		if(lowIdx >= highIdx) return;
		
		int midIdx = lowIdx + (highIdx - lowIdx)/2;
		reculsiveSort(dst, src, lowIdx, midIdx);
		reculsiveSort(dst, src, midIdx + 1, highIdx);
		
		if(isless(src[midIdx], src[midIdx + 1])) 
			for(int idx = lowIdx; idx <= highIdx; idx++) 
				dst[idx] = src[idx];
		else
			merge(src, dst, lowIdx, midIdx, highIdx);
	}
	
	public static <T extends Comparable<? super T>> void iterativeSort(T[] input, T[] copy) {
		T[] src = input; T[] dst = copy;
		for(int sortedSize = 1; sortedSize < input.length;  sortedSize *= 2) {
			int lowIdx = 0, nextIdx = 0;
			for(; lowIdx < input.length; lowIdx = nextIdx) {
				nextIdx = lowIdx + sortedSize*2;
				
				int midIdx = lowIdx + sortedSize - 1;
				int highIdx = min(nextIdx - 1, input.length - 1);
				
				if(midIdx >= highIdx) {
					for(int idx = lowIdx;  idx <= highIdx; idx++)
						dst[idx] = src[idx];
				}else {
					if(isless(src[midIdx], src[midIdx + 1]))
						for(int idx = lowIdx;  idx <= highIdx; idx++)
							dst[idx] = src[idx];
					else
						merge(src, dst, lowIdx, midIdx, highIdx);
				}
			}
			
			T[] temp = src;
			src = dst;
			dst = temp;
		}
		
		if(src == copy) {
			for(int idx = 0; idx < input.length; idx++) 
				input[idx] = copy[idx];
		}
	}
	
	public static <T extends Comparable<? super T>> void naturalSort(T[] input, T[] copy) {
		T[] src = input;
		T[] dst = copy;
		
		boolean merged = true;
		while(merged) {
			for(int lowIdx = 0; lowIdx < src.length; ) {
				int midIdx = lowIdx;
				for(; midIdx + 1 < input.length 
						&& isless(src[midIdx], src[midIdx + 1]); midIdx++);
				
				if(midIdx >= src.length - 1) {
					if(lowIdx != 0) {
						for(int idx = lowIdx; idx < input.length; idx++)
							dst[idx] = src[idx];
					}
					else {
						merged = false;
					}
					lowIdx = midIdx + 1;
				}else {
					int highIdx = midIdx + 1;
					for(; highIdx + 1 < src.length 
							&& isless(src[highIdx], src[highIdx + 1]); highIdx++);
					
					merge(src, dst, lowIdx, midIdx, highIdx);
					lowIdx = highIdx + 1;
				}
			}
			
			T[] temp = src;
			src = dst;
			dst = temp;
			
		}
		
		if(dst == copy) {
			for(int idx = 0; idx < input.length; idx++) 
				input[idx] = copy[idx];
		}
	}
	//호출할때마다 copy배열을 재활용하지 않고 메소드 안에서 생성해서 사용
	public static <T extends Comparable<? super T>> void naturalSort(T[] input) {
		T[] copy = (T[]) new Comparable[input.length];
		T[] src = input;
		T[] dst = copy;
		
		boolean merged = true;
		while(merged) {
			for(int lowIdx = 0; lowIdx < src.length; ) {
				int midIdx = lowIdx;
				for(; midIdx + 1 < input.length 
						&& isless(src[midIdx], src[midIdx + 1]); midIdx++);
				
				if(midIdx == src.length - 1) {
					if(lowIdx != 0) {
						for(int idx = lowIdx; idx < input.length; idx++)
							dst[idx] = src[idx];
					}
					else {
						merged = false;
					}
					break;
				}else {
					int highIdx = midIdx + 1;
					for(; highIdx + 1 < src.length 
							&& isless(src[highIdx], src[highIdx + 1]); highIdx++);
					
					merge(src, dst, lowIdx, midIdx, highIdx);
					lowIdx = highIdx + 1;
				}
			}
			T[] temp = src;
			src = dst;
			dst = temp;
		}
		if(dst == copy) {
			for(int idx = 0; idx < input.length; idx++) 
				input[idx] = copy[idx];
		}
	}
	
	private static <T extends Comparable<? super T>> void merge(
			T[] src, T[] dst, int lowIdx, int midIdx, int highIdx
	) {
		int leftIdx = lowIdx, rightIdx = midIdx + 1, copyIdx = lowIdx;
		while(leftIdx <= midIdx && rightIdx <= highIdx) {
			if(isless(src[leftIdx], src[rightIdx])) 
				dst[copyIdx++] = src[leftIdx++];
			else 
				dst[copyIdx++] = src[rightIdx++];
		}
		while(leftIdx <= midIdx) 
			dst[copyIdx++] = src[leftIdx++];
		while(rightIdx <= highIdx)
			dst[copyIdx++] = src[rightIdx++];
	}
}
