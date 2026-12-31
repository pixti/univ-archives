public class Book {
    // 모든 Book 인스턴스가 Method Area에서 공유하는 클래스 변수 (private 캡슐화)
    private static String owner = "구미도서관";

    private String title;
    private String author;
    private int numberOfPages;

    public Book(String title, String author, int numberOfPages) {
        this.title = title;
        this.author = author;
        this.numberOfPages = Math.max(0, numberOfPages);
    }

    // static 필드 접근은 클래스명(Book.getOwner / Book.setOwner)으로 호출하는 것이 표준
    public static String getOwner() {
        return owner;
    }

    public static void setOwner(String newOwner) {
        if (newOwner != null && !newOwner.isBlank()) {
            Book.owner = newOwner;
        }
    }

    public String getTitle() {
        return title;
    }

    public String getAuthor() {
        return author;
    }

    public int getNumberOfPages() {
        return numberOfPages;
    }

    @Override
    public String toString() {
        return String.format("[%s] %s (%s, %dp)", Book.owner, title, author, numberOfPages);
    }
}
