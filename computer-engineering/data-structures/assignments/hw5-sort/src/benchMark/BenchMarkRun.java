package benchMark;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedList;

import sort.*;

public class BenchMarkRun {
	public static void main(String[] args) {
		/*
		// Arrays.sort
		SortBenchMarkRegistry.arrSortBenchMark(
				"ArraysSort",
				Arrays::sort, Arrays::sort, Arrays::sort, Arrays::sort
		);
*/
		// LinkedList _Collections.sort
		SortBenchMarkRegistry.listBenchMark(
				"LinkedListSort",
				LinkedList::new, LinkedList::new, LinkedList::new, LinkedList::new
		);
		
		// ArrayList _Collections.sort vs Arrays.sort
		SortBenchMarkRegistry.listBenchMark(
				"ArrayListSort",
				ArrayList::new, ArrayList::new, ArrayList::new, ArrayList::new
		);
	/*	
		// SelectionSort
		SortBenchMarkRegistry.arrSortBenchMark(
				"Selection",
				SelectionSort::sort, SelectionSort::sort, 
				SelectionSort::sort, SelectionSort::sort
		);
		
		// GeneralBubbleSort
		SortBenchMarkRegistry.arrSortBenchMark(
				"GeneralbubbleSort",
				BubbleSort::generalSort, BubbleSort::generalSort, 
				BubbleSort::generalSort, BubbleSort::generalSort
		);
		
		// SortedCheckBubbleSort
		SortBenchMarkRegistry.arrSortBenchMark(
				"SortedCheckBubbleSort",
				BubbleSort::sortedCheckSort, BubbleSort::sortedCheckSort,
				BubbleSort::sortedCheckSort, BubbleSort::sortedCheckSort
		);

		// InsertionSort
		SortBenchMarkRegistry.arrSortBenchMark(
				"InsertionSort",
				InsertionSort::sort, InsertionSort::sort,
				InsertionSort::sort, InsertionSort::sort
		);

		// MaxHeapSort
		SortBenchMarkRegistry.arrSortBenchMark(
				"MaxHeapSort",
				HeapSort::maxHeapSort, HeapSort::maxHeapSort,
				HeapSort::maxHeapSort, HeapSort::maxHeapSort
		);

		// MinHeapSort
		SortBenchMarkRegistry.arrSortBenchMark(
				"MinHeapSort",
				HeapSort::minHeapSort, HeapSort::minHeapSort,
				HeapSort::minHeapSort, HeapSort::minHeapSort
		);

		// RecursiveQuickSort
		SortBenchMarkRegistry.arrSortBenchMark(
				"RecursiveQuickSort",
				QuickSort::recursiveSort, QuickSort::recursiveSort,
				QuickSort::recursiveSort, QuickSort::recursiveSort
		);

		// RecursiveQuickMedianSort
		SortBenchMarkRegistry.arrSortBenchMark(
				"RecursiveQuickMedianSort",
				QuickSort::recursiveSortMedianOfThree,
				QuickSort::recursiveSortMedianOfThree,
				QuickSort::recursiveSortMedianOfThree,
				QuickSort::recursiveSortMedianOfThree
		);

		// IterativeQuickMedianSort
		SortBenchMarkRegistry.arrSortBenchMark(
				"IterativeQuickMedianSort",
				QuickSort::iterativeSortMedianOfThree,
				QuickSort::iterativeSortMedianOfThree,
				QuickSort::iterativeSortMedianOfThree,
				QuickSort::iterativeSortMedianOfThree
		);

		// DownGradeIterativeQuickMedianSort
		SortBenchMarkRegistry.arrSortBenchMark(
				"DownGradeIterativeQuickMedianSort",
				QuickSort::downGradeIterativeSortMedianOfThree,
				QuickSort::downGradeIterativeSortMedianOfThree,
				QuickSort::downGradeIterativeSortMedianOfThree,
				QuickSort::downGradeIterativeSortMedianOfThree
		);

		// RecursiveMergeSort
		SortBenchMarkRegistry.sortWithAuxBenchMark(
				"RecursiveMergeSort",
				Merge::reculsiveSort, Merge::reculsiveSort,
				Merge::reculsiveSort, Merge::reculsiveSort
		);
		
		// RecursivePingPongMergeSort
		SortBenchMarkRegistry.arrSortBenchMark(
				"RecursivePingPongMergeSort",
				PingPongMerge::reculsiveSort, PingPongMerge::reculsiveSort,
				PingPongMerge::reculsiveSort, PingPongMerge::reculsiveSort
		);

		// IterativePingPongMergeSort
		SortBenchMarkRegistry.sortWithAuxBenchMark(
				"IterativePingPoingMergeSort",
				PingPongMerge::iterativeSort, PingPongMerge::iterativeSort,
				PingPongMerge::iterativeSort, PingPongMerge::iterativeSort
		);

		// NaturalMergeSortWithAux
		SortBenchMarkRegistry.sortWithAuxBenchMark(
				"NaturalMergeSortSharedAux",
				PingPongMerge::naturalSort, PingPongMerge::naturalSort,
				PingPongMerge::naturalSort, PingPongMerge::naturalSort
		);

		// NaturalMergeSort
		SortBenchMarkRegistry.arrSortBenchMark(
				"NaturalMergeSort",
				PingPongMerge::naturalSort, PingPongMerge::naturalSort,
				PingPongMerge::naturalSort, PingPongMerge::naturalSort
		);
		
		SortComparisonApp comparisonApp = new SortComparisonApp();
		comparisonApp.runBenchMark();
		comparisonApp.runMiniBenchMark(InsertionSort::sort, "Insertion sort", Merge::reculsiveSortNoShared, "Merge reculsiveSort");
		*/
	}
}
