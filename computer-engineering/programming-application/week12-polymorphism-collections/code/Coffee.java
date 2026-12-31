public class Coffee {
    private String name;
    private int price;
    private int count;

    public Coffee(String name, int price, int count) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("커피 이름은 비어 있을 수 없습니다.");
        }
        if (price < 0 || count < 0) {
            throw new IllegalArgumentException("가격과 수량은 0 이상이어야 합니다.");
        }
        this.name = name;
        this.price = price;
        this.count = count;
    }

    // Pull Up Method: 모든 자식 커피 클래스가 공통으로 상속받아 사용하는 합계 계산
    public int getTotalPrice() {
        return price * count;
    }

    public String showOrder() {
        return this.name + ":" + this.count + "잔";
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        if (name != null && !name.isBlank()) {
            this.name = name;
        }
    }

    public int getPrice() {
        return price;
    }

    public void setPrice(int price) {
        if (price >= 0) {
            this.price = price;
        }
    }

    public int getCount() {
        return count;
    }

    public void setCount(int count) {
        if (count >= 0) {
            this.count = count;
        }
    }
}
