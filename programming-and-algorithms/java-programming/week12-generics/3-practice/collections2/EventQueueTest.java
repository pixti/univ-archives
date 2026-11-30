import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.PriorityQueue;

/**
 * [12강 실습] 2. PriorityQueue 실습 (e) : 시작 시간 순서대로 이벤트 처리 (Comparable / Comparator 클래스 / 익명 클래스 / Comparator.comparing)
 * 문제 · 해설 · 실행 결과 · 필기 → README.md
 */
public class EventQueueTest {
    public static void main(String[] args) {
        System.out.println("---- 방법 1 : Comparable ----");
        PriorityQueue<ComparableEvent> q1 = new PriorityQueue<>();   // 기준을 따로 안 줘도 됨
        q1.add(new ComparableEvent("Event 1", LocalDateTime.of(2022, 1, 1, 10, 0)));
        q1.add(new ComparableEvent("Event 2", LocalDateTime.of(2022, 1, 1, 12, 0)));
        q1.add(new ComparableEvent("Event 3", LocalDateTime.of(2022, 1, 1, 11, 0)));
        while (!q1.isEmpty()) {
            ComparableEvent event = q1.poll();
            System.out.println("Scheduled event: " + event.getName());
        }

        System.out.println("---- 방법 2 : Comparator 클래스 ----");
        schedule(new PriorityQueue<Event>(new EventComparator()));

        System.out.println("---- 방법 3 : 익명 클래스 ----");
        schedule(new PriorityQueue<Event>(new Comparator<Event>() {
            public int compare(Event o1, Event o2) {
                return o1.getStartTime().compareTo(o2.getStartTime());
            }
        }));

        System.out.println("---- 방법 4 : Comparator.comparing + 메소드 참조 ----");
        schedule(new PriorityQueue<>(Comparator.comparing(Event::getStartTime)));

        System.out.println("---- 정렬 기준이 없으면 ----");   // 💡 확인용
        try {
            PriorityQueue<Event> noOrder = new PriorityQueue<>();
            noOrder.add(new Event("Event 1", LocalDateTime.of(2022, 1, 1, 10, 0)));
        } catch (ClassCastException e) {
            System.out.println("ClassCastException : Event 는 Comparable 이 아니다");
        }
    }

    // 방법 2 ~ 4 에서 공통으로 쓰는 부분 : 이벤트 3 개를 넣고 시작 시간 순서대로 꺼낸다
    static void schedule(PriorityQueue<Event> eventQueue) {
        eventQueue.add(new Event("Event 1", LocalDateTime.of(2022, 1, 1, 10, 0)));
        eventQueue.add(new Event("Event 2", LocalDateTime.of(2022, 1, 1, 12, 0)));
        eventQueue.add(new Event("Event 3", LocalDateTime.of(2022, 1, 1, 11, 0)));

        while (!eventQueue.isEmpty()) {
            Event event = eventQueue.poll();
            System.out.println("Scheduled event: " + event.getName());
        }
    }

    // 방법 1 : Event 내부에 정렬 기준 정의 (문제의 이름은 Event)
    static class ComparableEvent implements Comparable<ComparableEvent> {
        private String name;
        private LocalDateTime startTime;

        public ComparableEvent(String name, LocalDateTime startTime) {
            this.name = name;
            this.startTime = startTime;
        }

        public String getName() { return name; }
        public LocalDateTime getStartTime() { return startTime; }

        @Override
        public int compareTo(ComparableEvent e) {
            return this.startTime.compareTo(e.startTime);   // 이른 시간일수록 작다
        }
    }

    // 방법 2 ~ 4 : Comparable 을 구현하지 않은 Event
    static class Event {
        private String name;
        private LocalDateTime startTime;

        public Event(String name, LocalDateTime startTime) {
            this.name = name;
            this.startTime = startTime;
        }

        public String getName() { return name; }
        public LocalDateTime getStartTime() { return startTime; }
    }

    // 방법 2 : 정렬 기준을 별도 클래스로 분리
    static class EventComparator implements Comparator<Event> {
        @Override
        public int compare(Event o1, Event o2) {
            return o1.getStartTime().compareTo(o2.getStartTime());
        }
    }
}
