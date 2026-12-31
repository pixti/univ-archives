import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class CafeOrderSystem {
    private static final int MENU_AMERICANO = 1;
    private static final int MENU_DECAF = 2;
    private static final int MENU_LATTE = 3;
    private static final int MENU_CHECKOUT = 4;
    private static final int MENU_CLEAR_CART = 5;
    private static final int MENU_ADMIN = 0;
    private static final int MENU_EXIT = 9;

    public static void main(String[] args) {
        if (args.length > 0 && "--demo".equals(args[0])) {
            runSampleOrderDemo();
            return;
        }
        runInteractiveCartSystem();
    }

    // 12강 Step 1 (CoffeeOrder): List<Coffee> 다형성 주문 내역서 자동 시연
    private static void runSampleOrderDemo() {
        List<Coffee> orderList = new ArrayList<>();
        orderList.add(new Americano(5));
        orderList.add(new Decaf(3));
        orderList.add(new Latte(2));

        System.out.println("========== 주문 내역서 ==========");
        int finalTotal = 0;
        for (Coffee item : orderList) {
            System.out.println(item.showOrder());
            finalTotal += item.getTotalPrice();
        }
        System.out.println("--------------------------------");
        System.out.printf("최종 결제 금액: %,d원%n", finalTotal);
        System.out.println("================================");
    }

    // 12강 Step 3 (CoffeeOrder2 리팩터링): 장바구니 · 결제 · 비우기 · 관리자 모드 · 안전 종료
    private static void runInteractiveCartSystem() {
        Scanner scanner = new Scanner(System.in);
        List<Coffee> cart = new ArrayList<>();
        int totalSalesCount = 0;
        int totalRevenue = 0;
        boolean isRunning = true;

        while (isRunning) {
            printCartStatus(cart);
            printMenu();

            if (!scanner.hasNextInt()) {
                System.out.println("숫자만 입력해 주세요.");
                scanner.next();
                continue;
            }
            int choice = scanner.nextInt();

            if (choice >= MENU_AMERICANO && choice <= MENU_LATTE) {
                addCoffeeToCart(scanner, cart, choice);
            } else if (choice == MENU_CHECKOUT) {
                if (cart.isEmpty()) {
                    System.out.println("결제할 상품이 없습니다.");
                } else {
                    int orderTotal = 0;
                    for (Coffee coffee : cart) {
                        orderTotal += coffee.getTotalPrice();
                        totalSalesCount += coffee.getCount();
                        totalRevenue += coffee.getTotalPrice();
                    }
                    System.out.printf("총 %,d원 결제가 완료되었습니다. (누적 매출 반영됨)%n", orderTotal);
                    cart.clear();
                }
            } else if (choice == MENU_CLEAR_CART) {
                if (cart.isEmpty()) {
                    System.out.println("장바구니가 이미 비어 있습니다.");
                } else {
                    cart.clear();
                    System.out.println("장바구니를 모두 비웠습니다.");
                }
            } else if (choice == MENU_ADMIN) {
                printAdminSummary(totalSalesCount, totalRevenue);
            } else if (choice == MENU_EXIT) {
                System.out.println("프로그램을 종료합니다. 이용해 주셔서 감사합니다!");
                isRunning = false;
            } else {
                System.out.println("잘못된 번호입니다. 다시 선택해 주세요.");
            }
        }
        scanner.close();
    }

    private static void printCartStatus(List<Coffee> cart) {
        System.out.println("\n[현재 장바구니]");
        if (cart.isEmpty()) {
            System.out.println("(비어 있음)");
            return;
        }
        int currentCartSum = 0;
        for (Coffee coffee : cart) {
            System.out.printf("- %s %d잔 (%,d원)%n",
                    coffee.getName(), coffee.getCount(), coffee.getTotalPrice());
            currentCartSum += coffee.getTotalPrice();
        }
        System.out.printf("현재 합계: %,d원%n", currentCartSum);
    }

    private static void printMenu() {
        System.out.println("\n[메뉴판]");
        System.out.printf("1. %s(%,d원) | 2. %s(%,d원) | 3. %s(%,d원)%n",
                Americano.MENU_NAME, Americano.UNIT_PRICE,
                Decaf.MENU_NAME, Decaf.UNIT_PRICE,
                Latte.MENU_NAME, Latte.UNIT_PRICE);
        System.out.println("4. 결제하기 | 5. 장바구니 비우기 | 0. 관리자모드 | 9. 종료");
        System.out.print("선택: ");
    }

    private static void addCoffeeToCart(Scanner scanner, List<Coffee> cart, int choice) {
        System.out.print("수량 입력: ");
        if (!scanner.hasNextInt()) {
            System.out.println("유효한 정수를 입력해 주세요.");
            scanner.next();
            return;
        }
        int amount = scanner.nextInt();
        if (amount <= 0) {
            System.out.println("수량은 1잔 이상이어야 합니다.");
            return;
        }
        if (choice == MENU_AMERICANO) {
            cart.add(new Americano(amount));
        } else if (choice == MENU_DECAF) {
            cart.add(new Decaf(amount));
        } else {
            cart.add(new Latte(amount));
        }
        System.out.println("장바구니에 담겼습니다.");
    }

    private static void printAdminSummary(int totalSalesCount, int totalRevenue) {
        System.out.println("\n[관리자 시스템]");
        System.out.println("총 판매 잔수: " + totalSalesCount + "잔");
        System.out.printf("누적 매출액: %,d원%n", totalRevenue);
    }
}
