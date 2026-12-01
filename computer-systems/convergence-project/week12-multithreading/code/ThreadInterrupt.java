/**
 * [12-1 쓰레드 기초] 다른 쓰레드 종료 : interrupt() 메소드 사용 (💡 슬라이드 코드로 만든 파일)
 * 해설 · 실행 결과 → README.md
 */
public class ThreadInterrupt {

    static class TimerThread extends Thread {
        int n = 0;

        @Override
        public void run() {
            while (true) {
                System.out.println(n);         // 화면에 카운트 값 출력
                n++;
                try {
                    sleep(1000);
                } catch (InterruptedException e) {
                    System.out.println("InterruptedException 발생 → run() 에서 return");   // 💡 확인용
                    return;                    // 예외를 받고 스스로 리턴하여 종료
                }
            }
        }
    }

    public static void main(String[] args) {
        TimerThread th = new TimerThread();
        th.start();

        th.interrupt();                        // TimerThread 강제 종료 (요청)
    }
}
