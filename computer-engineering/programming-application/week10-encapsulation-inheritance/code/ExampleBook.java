public class ExampleBook {
    public static void main(String[] args) {
        System.out.println("=== 1. 캡슐화(Getter/Setter)와 유효성 검증 ===");
        Book b1 = new Book();
        b1.setAuthor("Tom");
        b1.setTitle("Java");
        b1.setNumberOfPages(-100); // 잘못된 값 차단
        b1.setNumberOfPages(123);
        System.out.println("b1: " + b1.getAuthor() + " / " + b1.getTitle()
                + " (" + b1.getNumberOfPages() + "p)");

        System.out.println("\n=== 2. 생성자 오버로딩과 this 초기화 ===");
        Book b2 = new Book("C++", "Mary", 567);
        System.out.println("b2: " + b2);

        System.out.println("\n=== 3. 상속(extends) · super() · @Override ===");
        ScienceBook sb1 = new ScienceBook();
        sb1.setAuthor("Ann Kim");
        sb1.setArea("Physics");
        System.out.println("sb1 저자: " + sb1.getAuthor()
                + " -> getInitials(): " + sb1.getInitials());

        ScienceBook sb2 = new ScienceBook("Flutter", "Jimmy Park", 999, "Computer");
        System.out.println("sb2 정보: " + sb2.getTitle() + " | " + sb2.getAuthor()
                + " | " + sb2.getNumberOfPages() + "p | " + sb2.getArea());
        System.out.println("sb2 getInitials(): " + sb2.getInitials());

        System.out.println("\n=== 4. 업캐스팅과 동적 바인딩 ===");
        Book polyRef = sb2; // 부모 타입으로 자식 객체 참조
        System.out.println("polyRef.getInitials(): " + polyRef.getInitials());
    }
}
