package benchMark;

import java.io.IOException;
import java.util.Collections;
import java.util.List;

import utility.ListGeneration;
import utility.RandomListFactory;
import utility.RandomListFactory.FactoryFucntion;

public class ListSortBenchMarkApp<T extends Comparable<? super T>> extends BenchMarkSerive{
	private String listType;
	private String dataType;
	private ListGeneration<T> makingFunction;
	
	public ListSortBenchMarkApp(String listType, String type, ListGeneration<T> function) {
		this.listType = listType;
		makingFunction = function;
		dataType = type;
	}

	public ListGeneration<T> getMakingFunction() {
		return makingFunction;
	}
	
	public void runBenchMark(FactoryFucntion<T> factory) throws BenchMarkException {
		String recordTable = recordToString(factory);
	    try {
	    	write(listType, dataType, recordTable);
	    } catch (IOException e) {
	       throw new BenchMarkException("Fail write", e);
	    }
	}
	
	private String recordToString(FactoryFucntion<T> factory) throws BenchMarkException {
		StringBuilder recordByRandom = new StringBuilder();
		StringBuilder recordBySorted = new StringBuilder();
		StringBuilder recordByReverse = new StringBuilder();
		for(int dataSize : getSIZES()) {
			List<T> newlist = makingFunction.make();
			List<T> randomList = RandomListFactory.randomList(dataSize, newlist, factory);
			timeRecordByPattern("random", randomList, recordByRandom);
			
			List<T> sortedList = clone(randomList);
			Collections.sort(sortedList);
			timeRecordByPattern("sorted", sortedList, recordBySorted);
			
			List<T> reversedList = clone(sortedList);
			Collections.reverse(reversedList);
			timeRecordByPattern("reversed", reversedList, recordByReverse);
		}
		
		StringBuilder recordBuilder = new StringBuilder();
		recordBuilder.append(recordByRandom).append(recordBySorted).append(recordByReverse);
		
		return recordBuilder.toString();
	}
	
	public void timeRecordByPattern(String listPattern, List<T> list, StringBuilder record) {
		int dataSize = list.size();
		int repeat = repeatCount(dataSize);
		warmup(list);
		
		long[] times = new long[repeat];
		for(int timeIdx = 1; timeIdx < times.length; timeIdx++) {
			List<T> clone = clone(list);
			
			long start = System.nanoTime();
			Collections.sort(clone);
			long end = System.nanoTime();
			
			times[timeIdx] = end - start;
		}
		double median_us = median_us(times);
		
		record.append(listPattern + ", " + dataSize + ", " + median_us + "\n");
	}
	
	private void warmup(List<T> list) {
		long start = System.nanoTime();
		 
		while (System.nanoTime() - start < getWARMUP_TIME_NS()) {
			Collections.sort(clone(list));
		}
	}
	
	private List<T> clone(List<T> original) {
		List<T> clone = makingFunction.make();
		clone.addAll(original);
		return clone;
	}
	
}
