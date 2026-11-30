import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;

/**
 * [12강 퀴즈] 지네릭과 컬렉션 (지네릭 메소드 · 타입 제한 · ArrayList · LinkedList · HashMap)
 * 문제 · 정답 · 필기 → README.md
 */
public class GenericCollectionQuiz {
    public static void main(String[] args) {
        System.out.println("===== 1 =====");
        q1();
        System.out.println("===== 2 =====");
        q2();
        System.out.println("===== 3 =====");
        q3();
        System.out.println("===== 4 =====");
        q4();
        System.out.println("===== 5 =====");
        q5();
    }

    // 1. 배열을 출력하는 printArray() : ❶ 메소드 오버로딩, ❷ 지네릭 메소드
    static void q1() {
        System.out.println("---- ❶ 메소드 오버로딩 ----");
        int[] arr1 = new int[] {1, 2, 3, 4, 5};
        printArray(arr1);                          // printArray(int[]) 호출
        double[] arr2 = new double[] {1.1, 2.2, 3.3, 4.4, 5.5};
        printArray(arr2);                          // printArray(double[]) 호출

        System.out.println("---- ❷ 지네릭 메소드 ----");
        Integer[] arr3 = new Integer[] {1, 2, 3, 4, 5};      // 기본형 배열을 참조형(Integer, Double) 배열로 수정
        printArray(arr3);                          // <T> printArray(T[]) 호출, T = Integer
        Double[] arr4 = new Double[] {1.1, 2.2, 3.3, 4.4, 5.5};
        printArray(arr4);                          // T = Double
        String[] arr5 = {"one", "two"};            // 💡 String[] 도 같은 메소드로 출력된다
        printArray(arr5);
    }

    // ❶ int 형 배열을 출력하는 메소드
    public static void printArray(int[] arr) {
        System.out.print("[ ");
        for (int i = 0; i < arr.length; i++) {
            System.out.print(arr[i] + " , ");
        }
        System.out.println(" ]");
    }

    // ❶ double 형 배열을 출력하는 메소드 (오버로딩)
    public static void printArray(double[] arr) {
        System.out.print("[ ");
        for (int i = 0; i < arr.length; i++) {
            System.out.print(arr[i] + " , ");
        }
        System.out.println(" ]");
    }

    // ❷ 어떤 참조 타입의 배열도 받을 수 있는 지네릭 메소드
    public static <T> void printArray(T[] arr) {
        System.out.print("[ ");
        for (T element : arr) {                    // 향상된 for 문
            System.out.print(element + " , ");
        }
        System.out.println(" ]");
    }

    // 2. 두 개의 값 중에서 최대값을 반환하는 메소드 max() 를 지네릭 함수로 작성
    static void q2() {
        int i = max(5, 6);                         // T = Integer
        double f = max(6.78, 3.52);                // T = Double
        System.out.println(i);
        System.out.println(f);
        System.out.println(max("apple", "banana"));   // 문자열도 가능 (사전 순)

        // double g = max(6, 3.52);                // ❌ 컴파일 오류 : inference variable T has incompatible bounds
        double g1 = max(6.0, 3.52);                // ✅ 방법 1 : 리터럴을 double 로
        double g2 = max((double) 6, 3.52);         // ✅ 방법 2 : 명시적 형변환
        double g3 = GenericCollectionQuiz.<Double>max(6.0, 3.52);   // ✅ 방법 3 : 타입을 직접 지정
        System.out.println(g1 + " " + g2 + " " + g3);
        System.out.println(maxNumber(6, 3.52));    // 💡 서로 다른 숫자 타입끼리 비교하는 메소드
    }

    // T 는 Comparable<T> 를 구현한 타입이어야 한다 (비교가 가능해야 하므로)
    public static <T extends Comparable<T>> T max(T a, T b) {
        return (a.compareTo(b) >= 0) ? a : b;
    }

    // 💡 다른 풀이 : 서로 다른 숫자 타입(Integer, Double)끼리 비교
    public static <T extends Number, U extends Number> double maxNumber(T a, U b) {
        return Math.max(a.doubleValue(), b.doubleValue());
    }

