package utility;

import java.util.List;
import java.util.Random;

public final class RandomListFactory  {
	private final static Random rnd = new Random();
	private final static String CHARS = 
			"abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ";

	public static <T extends Comparable<? super T>> List<T> randomList(
			int size, List<T> newList, FactoryFucntion<T> factory
	) {
		return factory.generate(size, newList);
	}

    public static List<Integer> randomInts(int size, List<Integer> newList) {
        for (int idx = 0; idx < size; idx++) {
        	newList.add(rnd.nextInt());
        }

        return newList;
    }

    public static List<Double> randomDoubles(int size, List<Double> newList) {
        for (int idx = 0; idx < size; idx++) {
        	newList.add(rnd.nextDouble());
        }

        return newList;
    }

    public static List<String> randomStrings(int size,  List<String> newList) {
        for (int idx = 0; idx < size; idx++) {
        	newList.add(RandomArrayFactory.randomString(4));
        }

        return newList;
    }

    public static List<Product> randomProducts(int size, List<Product> newList) {

        for (int idx = 0; idx < size; idx++) {
        	newList.add(new Product(rnd));
        }

        return newList;
    }

    public static interface FactoryFucntion<T extends Comparable<? super T>> {
    	public List<T> generate(int size, List<T> newList);
    }
}
