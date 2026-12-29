/**
 * [12-1 쓰레드 기초] join() 을 사용하지 않은 예 : 1~1000 합을 계산하는 쓰레드를 기다리지 않음
 * 해설 · 실행 결과 → README.md
 */
public class ExampleNonJoin {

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

        System.out.println("sum: " + sumThread.getSum());   // 계산이 끝나기 전에 읽는다
    }
}
