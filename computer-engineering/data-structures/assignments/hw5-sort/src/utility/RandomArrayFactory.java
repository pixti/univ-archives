package utility;

import java.util.Random;

public final class RandomArrayFactory {
	private final static Random rnd = new Random();
	private final static String CHARS = 
			"abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ";
	
	public static <T extends Comparable<? super T>> T[] randomArr(
			int size, ArrFunction<T> arrFactory
	) {
		return arrFactory.generate(size);
	}
	
	public static Integer[] randomInts(int size) {
        Integer[] arr = new Integer[size];
        for (int idx = 0; idx < size; idx++) {
            arr[idx] = rnd.nextInt();
        }
        return arr;
    }

	public static Double[] randomDoubles(int size) {
        Double[] arr = new Double[size];
        for (int idx = 0; idx < size; idx++) {
            arr[idx] = rnd.nextDouble();
        }
        return arr;
    }

	public static String[] randomStrings(int size) {
        String[] arr = new String[size];
        
        for (int idx = 0; idx < size; idx++) {
            arr[idx] = randomString(4);
        }
        return arr;
    }
    
	public static String randomString(int minLen) {
        int len = minLen + rnd.nextInt(4); 
        
        StringBuilder sb = new StringBuilder();

        for (int stringIdx = 0; stringIdx < len; stringIdx++) {
            sb.append(CHARS.charAt(rnd.nextInt(CHARS.length())));
        }
        return sb.toString();
    }
    
	public static Product[] randomProducts(int size) {
    	Product[] arr = new Product[size];
    	
    	for (int idx = 0; idx < size; idx++) {
            arr[idx] = new Product(rnd);
        }
    	return arr;
    }
	
	public static interface ArrFunction<T> {
		public T[] generate(int size);
	}

}
