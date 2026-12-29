package utility;

import java.util.Random;

public class Product implements Comparable<Product> {
    private int sales;
    private int clicks;
    private int reviews;
    private int rating;

    public Product(Random rnd) {
        sales = rnd.nextInt();
        clicks = rnd.nextInt();
        reviews = rnd.nextInt();
        rating = rnd.nextInt(5) + 1;
    }

	private double score() {
        return (sales * 0.65 + clicks * 0.25 + reviews * 0.1) * rating;
    }

    @Override
    public int compareTo(Product other) {
        return Double.compare(score(), other.score());
    }
}
