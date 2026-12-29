package benchMark;

import java.io.IOException;
import java.util.Arrays;

import utility.RandomArrayFactory;
import utility.RandomArrayFactory.ArrFunction;

public class SortBenchMarkApp extends BenchMarkSerive {
	private String sortAlgo;
	
	public SortBenchMarkApp(String sortAlgo) {
		this.sortAlgo = sortAlgo;
	}

	public <T extends Comparable<? super T>> void runBenchMark(
			String dataType, Sorter<T> sorter, ArrFunction<T> factory
	) throws BenchMarkException {
		String recordTable = recordToString(sorter, factory);
	    try {
	        write(sortAlgo, dataType, recordTable);
	    } catch (IOException e) {
	       throw new BenchMarkException("Fail write", e);
	    }
	}
	
	private <T extends Comparable<? super T>> String recordToString(
			Sorter<T> sorter, ArrFunction<T> arrFactory
	) throws BenchMarkException {
		StringBuilder recordByRandom = new StringBuilder();
		StringBuilder recordBySorted = new StringBuilder();
		StringBuilder recordByReverse = new StringBuilder();
		for(int dataSize : getSIZES()) {
			T[] randomArr = RandomArrayFactory.randomArr(dataSize, arrFactory);
			testSort(randomArr, sorter);
			timeRecordByPattern("random", randomArr, sorter, recordByRandom);
			System.out.println(sortAlgo + "_randomArr_" + dataSize + " write completed");
			T[] sortedArr = randomArr.clone();
			Arrays.sort(sortedArr);
			timeRecordByPattern("sorted", sortedArr, sorter, recordBySorted);
			System.out.println(sortAlgo + "_sorted_" + dataSize + " write completed");
			
			T[] reversedArr = sortedArr.clone();
			reverse(reversedArr);
			timeRecordByPattern("reversed", reversedArr, sorter, recordByReverse);
			System.out.println(sortAlgo + "_reversed_" + dataSize + " write completed");
		}
		
		StringBuilder recordBuilder = new StringBuilder();
		recordBuilder.append(recordByRandom).append(recordBySorted).append(recordByReverse);
		
		return recordBuilder.toString();
	}
	
	public <T extends Comparable<? super T>> void timeRecordByPattern(
			String arrPattern, T[] arr, Sorter<T> sorter, StringBuilder record 
	) {
		int dataSize = arr.length;
		int repeat = repeatCount(dataSize);
		warmup(arr, sorter);
		
		long[] times = new long[repeat];
		for(int timeIdx = 0; timeIdx < times.length; timeIdx++) {
			T[] clone = arr.clone();
			
			long start = System.nanoTime();
			sorter.sort(clone);
			long end = System.nanoTime();
			
			times[timeIdx] = end - start;
		}
		double median_us = median_us(times);
		
		record.append(arrPattern + ", " + dataSize + ", " + median_us + "\n");
	}
	
	public <T extends Comparable<? super T>> void timeRecordByPattern_ns(
			String arrPattern, T[] arr, Sorter<T> sorter, StringBuilder record 
	) {
		int dataSize = arr.length;
		int repeat = repeatCount(dataSize);
		warmup(arr, sorter);
		
		long[] times = new long[repeat];
		for(int timeIdx = 0; timeIdx < times.length; timeIdx++) {
			T[] clone = arr.clone();
			
			long start = System.nanoTime();
			sorter.sort(clone);
			long end = System.nanoTime();
			
			times[timeIdx] = end - start;
		}
		double median_ns = median_ns(times);
		
		record.append(arrPattern + ", " + dataSize + ", " + median_ns + "\n");
	}
	
}
