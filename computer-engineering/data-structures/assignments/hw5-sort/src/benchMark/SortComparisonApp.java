package benchMark;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedList;
import java.util.List;

import sort.*;

import utility.RandomArrayFactory;


public class SortComparisonApp extends BenchMarkSerive {
	private final SortBenchMarkApp sortApp;
	private final NotInPlaceSortBenchMarkApp sortWithAuxApp;
	private Sorter<Integer>[] sorters;
	private AuxSorter<Integer>[] auxSorters;
	private final ListSortBenchMarkApp<Integer> linkedListSort;
	private final ListSortBenchMarkApp<Integer> arrayListSort;
	private final String dataType = "intType";
	
	public SortComparisonApp() {
		sorters = (Sorter<Integer>[]) new Sorter[] {
			Arrays::sort, SelectionSort::sort, 
			BubbleSort::generalSort, BubbleSort::sortedCheckSort,
			InsertionSort::sort, 
			HeapSort::maxHeapSort, HeapSort:: minHeapSort,
			QuickSort::recursiveSort, QuickSort::recursiveSortMedianOfThree,
			QuickSort::iterativeSortMedianOfThree, QuickSort::downGradeIterativeSortMedianOfThree,
			PingPongMerge::reculsiveSort, PingPongMerge::naturalSort
		};
		
		auxSorters = (AuxSorter<Integer>[]) new AuxSorter[] {
			Merge::reculsiveSort, PingPongMerge::iterativeSort, PingPongMerge::naturalSort
		};
		
		sortApp = new SortBenchMarkApp("sorts");
		sortWithAuxApp = new NotInPlaceSortBenchMarkApp("sorts");
		linkedListSort = new ListSortBenchMarkApp<>("linkedList", dataType, LinkedList::new);
		arrayListSort = new ListSortBenchMarkApp<>("arrayList", dataType, ArrayList::new);
	}
	
	public void runBenchMark() {
		try {
			benchMark();
		}catch(IOException e) {
			e.printStackTrace();
		}
	}
	
	public void runMiniBenchMark(
			Sorter<Integer> sort_A, String sortMethod_A, Sorter<Integer> sort_B, String sortMethod_B
	) {
		try {
			miniBenchmark(sort_A, sortMethod_A, sort_B, sortMethod_B);
		}catch(IOException e) {
			e.printStackTrace();
		}
	}
	
	private void benchMark() throws IOException {
		StringBuilder[][] sorterRecords = newRecordBuilders(sorters);
		StringBuilder[][] auxSorterRecords = newRecordBuilders(auxSorters);
		StringBuilder[] linkedListSortRecords = {
				new StringBuilder(), new StringBuilder(), new StringBuilder()
		}; 
		StringBuilder[] arrayListSortRecords = {
				new StringBuilder(), new StringBuilder(), new StringBuilder()
		};
		
		for(int dataSize : getSIZES()) {
			Integer[] randomArr = RandomArrayFactory.randomInts(dataSize);
			Integer[] sortedArr = randomArr.clone();
			Arrays.sort(sortedArr);
			Integer[] reversedArr = sortedArr.clone();
			reverse(reversedArr);
			
			sortimeRecord(randomArr, sortedArr, reversedArr, sorterRecords);
			sortWithAuxtimeRecord(randomArr, sortedArr, reversedArr, auxSorterRecords);
			
			listBenchMarkingRecord(randomArr, sortedArr, reversedArr, linkedListSort, linkedListSortRecords);
			listBenchMarkingRecord(randomArr, sortedArr, reversedArr, arrayListSort, arrayListSortRecords);
			
			System.out.println("SortComparisonApp_" + dataSize + "_completed\n");
		}
		
		String[][] sortNames = getSortNames();
		arrRecordwrite(sortNames, sorters.length, "us", sorterRecords);
		
		String[][] sortWithAuxNames = getSortWithAuxNames();
		arrRecordwrite(sortWithAuxNames, auxSorters.length, "us", auxSorterRecords);
		
		listRecordwrite("LinkedListSort", linkedListSortRecords);
		listRecordwrite("ArrayListSort", arrayListSortRecords);
	}
	