    // 3. double 형의 ArrayList 를 매개 변수로 받아서 평균을 구하는 함수
    static void q3() {
        ArrayList<Double> lst = new ArrayList<Double>();

        lst.add(3.0);
        lst.add(4.0);
        lst.add(5.0);

        double avg = getAverage(lst);
        System.out.println("평균 : " + avg);

        System.out.println("빈 리스트의 평균 : " + getAverage(new ArrayList<Double>()));   // 💡 확인용
        System.out.println("List<Integer> 의 평균 : " + getAverageOfNumbers(List.of(1, 2, 3, 4)));
    }

    public static double getAverage(ArrayList<Double> list) {
        if (list.isEmpty()) {                      // 빈 리스트일 때의 처리 (0.0 / 0 → NaN 방지)
            return 0.0;
        }

        double sum = 0.0;
        for (double value : list) {                // Double → double 자동 언박싱
            sum += value;
        }
        return sum / list.size();
    }

    // 💡 다른 풀이 : 와일드카드로 일반화 (숫자를 담은 리스트라면 모두 받는다)
    public static double getAverageOfNumbers(List<? extends Number> list) {
        double sum = 0.0;
        for (Number n : list) {
            sum += n.doubleValue();
        }
        return list.isEmpty() ? 0.0 : sum / list.size();
    }

    // 4. Employee 타입의 LinkedList 를 매개 변수로 받아서 월급을 rate 만큼 올려 주는 메소드와 월급을 출력하는 메소드
    static void q4() {
        LinkedList<Employee> lst = new LinkedList<Employee>();

        lst.add(new Employee(3.0));
        lst.add(new Employee(4.0));
        lst.add(new Employee(5.0));
        printSalary(lst);
        raiseSalary(lst, 0.2);
        printSalary(lst);
    }

    // 각 직원의 월급을 rate 만큼 인상
    public static void raiseSalary(LinkedList<Employee> list, double rate) {
        for (Employee e : list) {
            e.setSalary(e.getSalary() + e.getSalary() * rate);
        }
    }

    // 각 직원의 월급 출력
    public static void printSalary(LinkedList<Employee> list) {
        for (Employee e : list) {
            System.out.println("월급 : " + e.getSalary());
        }
        System.out.println("----------");
    }

    // 5. String 형의 key 와 int 형의 value 를 가지는 맵의 처음부터 끝까지 반복하면서 key 와 value 를 출력
    static void q5() {
        HashMap<String, Integer> table = new HashMap<String, Integer>();
        table.put("key1", 5);
        table.put("key2", 6);
        table.put("key3", 7);

        // 맵의 처음부터 끝까지 반복하면서 key 값과 value 값을 출력하는 반복 루프
        for (Map.Entry<String, Integer> entry : table.entrySet()) {
            String key = entry.getKey();
            int value = entry.getValue();          // Integer → int 자동 언박싱
            System.out.println("key = " + key + ", value = " + value);
        }

        System.out.println("---- ① keySet() + get() ----");   // 💡 다른 풀이
        for (String key : table.keySet()) {
            System.out.println("key = " + key + ", value = " + table.get(key));
        }

        System.out.println("---- ② Iterator ----");
        Iterator<Map.Entry<String, Integer>> it = table.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<String, Integer> entry = it.next();
            System.out.println("key = " + entry.getKey() + ", value = " + entry.getValue());
        }

        System.out.println("---- ③ forEach + 람다 ----");
        table.forEach((key, value) ->
                System.out.println("key = " + key + ", value = " + value));
    }

    /** 4번 : 문제의 setSalary() 는 반환형이 double 이라 컴파일 오류 → void 로 수정 */
    static class Employee {
        private double salary;

        public Employee(double salary) { this.salary = salary; }
        public double getSalary() { return this.salary; }
        public void setSalary(double salary) { this.salary = salary; }   // void 로 수정
    }
}
