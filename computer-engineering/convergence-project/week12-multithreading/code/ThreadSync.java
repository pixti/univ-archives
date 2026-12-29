/**
 * [12-2 쓰레드 동기화] synchronized 메소드로 출금 동기화 : 잔액이 음수가 되지 않음
 * 해설 · 실행 결과 → README.md
 */
public class ThreadSync {

    static class Account {
        int balance = 1000;

        // synchronized 키워드를 추가하여 간단히 동기화 문제 해결
        public synchronized void withdraw(int money) {
            if (balance >= money) {
                try {
                    Thread.sleep(1000);
                } catch (Exception e) {}
                balance -= money;
            }
        }
    }

    static class Withdraw implements Runnable {
        Account acc = new Account();

        @Override
        public void run() {
            while (acc.balance > 0) {
                // 100, 200, 300 중의 한 값을 임의로 선택해서 출금(withdraw)
                int money = (int) (Math.random() * 3 + 1) * 100;
                acc.withdraw(money);
                System.out.println("balance:" + acc.balance);
            }
        }
    }

    public static void main(String[] args) {
        Runnable r = new Withdraw();
        Thread t1 = new Thread(r);
        Thread t2 = new Thread(r);

        t1.start();
        t2.start();
    }
}
