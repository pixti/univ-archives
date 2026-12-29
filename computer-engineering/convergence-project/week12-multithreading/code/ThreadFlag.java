/**
 * [12-1 쓰레드 기초] 다른 쓰레드 종료 : flag 사용 (쓰레드 B 가 flag 를 보고 스스로 종료)
 * 해설 · 실행 결과 → README.md
 */
public class ThreadFlag {

    static class TimerThread extends Thread {
        int n = 0;
        boolean flag = false;                  // false 로 초기화

        public void finish() {
            flag = true;
        }

        @Override
        public void run() {
            while (true) {
                System.out.println(n);         // 화면에 카운트 값 출력
                n++;
                try {
                    sleep(1000);
                    if (flag == true)
                        return;                // 쓰레드 종료
                } catch (InterruptedException e) {
                    return;
                }
            }
        }
    }

    public static void main(String[] args) {
        TimerThread th = new TimerThread();
        th.start();

        th.finish();                           // TimerThread 강제 종료 (flag = true)
    }
}
