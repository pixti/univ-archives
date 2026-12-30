public class Member implements Comparable<Member> {
    private static final String DISPLAY_BOOK_DELIMITER = "/";

    private final String name;
    private final String phone;
    private final SinglyLinkedList<Book> bookList;

    public Member(String name, String phone) {
        this.name = name;
        this.phone = phone;
        this.bookList = new SinglyLinkedList<>();
    }

    public String getName() {
        return name;
    }

    public String getPhone() {
        return phone;
    }

    public void addBookFirst(Book book) {
        bookList.addFirst(book);
    }

    @Override
    public int compareTo(Member other) {
        return this.name.compareTo(other.name);
    }

    public String toString(String bookDelimiter) {
        if (bookList.isEmpty()) {
            return name + " " + phone;
        }
        return name + " " + phone + " " + bookList.join(bookDelimiter);
    }

    @Override
    public String toString() {
        return toString(DISPLAY_BOOK_DELIMITER);
    }
}
