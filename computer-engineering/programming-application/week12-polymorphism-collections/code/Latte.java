public class Latte extends Coffee {
    public static final String MENU_NAME = "카페라떼";
    public static final int UNIT_PRICE = 4000;

    public Latte() {
        this(0);
    }

    public Latte(int count) {
        super(MENU_NAME, UNIT_PRICE, count);
    }
}
