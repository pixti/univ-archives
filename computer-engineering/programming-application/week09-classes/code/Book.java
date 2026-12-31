public class Book {
    private static final String DEFAULT_TITLE = "제목없음";
    private static final String DEFAULT_AUTHOR = "작가미상";
    private static final int DEFAULT_PAGES = 0;
    private static final String DEFAULT_ISBN = "unknown";

    private String title;
    private String author;
    private int numberOfPages;
    private String isbn;

    // 1. 기본 생성자: this()로 다른 생성자에 기본값 초기화를 위임
    public Book() {
        this(DEFAULT_TITLE, DEFAULT_AUTHOR, DEFAULT_PAGES, DEFAULT_ISBN);
    }

    // 2. 저자만 전달받는 생성자 (9강 실습 확장 예시)
    public Book(String author) {
        this("C++", author, 999, DEFAULT_ISBN);
    }

    // 3. 3-인자 생성자 (ISBN 생략 시 "unknown" 적용)
    public Book(String title, String author, int numberOfPages) {
        this(title, author, numberOfPages, DEFAULT_ISBN);
    }

    // 4. 4-인자 주 생성자 (모든 필드 초기화 담당 — 중복 제거)
    public Book(String title, String author, int numberOfPages, String isbn) {
        this.title = title;
        this.author = author;
        this.numberOfPages = Math.max(0, numberOfPages);
        this.isbn = isbn;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        if (title != null && !title.isBlank()) {
            this.title = title;
        }
    }

    public String getAuthor() {
        return author;
    }

    public void setAuthor(String author) {
        if (author != null && !author.isBlank()) {
            this.author = author;
        }
    }

    public int getNumberOfPages() {
        return numberOfPages;
    }

    public void setNumberOfPages(int numberOfPages) {
        if (numberOfPages > 0) {
            this.numberOfPages = numberOfPages;
        } else {
            System.out.println("페이지는 0보다 커야 합니다.");
        }
    }

    public String getIsbn() {
        return isbn;
    }

    // 저자 이름에서 영문 대문자 이니셜을 추출 (예: "Bruce Eckel" -> "B.E.")
    public String getInitials() {
        StringBuilder initials = new StringBuilder();
        for (int i = 0; i < author.length(); i++) {
            char currentChar = author.charAt(i);
            if (currentChar >= 'A' && currentChar <= 'Z') {
                initials.append(currentChar).append('.');
            }
        }
        return initials.toString();
    }

    public String formatSummary() {
        return title + " : " + author + " : " + numberOfPages + " : " + isbn;
    }
}
