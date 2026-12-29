/**
 * [12-1 쓰레드 기초] join() 을 사용한 예 : 계산 쓰레드가 끝날 때까지 기다린 뒤 결과 출력
 * 해설 · 실행 결과 → README.md
 */
public class ExampleJoin {

    static class SumThread extends Thread {
        private long sum = 0;

        public long getSum() {
            return sum;
        }

        @Override
        public void run() {
            for (int i = 1; i <= 1000; i++) {
                sum += i;
            }
        }
    }

    public static void main(String[] args) {
        SumThread sumThread = new SumThread();
        sumThread.start();

        try {
            sumThread.join();                  // sumThread 가 끝날 때까지 main 쓰레드가 대기
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        System.out.println("sum: " + sumThread.getSum());
    }
}
