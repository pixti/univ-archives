package benchMark;

import java.io.IOException;
import java.util.Arrays;

import utility.RandomArrayFactory;
import utility.RandomArrayFactory.ArrFunction;

public class NotInPlaceSortBenchMarkApp extends BenchMarkSerive {
	private String sortAlgo;
	
	public NotInPlaceSortBenchMarkApp(String sortAlgo) {
		this.sortAlgo = sortAlgo;
	}
	
	public <T extends Comparable<? super T>> void runBenchMarkWithAux(
			String dataType, AuxSorter<T> sorter, ArrFunction<T> factory
	) throws BenchMarkException {
		String recordTable = recordToString(sorter, factory);
	    try {
	        write(sortAlgo, dataType, recordTable);
	    } catch (IOException e) {
	       throw new BenchMarkException("Fail write", e);
	    }
	}
	
	private <T extends Comparable<? super T>> String recordToString(
			AuxSorter<T> sorter, ArrFunction<T> arrFactory 
	) throws BenchMarkException {
		StringBuilder recordByRandom = new StringBuilder();
		StringBuilder recordBySorted = new StringBuilder();
		StringBuilder recordByReverse = new StringBuilder();
		for(int dataSize : getSIZES()) {
			T[] randomArr = RandomArrayFactory.randomArr(dataSize, arrFactory);
			T[] aux = randomArr.clone();
			testSort(randomArr, aux, sorter);
			timeRecordByPattern("random", randomArr, aux, sorter, recordByRandom);
			
			T[] sortedArr = randomArr.clone();
			Arrays.sort(sortedArr);
			timeRecordByPattern("sorted", sortedArr, aux, sorter, recordBySorted);
			
			T[] reversedArr = sortedArr.clone();
			reverse(reversedArr);
			timeRecordByPattern("reversed", reversedArr, aux, sorter, recordByReverse);
		}
	
		StringBuilder recordBuilder = new StringBuilder();
		recordBuilder.append(recordByRandom).append(recordBySorted).append(recordByReverse);
		
		return recordBuilder.toString();
	}
	
	public <T extends Comparable<? super T>> void timeRecordByPattern(
			String arrPattern, T[] arr, T[] aux, AuxSorter<T> sorter, StringBuilder record 
	) {
		int dataSize = arr.length;
		int repeat = repeatCount(dataSize);
		warmup(sorter, arr, aux);
		
		long[] times = new long[repeat];
		for(int timeIdx = 1; timeIdx < times.length; timeIdx++) {
			T[] clone = arr.clone();
			
			long start = System.nanoTime();
			sorter.sort(clone, aux);
			long end = System.nanoTime();
			
			times[timeIdx] = end - start;
		}
		double median_us = median_us(times);
		
		record.append(arrPattern + ", " + dataSize + ", " + median_us + "\n");
	}
	
	public <T extends Comparable<? super T>> void timeRecordByPattern_ns(
			String arrPattern, T[] arr, T[] aux, AuxSorter<T> sorter, StringBuilder record 
	) {
		int dataSize = arr.length;
		int repeat = repeatCount(dataSize);
		warmup(sorter, arr, aux);
		
		long[] times = new long[repeat];
		for(int timeIdx = 1; timeIdx < times.length; timeIdx++) {
			T[] clone = arr.clone();
			
			long start = System.nanoTime();
			sorter.sort(clone, aux);
			long end = System.nanoTime();
			
			times[timeIdx] = end - start;
		}
		double median_ns = median_ns(times);
		
		record.append(arrPattern + ", " + dataSize + ", " + median_ns + "\n");
	}
	
}