	private void miniBenchmark(
			Sorter<Integer> sort_A, String sortMethod_A, Sorter<Integer> sort_B, String sortMethod_B
	) throws IOException {
		Sorter<?>[] miniSorters = new Sorter<?>[] {sort_A, sort_B};
		StringBuilder[][] records = newRecordBuilders(miniSorters);
		
		for(int dataSize : getSIZES()) {
			Integer[] randomArr = RandomArrayFactory.randomInts(dataSize);
			Integer[] sortedArr = randomArr.clone();
			Arrays.sort(sortedArr);
			Integer[] reversedArr = sortedArr.clone();
			reverse(reversedArr);
			
			for(int idx = 0 ; idx < miniSorters.length; idx++) {
				Sorter sorter = miniSorters[idx];
				sortApp.timeRecordByPattern_ns("random", randomArr, sorter, records[idx][0]);
				sortApp.timeRecordByPattern_ns("sorted", sortedArr, sorter, records[idx][1]);
				sortApp.timeRecordByPattern_ns("reversed", reversedArr, sorter, records[idx][2]);
				System.out.println("SortComparisonApp_miniSorters[" + idx + "]_completed\n");
			}
			
			System.out.println("SortComparisonApp_" + dataSize + "_completed\n");
		}
		
		String[][] sortNames = new String[][] {sortMethod_A.split(" "), sortMethod_B.split(" ")};
		arrRecordwrite(sortNames, miniSorters.length, "ns", records);
	}
	
	private void sortimeRecord(
			Integer[] randomArr, Integer[] sortedArr, Integer[] reversedArr,
			StringBuilder[][] records
	) {
		for(int idx = 0 ; idx < sorters.length; idx++) {
			Sorter sorter = sorters[idx];
			sortApp.timeRecordByPattern("random", randomArr, sorter, records[idx][0]);
			sortApp.timeRecordByPattern("sorted", sortedArr, sorter, records[idx][1]);
			sortApp.timeRecordByPattern("reversed", reversedArr, sorter, records[idx][2]);
			System.out.println("SortComparisonApp_sorters[" + idx + "]_completed\n");
		}
	}
	
	private void sortWithAuxtimeRecord(
			Integer[] randomArr, Integer[] sortedArr, Integer[] reversedArr,
			StringBuilder[][] records
	) {
		int dataSize = randomArr.length;
		Integer[] auxArr = new Integer[dataSize];
		for(int idx = 0 ; idx < auxSorters.length; idx++) {
			AuxSorter sorter = auxSorters[idx];
			sortWithAuxApp.timeRecordByPattern("random", randomArr, auxArr, sorter, records[idx][0]);
			sortWithAuxApp.timeRecordByPattern("sorted", sortedArr, auxArr, sorter, records[idx][1]);
			sortWithAuxApp.timeRecordByPattern("reversed", reversedArr, auxArr, sorter, records[idx][2]);
			System.out.println("SortComparisonApp_sorters[" + idx + "]_completed\n");
		}
	}
	
	private void listBenchMarkingRecord(
			Integer[] randomArr, Integer[] sortedArr, Integer[] reversedArr, 
			ListSortBenchMarkApp<Integer> listApp, StringBuilder[] recordBuilders
	) {
		List<Integer> randomList = arrToList(listApp, randomArr);
		List<Integer> sortedList = arrToList(listApp, sortedArr);
		List<Integer> reversedList = arrToList(listApp, reversedArr);
		
		listApp.timeRecordByPattern("random", randomList, recordBuilders[0]);
		listApp.timeRecordByPattern("sorted", sortedList, recordBuilders[1]);
		listApp.timeRecordByPattern("reversed", sortedList, recordBuilders[2]);
	}
	
