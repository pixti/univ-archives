import java.util.Scanner;

/**
 * [12강 과제] 2. 집합을 구현하는 지네릭 클래스 Set<T> (중복 검사 add, 배열 확장, 메뉴 1.ADD 2.PRINT 3.EXIT)
 * 문제 · 해설 · 실행 결과 · 필기 → README.md
 */
public class SetTest {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        Set<Integer> set = new Set<>();

        while (true) {
            System.out.println("1. ADD   2.PRINT   3.EXIT");
            int menu = sc.nextInt();

            switch (menu) {
                case 1:
                    System.out.print("Input Data : ");
                    int value = sc.nextInt();
                    if (!set.add(value)) {               // int → Integer 자동 박싱
                        System.out.println("이미 존재하는 데이터입니다.");
                    }
                    break;
                case 2:
                    set.print();
                    break;
                case 3:
                    System.out.println("종료!!!");
                    sc.close();
                    return;                              // break 는 switch 만 빠져나오므로 return 으로 main 종료
                default:
                    System.out.println("잘못된 메뉴입니다.");
            }
        }
    }
}

// 집합 : 모든 데이터가 유일해야 한다 (⚠ java.util.Set 과 이름이 같으므로 import java.util.*; 는 피한다)
class Set<T> {
    private T[] data;
    private int size;

    @SuppressWarnings("unchecked")
    public Set(int capacity) {
        data = (T[]) new Object[capacity];               // new T[capacity] 는 불가능 (타입 소거)
        size = 0;
    }

    public Set() {
        this(10);
    }

    public boolean contains(T item) {
        for (int i = 0; i < size; i++) {
            if (data[i].equals(item)) {                  // == 가 아니라 equals()
                return true;
            }
        }
        return false;
    }

    public boolean add(T item) {
        if (item == null) {
            return false;
        }
        if (contains(item)) {                            // 이미 있으면 추가하지 않는다
            return false;
        }
        if (size == data.length) {                       // 배열이 꽉 차면 2 배로 늘린다
            grow();
        }
        data[size++] = item;
        return true;
    }

    @SuppressWarnings("unchecked")
    private void grow() {
        T[] newData = (T[]) new Object[data.length * 2];
        for (int i = 0; i < size; i++) {
            newData[i] = data[i];
        }
        data = newData;
    }

    public int size() {
        return size;
    }

    public void print() {
        System.out.print("Set = [ ");
        for (int i = 0; i < size; i++) {
            System.out.print(data[i] + " ");
        }
        System.out.println("]");
    }
}
