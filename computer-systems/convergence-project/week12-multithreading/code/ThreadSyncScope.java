/**
 * [12-2 쓰레드 동기화] 동기화 범위 (Thread 상속) : 쓰레드 2개가 객체 1개 공유 / 객체 1개씩 사용
 * 해설 · 실행 결과 → README.md
 */
public class ThreadSyncScope {

    static class Counter {
        long count = 0;

        public synchronized void add(long value) {
            this.count += value;
            System.out.println(Thread.currentThread().getId() + " : " + this.count);
        }
    }

    static class CounterThread extends Thread {
        protected Counter counter = null;

        public CounterThread(Counter counter) {
            this.counter = counter;
        }

        @Override
        public void run() {
            for (int i = 0; i < 10; i++) {
                counter.add(i);
            }
        }
    }

    public static void main(String[] args) throws InterruptedException {
        System.out.println("---- (1) 쓰레드 2개 생성, 객체 1개 공유 사용 ----");
        shared();
        System.out.println("---- (2) 쓰레드 2개 생성, 객체 1개씩 독립적 사용 ----");
        separate();
    }

    // (1) 쓰레드 2개 생성, 객체 1개 공유 사용 → 동기화 제공
    static void shared() throws InterruptedException {
        Counter counter = new Counter();
        Thread threadA = new CounterThread(counter);
        Thread threadB = new CounterThread(counter);

        threadA.start();
        threadB.start();
        threadA.join();                        // 💡 (2) 의 출력과 섞이지 않도록 기다림
        threadB.join();
    }

    // (2) 쓰레드 2개 생성, 객체 1개씩 독립적 사용 → 서로 상관없이 동작
    static void separate() throws InterruptedException {
        Counter counter1 = new Counter();
        Counter counter2 = new Counter();
        Thread threadA = new CounterThread(counter1);
        Thread threadB = new CounterThread(counter2);

        threadA.start();
        threadB.start();
        threadA.join();
        threadB.join();
    }
}
