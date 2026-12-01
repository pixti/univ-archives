/**
 * [12-1 쓰레드 기초] [예제] ThreadSumMul 을 Runnable 인터페이스로 다시 작성 (💡 슬라이드 문제의 풀이)
 * 해설 · 실행 결과 → README.md
 */
public class ThreadSumMulRunnable {

    static class SumRunnable implements Runnable {
        @Override
        public void run() {
            int sum = 0;
            for (int i = 1; i <= 10; i++) {
                sum = sum + i;
                System.out.println(i + "더하기: " + sum);
            }
            System.out.println("1~10 합계 결과: " + sum);
        }
    }

    static class MulRunnable implements Runnable {
        @Override
        public void run() {
            int multiply = 1;
            for (int i = 1; i <= 10; i++) {
                multiply = multiply * i;
                System.out.println(i + "곱하기: " + multiply);
            }
            System.out.println("1~10 곱하기 결과: " + multiply);
        }
    }

    public static void main(String[] args) {
        Thread ths = new Thread(new SumRunnable());    // Runnable 객체를 Thread 생성자에 넘긴다
        ths.start();

        Thread thm = new Thread(new MulRunnable());
        thm.start();
    }
}
