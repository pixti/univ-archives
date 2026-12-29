package utility;

import java.util.List;

public interface ListGeneration<T extends Comparable<? super T>> {
	public List<T> make();
}
