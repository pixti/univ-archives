public class Book {
    private static final String DEFAULT_TITLE = "제목없음";
    private static final String DEFAULT_AUTHOR = "작가미상";

    private String title;
    private String author;
    private int numberOfPages;

    public Book() {
        this(DEFAULT_TITLE, DEFAULT_AUTHOR, 0);
    }

    public Book(String title) {
        this(title, DEFAULT_AUTHOR, 0);
    }

    public Book(String title, String author, int numberOfPages) {
        this.title = title;
        this.author = author;
        if (numberOfPages >= 0) {
            this.numberOfPages = numberOfPages;
        }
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

    // 유효성 검증이 포함된 Setter (잘못된 음수 데이터 차단)
    public void setNumberOfPages(int numberOfPages) {
        if (numberOfPages > 0) {
            this.numberOfPages = numberOfPages;
        } else {
            System.out.println("[차단] 페이지는 0보다 커야 합니다. (입력값: " + numberOfPages + ")");
        }
    }

    // Character.isUpperCase()로 개선된 이니셜 추출 메서드
    public String getInitials() {
        StringBuilder initials = new StringBuilder();
        for (int i = 0; i < this.author.length(); i++) {
            char currentChar = this.author.charAt(i);
            if (Character.isUpperCase(currentChar)) {
                initials.append(currentChar).append('.');
            }
        }
        return initials.toString();
    }

    @Override
    public String toString() {
        return "Book{title='" + title + "', author='" + author + "', pages=" + numberOfPages + "}";
    }
}
