/**
 * [12-1 쓰레드 기초] Thread 클래스를 상속하여 쓰레드 만들기 (1초마다 카운트)
 * 해설 · 실행 결과 → README.md
 */
public class TestThread {

    // 쓰레드 클래스 정의 : Thread 를 상속하고 run() 을 오버라이딩
    static class TimerThread extends Thread {
        int n = 0;

        @Override
        public void run() {                    // 쓰레드 코드
            System.out.println("쓰레드 실행");
            while (true) {                     // 무한루프 실행
                System.out.println(n);
                n++;
                try {
                    sleep(1000);               // 1초 동안 잠을 잔 후 깨어남 (Thread 의 메소드라 바로 호출)
                } catch (InterruptedException e) {
                    return;
                }
            }
        }
    }

    public static void main(String[] args) {
        TimerThread th = new TimerThread();    // 쓰레드 객체 생성
        th.start();                            // 쓰레드 시작 → JVM 이 run() 을 호출
    }
}
