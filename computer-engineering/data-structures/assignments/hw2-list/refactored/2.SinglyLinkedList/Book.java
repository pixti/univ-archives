public class Book implements Comparable<Book> {
    private final String date;
    private final String title;

    public Book(String date, String title) {
        this.date = date;
        this.title = title;
    }

    public String getDate() {
        return date;
    }

    public String getTitle() {
        return title;
    }

    @Override
    public int compareTo(Book other) {
        int dateCompare = this.date.compareTo(other.date);
        if (dateCompare != 0) {
            return dateCompare;
        }
        return this.title.compareTo(other.title);
    }

    @Override
    public String toString() {
        return date + " " + title;
    }
}
