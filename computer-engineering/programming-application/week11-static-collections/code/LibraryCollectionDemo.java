import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;

public class LibraryCollectionDemo {
    public static void main(String[] args) {
        System.out.println("=== 1. static(클래스 변수) 공유와 일괄 변경 ===");
        // 인터페이스(List) 타입으로 선언하고 제네릭(<Book>)과 다이아몬드 연산자(<>) 사용
        List<Book> library = new ArrayList<>();
        library.add(new Book("Java", "Tommy Kim", 343));
        library.add(new Book("Python", "Jane", 200));
        library.add(new Book("C++", "Park", 400));

        printBooks("변경 전 도서 목록", library);

        // 클래스 이름으로 static 변수 한 번만 변경하면 모든 인스턴스에 즉시 반영
        Book.setOwner("국립중앙도서관");
        printBooks("Book.setOwner() 변경 후 도서 목록", library);

        System.out.println("\n=== 2. List 인터페이스 다형성: 구현체 교체(ArrayList -> LinkedList) ===");
        // 좌변이 List<Book>이므로 구현체를 LinkedList로 교체해도 printBooks() 등 하위 코드 수정 0줄
        List<Book> backupList = new LinkedList<>(library);
        backupList.add(new Book("Data Structures", "Hyuna Lee", 512));
        printBooks("LinkedList 구현체로 교체된 목록", backupList);
    }

    private static void printBooks(String header, List<Book> books) {
        System.out.println("-- " + header + " (총 " + books.size() + "권) --");
        for (Book book : books) {
            System.out.println("  " + book);
        }
    }
}
