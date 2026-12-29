import java.util.ArrayList;
import java.util.Random;

/**
 * [12강 실습] 1. 랜덤 리스트 RandomList<T> (지네릭 클래스, 내부 저장소 ArrayList)
 * 문제 · 해설 · 실행 결과 · 필기 → README.md
 */
public class RandomListTest {
    public static void main(String[] args) {
        RandomList<Integer> rl = new RandomList<Integer>();
        Random rnd = new Random();

        rl.add(12);
        rl.add(52);
        rl.add(38);
        rl.add(87);
        rl.add(28);
        rl.add(10);

        System.out.println("List 삽입 원소 : 12,52,38,87,28,10");
        System.out.println("랜덤 출력 값 : " + rl.select(rnd.nextInt(0, rl.getCount())));
        System.out.println("랜덤 출력 값 : " + rl.select(rnd.nextInt(0, rl.getCount())));
        System.out.println("랜덤 출력 값 : " + rl.select(rnd.nextInt(0, rl.getCount())));
        System.out.println("랜덤 출력 값 : " + rl.select(rnd.nextInt(0, rl.getCount())));

        System.out.println("---- 다른 풀이 : 배열로 직접 구현 ----");   // 💡 확인용
        ArrayRandomList<String> al = new ArrayRandomList<String>();
        for (int i = 0; i < 12; i++) {             // 기본 용량 10 을 넘겨서 확장이 일어나게 한다
            al.add("s" + i);
        }
        System.out.println("개수 : " + al.getCount() + ", select(0) : " + al.select(0) + ", select(11) : " + al.select(11));
    }
}

// 모든 타입의 객체를 저장할 수 있는 지네릭 클래스 (내부 저장소 : ArrayList)
class RandomList<T> {
    private ArrayList<T> list = new ArrayList<>();

    public void add(T item) {                      // 리스트 끝에 저장
        list.add(item);
    }

    public T select(int index) {                   // 인수로 주어진 위치의 값을 반환
        return list.get(index);
    }

    public int getCount() {                        // 저장된 요소 개수
        return list.size();
    }
}

// 다른 풀이 : ArrayList 없이 동적 배열의 원리를 직접 구현
class ArrayRandomList<T> {
    private Object[] data = new Object[10];        // new T[10] 은 불가능 → Object[] 사용
    private int count = 0;

    public void add(T item) {
        if (count == data.length) {                // 용량이 다 차면
            Object[] newData = new Object[data.length * 2];    // 더 큰 배열을 만들고
            System.arraycopy(data, 0, newData, 0, count);      // 기존 데이터를 복사
            data = newData;
        }
        data[count++] = item;                      // 끝에 저장한 뒤 개수 증가
    }

    @SuppressWarnings("unchecked")
    public T select(int index) {
        if (index < 0 || index >= count)
            throw new IndexOutOfBoundsException("잘못된 인덱스 : " + index);
        return (T) data[index];                    // Object → T 로 형변환
    }

    public int getCount() {
        return count;
    }
}
