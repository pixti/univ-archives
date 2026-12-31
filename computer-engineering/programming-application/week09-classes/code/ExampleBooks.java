public class ExampleBooks {
    public static void main(String[] args) {
        System.out.println("=== 1. 기본 생성자 + Setter 설정 (ExampleBooks) ===");
        Book defaultBook = new Book();
        defaultBook.setTitle("Thinking in Java");
        defaultBook.setAuthor("Bruce Eckel");
        defaultBook.setNumberOfPages(1129);
        System.out.println(defaultBook.formatSummary());

        System.out.println("\n=== 2. 생성자 오버로딩 비교 (ExampleBooks3) ===");
        Book bookWithoutIsbn = new Book("Thinking in Java", "Bruce Eckel", 1129);
        Book bookWithIsbn = new Book("Thinking in Java", "Bruce Eckel", 1129, "0-13-027363-5");
        Book customBook = new Book("자바의 정석", "Tommy Kim", 333);
        System.out.println(bookWithoutIsbn.formatSummary());
        System.out.println(bookWithIsbn.formatSummary());
        System.out.println(customBook.getAuthor() + " -> Initials: " + customBook.getInitials());

        System.out.println("\n=== 3. 객체 배열 Book[] 생성 및 순회 (ExampleBooks5) ===");
        final int SHELF_SIZE = 3;
        Book[] shelf = new Book[SHELF_SIZE];
        shelf[0] = new Book("Thinking in Java", "Bruce Eckel", 1129);
        shelf[1] = new Book("Java in a nutshell", "David Flanagan", 353);
        shelf[2] = new Book("Java network programming", "Elliott Rusty Harold", 649);

        for (int i = 0; i < shelf.length; i++) {
            System.out.println("Initials: " + shelf[i].getInitials()
                    + " (" + shelf[i].getTitle() + ")");
        }
    }
}