	private void arrRecordwrite(
			String[][] sortNames, int sortesCount, String unit, StringBuilder[][] records
	) throws IOException {
		for(int idx = 0; idx < sortesCount; idx++) {
			String algoName = sortNames[idx][0];
			String methodName = sortNames[idx][1];
			
			StringBuilder recordBuilder = new StringBuilder();
			recordBuilder.append(records[idx][0]).append(records[idx][1]).append(records[idx][2]);
			
			File file = 
					new File("./benchmark/comparison/" + algoName + "/" + algoName + "_" + methodName + "_" + dataType + ".csv");
			File dir = file.getParentFile();
			
			if (dir != null && !dir.exists()) {
				dir.mkdirs();
			}
			
			try(BufferedWriter bw = 
					new BufferedWriter(
						new OutputStreamWriter(
							new FileOutputStream(file, true), 
							"UTF-8"
						)
					)
			) {
				bw.write("DataPattern, Data Size, Execution Time (" + unit + ")\n");
				bw.write(recordBuilder.toString());
				System.out.println(String.join("_", algoName, methodName, dataType, "write completed\n"));
			}
		}
	}
	
	private void listRecordwrite(
			String listName, StringBuilder[] record
	) throws IOException {
			
		StringBuilder recordBuilder = new StringBuilder();
		recordBuilder.append(record[0]).append(record[1]).append(record[2]);
		
		File file = 
				new File("./benchmark/comparison/" + listName + "/" + listName + "_collectionSort_" + dataType + ".csv");
		File dir = file.getParentFile();
		
		if (dir != null && !dir.exists()) {
			dir.mkdirs();
		}
		
		try(BufferedWriter bw = 
				new BufferedWriter(
						new OutputStreamWriter(
								new FileOutputStream(file, true), 
								"UTF-8"
						)
				)
			) {
			bw.write("DataPattern, Data Size, Execution Time (us)\n");
			bw.write(recordBuilder.toString());
			System.out.println(String.join("_", listName, "collectionSort", dataType, "write completed\n"));
		}
	}
	
	
	private String[][] getSortNames() {
		String[][] nameArr = {
				{"Arrays", "sort"}, {"SelectionSort", "sort"}, 
				{"BubbleSort", "generalSort"}, {"BubbleSort", "sortedCheckSort"},
				{"InsertionSort", "sort"}, 
				{"HeapSort", "maxHeapSort"}, {"HeapSort", "minHeapSort"}, 
				{"QuickSort", "recursiveSort"}, {"QuickSort", "recursiveSortMedian"}, 
				{"QuickSort", "iterativeSortMedian"}, {"QuickSort", "downGradeIterativeSortMedian"}, 
				{"PingPongMerge", "reculsiveSort"}, {"PingPongMerge", "naturalSort"}, 
		};
		return nameArr;
	}
	
	private String[][] getSortWithAuxNames() {
		String[][] nameArr = {
				{"Merge", "reculsiveSort"}, 
				{"PingPongMerge", "iterativeSort"}, {"PingPongMerge", "naturalSortSharedhAux"},
		};
		return nameArr;
	}
	
	private <T> StringBuilder[][] newRecordBuilders(T[] functionArr) {
		StringBuilder[][] records = new StringBuilder[functionArr.length][3];
		int inputPatternCount = records[0].length;
		for(int rowIdx = 0; rowIdx < records.length; rowIdx++) {
			for(int inputPatternIdx = 0; inputPatternIdx < inputPatternCount; inputPatternIdx++) {
				records[rowIdx][inputPatternIdx] = new StringBuilder();
			}
		}
		return records;
	}
	
	private List<Integer> arrToList(
			ListSortBenchMarkApp<Integer> listApp, Integer[] arr
	) {
		List<Integer> newList = listApp.getMakingFunction().make();
		for(Integer value : arr) {
			newList.add(value);
		}
		
		return newList;
	}

	
}
