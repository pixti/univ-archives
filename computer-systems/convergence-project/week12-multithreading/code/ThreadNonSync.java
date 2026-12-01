/**
 * [12-2 쓰레드 동기화] 동기화하지 않은 출금 : 두 쓰레드가 계좌 하나에서 출금 → 잔액이 음수가 됨 (💡 슬라이드 코드로 만든 파일)
 * 해설 · 실행 결과 → README.md
 */
public class ThreadNonSync {

    static class Account {
        int balance = 1000;

        public void withdraw(int money) {      // ⚠ synchronized 없음
            if (balance >= money) {
                try {
                    Thread.sleep(1000);        // 조건 검사와 출금 사이에 다른 쓰레드가 끼어들 시간
                } catch (Exception e) {}
                balance -= money;
            }
        }
    }

    static class Withdraw implements Runnable {
        Account acc = new Account();           // Runnable 객체 하나 → 두 쓰레드가 acc 를 공유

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
