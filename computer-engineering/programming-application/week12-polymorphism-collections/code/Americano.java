public class Americano extends Coffee {
    public static final String MENU_NAME = "아메리카노";
    public static final int UNIT_PRICE = 2000;

    public Americano() {
        this(0);
    }

    public Americano(int count) {
        super(MENU_NAME, UNIT_PRICE, count);
    }
}
