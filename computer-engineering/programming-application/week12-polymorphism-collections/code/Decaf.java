public class Decaf extends Coffee {
    public static final String MENU_NAME = "디카페인";
    public static final int UNIT_PRICE = 3000;

    public Decaf() {
        this(0);
    }

    public Decaf(int count) {
        super(MENU_NAME, UNIT_PRICE, count);
    }
}
