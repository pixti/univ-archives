/**
 * [12-1 쓰레드 기초] Runnable 인터페이스를 구현하여 쓰레드 만들기 (1초마다 카운트)
 * 해설 · 실행 결과 → README.md
 */
public class TestRunnable {

    // Runnable 을 구현한 클래스 : 쓰레드가 "할 일"(run) 만 가지고 있다
    static class TimerRunnable implements Runnable {
        int n = 0;

        @Override
        public void run() {
            System.out.println("쓰레드 실행");
            while (true) {                     // 무한루프 실행
                System.out.println(n);
                n++;
                try {
                    Thread.sleep(1000);        // Thread 를 상속하지 않았으므로 Thread.sleep() 으로 호출
                } catch (InterruptedException e) {
                    return;
                }
            }
        }
    }

    public static void main(String[] args) {
        Runnable r = new TimerRunnable();
        Thread th = new Thread(r);             // 쓰레드 객체는 직접 만들어야 한다
        th.start();
    }
}
