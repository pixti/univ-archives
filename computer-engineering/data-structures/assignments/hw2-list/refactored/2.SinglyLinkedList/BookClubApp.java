import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

public class BookClubApp {
    private static final int MENU_PRINT_ALL = 1;
    private static final int MENU_INSERT_MEMBER = 2;
    private static final int MENU_ADD_BOOK = 3;
    private static final int MENU_REMOVE_MEMBER = 4;
    private static final int MENU_SAVE_AND_EXIT = 5;

    private static final String SCREEN_BOOK_DELIMITER = "/";
    private static final String FILE_BOOK_DELIMITER = "+";
    private static final char SPACE = ' ';
    private static final char PLUS = '+';

    private final SinglyLinkedList<Member> memberList;

    public BookClubApp() {
        this.memberList = new SinglyLinkedList<>();
    }

    public void run(String filePath) {
        loadFromFile(filePath);
        try (Scanner sc = new Scanner(System.in)) {
            int selection;
            do {
                selection = printAndReadMenu(sc);
                runMenu(selection, sc, filePath);
            } while (selection != MENU_SAVE_AND_EXIT);
        }
    }

    private int printAndReadMenu(Scanner sc) {
        System.out.println("==========================");
        System.out.println("(1) Print all in ascending order");
        System.out.println("(2) Insert new member");
        System.out.println("(3) Add new book");
        System.out.println("(4) Remove member");
        System.out.println("(5) Save to file and Exit");
        System.out.println("==========================");
        System.out.print("Select menu: ");
        if (!sc.hasNextInt()) {
            return MENU_SAVE_AND_EXIT;
        }
        int selection = sc.nextInt();
        sc.nextLine();
        return selection;
    }

    private void runMenu(int selection, Scanner sc, String filePath) {
        switch (selection) {
            case MENU_PRINT_ALL:
                printAllMembers();
                break;
            case MENU_INSERT_MEMBER:
                System.out.print("Input member_name, phone_number, date and book: ");
                addMemberFromLine(sc.nextLine());
                break;
            case MENU_ADD_BOOK:
                System.out.print("Input a member_name, date and book: ");
                addBooksFromUserLine(sc.nextLine());
                break;
            case MENU_REMOVE_MEMBER:
                System.out.print("Input member_name: ");
                removeMemberByName(sc.nextLine().trim());
                break;
            case MENU_SAVE_AND_EXIT:
                saveToFile(filePath);
                System.out.println("[END]");
                break;
            default:
                break;
        }
    }

    private void printAllMembers() {
        memberList.forEach(member -> System.out.println(member.toString(SCREEN_BOOK_DELIMITER)));
    }

    private void addMemberFromLine(String rawLine) {
        String line = rawLine.trim();
        if (line.isEmpty()) {
            return;
        }
        Member member = parseMemberWithBooks(line);
        if (member != null) {
            memberList.insertAscending(member);
        }
    }

    private Member parseMemberWithBooks(String line) {
        int firstSpace = line.indexOf(SPACE);
        if (firstSpace == -1) {
            return null;
        }
        String name = line.substring(0, firstSpace);
        int secondSpace = line.indexOf(SPACE, firstSpace + 1);
        if (secondSpace == -1) {
            String phone = line.substring(firstSpace + 1).trim();
            return new Member(name, phone);
        }
        String phone = line.substring(firstSpace + 1, secondSpace);
        String booksPart = line.substring(secondSpace + 1).trim();
        Member member = new Member(name, phone);
        addBooksToMember(member, booksPart);
        return member;
    }

    private void addBooksFromUserLine(String rawLine) {
        String line = rawLine.trim();
        int firstSpace = line.indexOf(SPACE);
        if (firstSpace == -1) {
            return;
        }
        String memberName = line.substring(0, firstSpace);
        String booksPart = line.substring(firstSpace + 1).trim();
        Member targetMember = memberList.findAscending(new Member(memberName, ""));
        if (targetMember != null) {
            addBooksToMember(targetMember, booksPart);
        }
    }

    private void addBooksToMember(Member member, String booksPart) {
        if (booksPart.isEmpty()) {
            return;
        }
        int startIdx = 0;
        while (startIdx <= booksPart.length()) {
            int plusIdx = booksPart.indexOf(PLUS, startIdx);
            String token = (plusIdx == -1)
                    ? booksPart.substring(startIdx).trim()
                    : booksPart.substring(startIdx, plusIdx).trim();
            Book book = parseSingleBook(token);
            if (book != null) {
                member.addBookFirst(book);
            }
            if (plusIdx == -1) {
                break;
            }
            startIdx = plusIdx + 1;
        }
    }

    private Book parseSingleBook(String token) {
        int spaceIdx = token.indexOf(SPACE);
        if (spaceIdx == -1) {
            return null;
        }
        String date = token.substring(0, spaceIdx);
        String title = token.substring(spaceIdx + 1).trim();
        return new Book(date, title);
    }

    private void removeMemberByName(String memberName) {
        if (!memberName.isEmpty()) {
            memberList.removeAscending(new Member(memberName, ""));
        }
    }

    private void loadFromFile(String filePath) {
        File file = new File(filePath);
        if (!file.exists()) {
            return;
        }
        try (Scanner fileScanner = new Scanner(file, StandardCharsets.UTF_8)) {
            while (fileScanner.hasNextLine()) {
                addMemberFromLine(fileScanner.nextLine());
            }
        } catch (IOException e) {
            System.out.println("Failed to read file: " + filePath);
        }
    }

    private void saveToFile(String filePath) {
        try (PrintWriter writer = new PrintWriter(filePath, StandardCharsets.UTF_8)) {
            memberList.forEach(member -> writer.println(member.toString(FILE_BOOK_DELIMITER)));
        } catch (IOException e) {
            System.out.println("Failed to save file: " + filePath);
        }
    }
}
