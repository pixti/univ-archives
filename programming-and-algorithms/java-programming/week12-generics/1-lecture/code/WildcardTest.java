import java.util.ArrayList;
import java.util.List;

/**
 * [12-1 지네릭과 컬렉션1] 타입 변수와 와일드카드 : ? · <T> 가 꼭 필요한 경우 · ? extends · ? super
 * 문제 · 해설 · 실행 결과 · 필기 → README.md
 */
public class WildcardTest {

    // ① ? 는 아무 타입이나 허용하는 무제한 와일드카드
    public static void printList(List<?> list) {
    // public static <T> void printList(List<T> list) {    // 결과 동일
        for (Object element : list) {
            System.out.println(element);                   // 요소는 Object 로 취급
        }
    }

    // ② ? 는 입력과 출력이 같은 타입임을 표시하지 못한다 → <T> 필요
    public static <T> T getFirst(List<T> list) {
        return list.get(0);                                // 강의 코드의 (T) 형변환은 필요 없다
    }

    // ③ ? 는 입력 값들이 같은 타입임을 표시하지 못한다 → <T> 필요
    public static <T> void add(List<T> list, T e) {
        list.add(e);
    }

    // ④ ? extends Number : Number 의 하위 타입만 허용 (꺼내서 읽기)
    public static double sumOfList(List<? extends Number> list) {
        double sum = 0.0;
        for (Number number : list) {
            sum += number.doubleValue();
        }
        return sum;
    }

    // ⑤ ? super Integer : Integer 의 상위 타입만 허용 (넣기)
    public static void addNumbers(List<? super Integer> list) {
        list.add(10);
        list.add(20);
    }

    public static void main(String[] args) {
        System.out.println("---- ① List<?> ----");
        List<Integer> integers = List.of(1, 2, 3);
        List<String> strings = List.of("Hello", "World");
        printList(integers);
        printList(strings);

        System.out.println("---- ② <T> T getFirst ----");
        System.out.println(getFirst(integers));
        System.out.println(getFirst(strings));
        int first = getFirst(integers);                    // 💡 반환형이 T(Integer) 라서 형변환 없이 받는다
        System.out.println("first + 1 = " + (first + 1));

        System.out.println("---- ③ <T> void add ----");
        List<Integer> intList = new ArrayList<Integer>(List.of(1, 2, 3));
        List<String> strList = new ArrayList<>(List.of("Hello", "World"));
        add(intList, 4);
        add(strList, "!!!");
        // add(intList, "!!!");                            // ❌ 컴파일 오류 : T 가 Integer 와 String 을 동시에 만족할 수 없다
        System.out.println(intList);
        System.out.println(strList);

        System.out.println("---- ④ ? extends Number ----");
        List<Integer> ints = List.of(1, 2, 3, 4);
        List<Double> doubles = List.of(1.5, 2.5, 3.5);
        System.out.println("Sum of integers: " + sumOfList(ints));
        System.out.println("Sum of doubles: " + sumOfList(doubles));

        System.out.println("---- ⑤ ? super Integer ----");
        List<Number> numbers = new ArrayList<>();
        List<Object> objects = new ArrayList<>();
        addNumbers(numbers);
        addNumbers(objects);
        System.out.println("Numbers: " + numbers);
        System.out.println("Objects: " + objects);
    }
}
