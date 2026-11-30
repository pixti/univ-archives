import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Random;

/**
 * [12강 실습] 5. ArrayList 실습 (a) ~ (g) : 추가 · 반복 · 위치 지정 추가 · 검색 · 섞기 · 교환 · 정렬(Comparable)
 * 문제 · 해설 · 실행 결과 · 필기 → README.md
 */
public class ArrayListPractice {
    public static void main(String[] args) {
        System.out.println("===== (a) =====");
        a();
        System.out.println("===== (b) =====");
        b();
        System.out.println("===== (c) =====");
        c();
        System.out.println("===== (d) =====");
        d();
        System.out.println("===== (e) =====");
        e();
        System.out.println("===== (f) =====");
        f();
        System.out.println("===== (g) =====");
        g();
    }

    // (a) ArrayList 를 생성하고 색상(문자열)을 추가하고 컬렉션을 인쇄
    static void a() {
        List<String> list = new ArrayList<String>();   // 변수 타입은 인터페이스(List)로 선언
        list.add("Red");
        list.add("Green");
        list.add("Orange");
        list.add("White");
        list.add("Black");
        System.out.println(list);
    }

    // (b) ArrayList 의 모든 요소를 반복
    static void b() {
        List<String> list = new ArrayList<>(List.of("Red", "Green", "Orange", "White", "Black"));

//        for (String color : list) {               // 방법 1 : for-each
//            System.out.println(color);
//        }

        for (int i = 0; i < list.size(); i++) {      // 방법 2 : 인덱스 (List 에서만 가능)
            System.out.println(list.get(i));
        }

//        list.forEach(System.out::println);        // 방법 3 : forEach + 메소드 참조
    }

    // (c) 요소를 특정 위치에 추가
    static void c() {
        List<String> list = new ArrayList<>(List.of("Red", "Green", "Orange", "White", "Black"));
        System.out.println("추가 전 : " + list);

        list.add(0, "Pink");                         // 맨 앞에 추가 → 나머지가 한 칸씩 밀림
        list.add(5, "Yellow");                       // ⚠ White 와 Black 사이는 이제 5번

        System.out.println("추가 후 : " + list);
    }

    // (d) ArrayList 에서 요소를 검색
    static void d() {
        List<String> list = new ArrayList<>(List.of("Red", "Green", "Orange", "White", "Black"));
        System.out.println("Original Hash Set: " + list);   // "Hash Set" 은 문제 원문의 오타

        if (list.contains("Red")) {
            System.out.println("Found the element Red.");
        } else {
            System.out.println("There is no element Red.");
        }
        System.out.println("indexOf(\"White\") : " + list.indexOf("White") + ", indexOf(\"Blue\") : " + list.indexOf("Blue"));   // 💡 확인용
    }

    // (e) ArrayList 의 요소를 무작위로 섞기
    static void e() {
        List<String> list = new ArrayList<>(List.of("Red", "Green", "Orange", "White", "Black"));
        System.out.println("List before shuffling:\n" + list);

        Collections.shuffle(list, new Random(42));   // 원래 코드 : Collections.shuffle(list);  (실행마다 결과가 다름)

        System.out.println("List after shuffling:\n" + list);
    }

    // (f) ArrayList 의 두 요소를 바꾸기
    static void f() {
        List<String> list = new ArrayList<>(List.of("Red", "Green", "Black", "White", "Pink"));

        System.out.println("Array list before Swap:");
        for (String s : list) System.out.println(s);

        Collections.swap(list, 0, 2);

        System.out.println("Array list after swap:");
        for (String s : list) System.out.println(s);

        String temp = list.get(0);                   // 💡 swap 을 직접 쓰면 (다시 원래대로)
        list.set(0, list.get(2));
        list.set(2, temp);
        System.out.println("직접 교환 후 : " + list);
    }

    // (g) ArrayList 정렬하기 : price 순 오름차순 / 내림차순
    static void g() {
        ArrayList<Fruit> list = new ArrayList<>();
        list.add(new Fruit("Apple", 2000));
        list.add(new Fruit("Orange", 3000));
        list.add(new Fruit("Banana", 1000));

        System.out.println("원본 : " + list);

        Collections.sort(list);                                  // 빈칸 1
        System.out.println("오름차순 : " + list);

        Collections.sort(list, Collections.reverseOrder());      // 빈칸 2
        System.out.println("내림차순 : " + list);

        list.sort(Comparator.comparing(Fruit::getName));         // 💡 이름순 (Comparator)
        System.out.println("이름순 : " + list);

        List<String> words = new ArrayList<>(List.of("banana", "Apple", "Cherry"));   // 💡 문자열 정렬
        Collections.sort(words);
        System.out.println("기본 정렬 : " + words);
        Collections.sort(words, String.CASE_INSENSITIVE_ORDER);
        System.out.println("CASE_INSENSITIVE_ORDER : " + words);
        String[] arr = words.toArray(new String[0]);
        Arrays.sort(arr, Collections.reverseOrder(String.CASE_INSENSITIVE_ORDER));
        System.out.println("대소문자 구분 없이 내림차순 : " + Arrays.toString(arr));
    }

    static class Fruit implements Comparable<Fruit> {
        private String name;
        private int price;

        public Fruit(String name, int price) {
            this.name = name;
            this.price = price;
        }

        public String getName() {                    // 💡 이름순 정렬(Comparator)용
            return name;
        }

        @Override
        public int compareTo(Fruit other) {          // price 기준 오름차순
            return Integer.compare(this.price, other.price);
        }

        @Override
        public String toString() {
            return "[ " + name + ": " + price + " ]";
        }
    }
}
