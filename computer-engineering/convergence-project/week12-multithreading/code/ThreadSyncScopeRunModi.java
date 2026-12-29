/**
 * [12-2 쓰레드 동기화] 동기화 범위 (Runnable 이용, 객체 생성 방법 변경) : Counter 를 Runnable 안에서 new
 * 해설 · 실행 결과 → README.md
 */
public class ThreadSyncScopeRunModi {

    static class Counter {
        long count = 0;

        public synchronized void add(long value) {
            this.count += value;
            System.out.println(Thread.currentThread().getId() + " : " + this.count);
        }
    }

    static class CounterThread implements Runnable {
        protected Counter counter = new Counter();   // Runnable 객체마다 Counter 가 하나씩 생긴다

        @Override
        public void run() {
            for (int i = 0; i < 10; i++) {
                counter.add(i);
            }
        }
    }

    public static void main(String[] args) throws InterruptedException {
        System.out.println("---- (1) Runnable 1개로 쓰레드 2개 ----");
        oneRunnable();
        System.out.println("---- (2) Runnable 2개로 쓰레드 2개 ----");
        twoRunnables();
    }

    // (1) Runnable 1개 → 그 안의 Counter 1개를 두 쓰레드가 공유
    static void oneRunnable() throws InterruptedException {
        Runnable rA = new CounterThread();
        Thread threadA = new Thread(rA);
        Thread threadB = new Thread(rA);

        threadA.start();
        threadB.start();
        threadA.join();                        // 💡 (2) 의 출력과 섞이지 않도록 기다림
        threadB.join();
    }

    // (2) Runnable 2개 → Counter 도 2개, 공유하지 않음
    static void twoRunnables() throws InterruptedException {
        Runnable rA = new CounterThread();
        Runnable rB = new CounterThread();
        Thread threadA = new Thread(rA);
        Thread threadB = new Thread(rB);

        threadA.start();
        threadB.start();
        threadA.join();
        threadB.join();
    }
}
