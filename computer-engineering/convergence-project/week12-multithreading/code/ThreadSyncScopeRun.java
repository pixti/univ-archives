/**
 * [12-2 쓰레드 동기화] 동기화 범위 (Runnable 이용) : Runnable 과 Counter 객체를 몇 개 만드느냐에 따른 세 가지 경우
 * 해설 · 실행 결과 → README.md
 */
public class ThreadSyncScopeRun {

    static class Counter {
        long count = 0;

        public synchronized void add(long value) {
            this.count += value;
            System.out.println(Thread.currentThread().getId() + " : " + this.count);
        }
    }

    static class CounterThread implements Runnable {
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
        System.out.println("---- (1) Runnable 1개, Counter 1개 ----");
        oneRunnable();
        System.out.println("---- (2) Runnable 2개, Counter 1개 공유 ----");
        twoRunnablesSharedCounter();
        System.out.println("---- (3) Runnable 2개, Counter 2개 ----");
        twoRunnablesTwoCounters();
    }

    // (1) 같은 Runnable 객체로 쓰레드 2개 → Counter 1개 공유
    static void oneRunnable() throws InterruptedException {
        Counter counter = new Counter();
        Runnable rA = new CounterThread(counter);
        Thread threadA = new Thread(rA);
        Thread threadB = new Thread(rA);

        threadA.start();
        threadB.start();
        threadA.join();                        // 💡 다음 경우의 출력과 섞이지 않도록 기다림
        threadB.join();
    }

    // (2) Runnable 객체는 2개지만 같은 Counter 를 넘김 → Counter 1개 공유
    static void twoRunnablesSharedCounter() throws InterruptedException {
        Counter counter = new Counter();
        Runnable rA = new CounterThread(counter);
        Runnable rB = new CounterThread(counter);
        Thread threadA = new Thread(rA);
        Thread threadB = new Thread(rB);

        threadA.start();
        threadB.start();
        threadA.join();
        threadB.join();
    }

    // (3) Runnable 2개, Counter 2개 → 공유하지 않음
    static void twoRunnablesTwoCounters() throws InterruptedException {
        Counter counter1 = new Counter();
        Counter counter2 = new Counter();
        Runnable rA = new CounterThread(counter1);
        Runnable rB = new CounterThread(counter2);
        Thread threadA = new Thread(rA);
        Thread threadB = new Thread(rB);

        threadA.start();
        threadB.start();
        threadA.join();
        threadB.join();
    }
}
