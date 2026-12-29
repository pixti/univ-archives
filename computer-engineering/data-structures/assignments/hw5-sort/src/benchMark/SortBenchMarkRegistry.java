package benchMark;

import utility.ListGeneration;
import utility.Product;
import utility.RandomArrayFactory;
import utility.RandomListFactory;

public final class SortBenchMarkRegistry {

	public static void listBenchMark(
			String sortName,
			ListGeneration<Integer> intFunction,
			ListGeneration<Double> doubleFunction,
			ListGeneration<String> stringFunction,
			ListGeneration<Product> productFunction
	) {
		try {
			ListSortBenchMarkApp[] appArr = {
					new ListSortBenchMarkApp(sortName, "intList", intFunction),
					new ListSortBenchMarkApp(sortName, "doubleList", doubleFunction),
					new ListSortBenchMarkApp(sortName, "stringList", stringFunction),
					new ListSortBenchMarkApp(sortName, "productList", productFunction),
			};
			appArr[0].runBenchMark(RandomListFactory::randomInts);
			appArr[1].runBenchMark(RandomListFactory::randomDoubles);
			appArr[2].runBenchMark(RandomListFactory::randomStrings);
			appArr[3].runBenchMark(RandomListFactory::randomProducts);
		}catch(BenchMarkException e) {
			e.printStackTrace();
		}
	}
	
	public static void arrSortBenchMark(
			String sortName,
			SortBenchMarkApp.Sorter<Integer> intFunction,
			SortBenchMarkApp.Sorter<Double> doubleFunction,
			SortBenchMarkApp.Sorter<String> stringFunction,
			SortBenchMarkApp.Sorter<Product> productFunction
	) {
		try {
			SortBenchMarkApp app = new SortBenchMarkApp(sortName);
			app.runBenchMark("intArr", intFunction, RandomArrayFactory::randomInts);		
			app.runBenchMark("doubleArr", doubleFunction, RandomArrayFactory::randomDoubles);
			app.runBenchMark("stringArr", stringFunction, RandomArrayFactory::randomStrings);
			app.runBenchMark("productArr", productFunction, RandomArrayFactory::randomProducts);
		}catch(BenchMarkException e) {
			e.printStackTrace();
		}
	}
	
	public static void sortWithAuxBenchMark(
			String sortName,
			NotInPlaceSortBenchMarkApp.AuxSorter<Integer> intFunction,
			NotInPlaceSortBenchMarkApp.AuxSorter<Double> doubleFunction,
			NotInPlaceSortBenchMarkApp.AuxSorter<String> stringFunction,
			NotInPlaceSortBenchMarkApp.AuxSorter<Product> productFunction
	) {
		try {
			NotInPlaceSortBenchMarkApp app = new NotInPlaceSortBenchMarkApp(sortName);
			app.runBenchMarkWithAux("intArr", intFunction, RandomArrayFactory::randomInts);		
			app.runBenchMarkWithAux("doubleArr", doubleFunction, RandomArrayFactory::randomDoubles);
			app.runBenchMarkWithAux("stringArr", stringFunction, RandomArrayFactory::randomStrings);
			app.runBenchMarkWithAux("productArr", productFunction, RandomArrayFactory::randomProducts);
		}catch(BenchMarkException e) {
			e.printStackTrace();
		}
	}
	
}
