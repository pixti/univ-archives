/**
 * [12강 실습] 2. 배열로 만드는 지네릭 큐 Queue<T> (원형 큐, enqueue / dequeue)
 * 문제 · 해설 · 실행 결과 · 필기 → README.md
 */
public class ArrayQueueTest {
    public static void main(String[] args) {
        Queue<Integer> q = new Queue<Integer>();
        System.out.println("Queue 삽입 데이터 : 34,26,68,20,24,23");

        q.enqueue(34);
        q.enqueue(26);
        q.enqueue(68);
        q.enqueue(20);
        q.enqueue(24);
        q.enqueue(23);                             // 기본 용량 5 → 6 번째에서 확장

        System.out.println("q.dequeue() : " + q.dequeue());
        System.out.println("q.dequeue() : " + q.dequeue());
        System.out.println("q.dequeue() : " + q.dequeue());
        System.out.println("q.dequeue() : " + q.dequeue());
        System.out.println("q.dequeue() : " + q.dequeue());
        System.out.println("q.dequeue() : " + q.dequeue());

        try {                                      // 💡 확인용 : 빈 큐에서 꺼내기
            q.dequeue();
        } catch (IllegalStateException e) {
            System.out.println("빈 큐에서 dequeue() → " + e.getMessage());
        }
    }
}

// 배열로 만든 지네릭 원형 큐 (⚠ import java.util.*; 를 쓰면 java.util.Queue 와 이름이 겹친다)
class Queue<T> {
    private Object[] data;
    private int front = 0;                         // 꺼낼 위치
    private int rear = 0;                          // 넣을 위치
    private int size = 0;                          // 저장된 개수 (비었는지 · 가득 찼는지 구분)

    public Queue() {
        this(5);
    }

    public Queue(int capacity) {
        data = new Object[capacity];
    }

    public void enqueue(T item) {
        if (size == data.length) {                 // 가득 차면 확장
            resize();
        }
        data[rear] = item;
        rear = (rear + 1) % data.length;           // 끝에 닿으면 0 으로 돌아간다 (원형)
        size++;
    }

    @SuppressWarnings("unchecked")                 // 💡 Object → T 형변환 경고 끄기 (원래 코드에는 없음)
    public T dequeue() {
        if (isEmpty()) {
            throw new IllegalStateException("큐가 비어 있습니다.");
        }
        T item = (T) data[front];
        data[front] = null;                        // 꺼낸 객체를 더 이상 참조하지 않게 (GC 회수)
        front = (front + 1) % data.length;
        size--;
        return item;
    }

    public boolean isEmpty() {
        return size == 0;
    }

    public int size() {
        return size;
    }

    private void resize() {
        Object[] newData = new Object[data.length * 2];
        for (int i = 0; i < size; i++) {
            newData[i] = data[(front + i) % data.length];   // front 부터 size 개를 순서대로
        }
        data = newData;
        front = 0;
        rear = size;
    }
}
