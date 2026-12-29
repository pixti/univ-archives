package benchMark;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.util.Arrays;

public class BenchMarkSerive {
	private final long WARMUP_TIME_NS = 500_000_000L;
	private final int[] SIZES = {1000, 5000, 10000, 25000, 50000, 100000};
	private final int[] MIN_SIZES = {10, 20, 30, 40, 50};
	
	public BenchMarkSerive() {}
	
	public long getWARMUP_TIME_NS() {return WARMUP_TIME_NS;}
    
	public int[] getSIZES() {return SIZES;}
	
	public int[] getMIN_SIZES() {return MIN_SIZES;}
    
    public double median_us(long[] times) {
        Arrays.sort(times);
        return times[times.length / 2] / 1000;
    }
    
    public double median_ns(long[] times) {
        Arrays.sort(times);
        return times[times.length / 2];
    }
	
    public int repeatCount(int n) {
    	return Math.max(10, (int) (10000 / Math.sqrt(n)));
    }
   
    public <T extends Comparable<? super T>> void reverse(T[] sortedArr) {
		for(int left = 0, right = sortedArr.length - 1
			; left < right; left++, right--) {
			T tmp = sortedArr[left];
	        sortedArr[left] = sortedArr[right];
	        sortedArr[right] = tmp;
		}
	}
    
    public void write(String sortName, String dataType, String text) throws IOException {
		File file = new File("./benchmark/" + sortName + "/" + sortName + "_" + dataType + ".csv");
		File dir = file.getParentFile();
		
		if (dir != null && !dir.exists()) {
			dir.mkdirs();
		}
		
		try(BufferedWriter bw = 
				new BufferedWriter(
					new OutputStreamWriter(
						new FileOutputStream(file, false), 
						"UTF-8"
					)
				)
		) {
			bw.write("DataPattern, Data Size, Execution Time (us)\n");
			bw.write(text);
			System.out.println(sortName + "_" + dataType + " write completed\n");
		}
	}
    
	public <T extends Comparable<? super T>> void testSort(
    		T[] input, Sorter<T> sorter 
    ) throws BenchMarkException {
    	T[] testArr = input.clone();
        sorter.sort(testArr);
        
        int idx = 0;
        for(; idx + 1 < testArr.length && testArr[idx].compareTo(testArr[idx + 1]) <= 0; idx++);
        
        if(idx < testArr.length - 1) throw new BenchMarkException("invlalid sortAlgorithm");
        /*
        for (int i = 0; i < testArr.length - 1; i++) {
            if (testArr[i].compareTo(testArr[i + 1]) > 0) {
                System.out.println("index = " + i);
                System.out.println(testArr[i]);
                System.out.println(testArr[i + 1]);
                throw new BenchmarkException("Invalid sort algorithm");
            }
        }*/
    }
	
	public <T extends Comparable<? super T>> void testSort(
			T[] input, T[] aux , AuxSorter<T> sorter
	) throws BenchMarkException {
		T[] testArr = input.clone();
		sorter.sort(testArr, aux);
		
		int idx = 0;
		for(; idx + 1 < testArr.length && testArr[idx].compareTo(testArr[idx + 1]) <= 0; idx++);
		
		if(idx < testArr.length - 1) throw new BenchMarkException("invlalid sortAlgorithm");
		/*
        for (int i = 0; i < testArr.length - 1; i++) {
            if (testArr[i].compareTo(testArr[i + 1]) > 0) {
                System.out.println("index = " + i);
                System.out.println(testArr[i]);
                System.out.println(testArr[i + 1]);
                throw new BenchmarkException("Invalid sort algorithm");
            }
        }*/
	}
	
	 public <T extends Comparable<? super T>> void warmup(T[] input, Sorter<T> sorter) {
        long start = System.nanoTime();
        
        while (System.nanoTime() - start < getWARMUP_TIME_NS()) {
            T[] inputClone = input.clone();
            sorter.sort(inputClone);
        }
    }
	 
	public <T extends Comparable<? super T>> void warmup(
			AuxSorter<T> sorter, T[] input, T[] aux
	) {
        long start = System.nanoTime();
        while (System.nanoTime() - start < getWARMUP_TIME_NS()) {
            T[] inputClone = input.clone();
            sorter.sort(inputClone, aux);
        }
    }
	
	public static interface Sorter<T extends Comparable<? super T>> {
	    public void sort(T[] input);
	}
	
	public static interface AuxSorter<T extends Comparable<? super T>> {
		public void sort(T[] input, T[] aux);
	}
}
