import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

public class MemberListApp {
    private static final int MENU_PRINT_ASC = 1;
    private static final int MENU_PRINT_DESC = 2;
    private static final int MENU_INSERT_MEMBER = 3;
    private static final int MENU_DELETE_MEMBER = 4;
    private static final int MENU_PRINT_FROM_TARGET = 5;
    private static final int MENU_SAVE_AND_EXIT = 6;
    private static final char SPACE = ' ';

    private final CircularDoublyLinkedList<Member> memberList;

    public MemberListApp() {
        this.memberList = new CircularDoublyLinkedList<>();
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
        System.out.println("==========================================");
        System.out.println("(1) Print all in ascending order");
        System.out.println("(2) Print all in descending order");
        System.out.println("(3) Insert new member");
        System.out.println("(4) Delete member");
        System.out.println("(5) Print all from targeted member");
        System.out.println("(6) Save to file and Exit");
        System.out.println("==========================================");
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
            case MENU_PRINT_ASC:
                memberList.forEachAscending(System.out::println);
                break;
            case MENU_PRINT_DESC:
                memberList.forEachDescending(System.out::println);
                break;
            case MENU_INSERT_MEMBER:
                System.out.print("Input member_name, phone_number: ");
                insertMemberFromLine(sc.nextLine());
                break;
            case MENU_DELETE_MEMBER:
                System.out.print("Input member_name: ");
                deleteMemberByName(sc.nextLine().trim());
                break;
            case MENU_PRINT_FROM_TARGET:
                System.out.print("Input member_name: ");
                printFromTarget(sc.nextLine().trim());
                break;
            case MENU_SAVE_AND_EXIT:
                saveToFile(filePath);
                System.out.println("[END]");
                break;
            default:
                break;
        }
    }

    private void insertMemberFromLine(String rawLine) {
        Member member = parseMember(rawLine);
        if (member != null) {
            memberList.insertAscending(member);
        }
    }

    private Member parseMember(String rawLine) {
        String line = rawLine.trim();
        int spaceIdx = line.indexOf(SPACE);
        if (spaceIdx == -1) {
            return null;
        }
        String name = line.substring(0, spaceIdx);
        String phone = line.substring(spaceIdx + 1).trim();
        return new Member(name, phone);
    }

    private void deleteMemberByName(String memberName) {
        if (!memberName.isEmpty()) {
            memberList.removeAscending(new Member(memberName, ""));
        }
    }

    private void printFromTarget(String memberName) {
        if (!memberName.isEmpty()) {
            memberList.forEachFromTarget(new Member(memberName, ""), System.out::println);
        }
    }

    private void loadFromFile(String filePath) {
        File file = new File(filePath);
        if (!file.exists()) {
            return;
        }
        try (Scanner fileScanner = new Scanner(file, StandardCharsets.UTF_8)) {
            while (fileScanner.hasNextLine()) {
                insertMemberFromLine(fileScanner.nextLine());
            }
        } catch (IOException e) {
            System.out.println("Failed to read file: " + filePath);
        }
    }

    private void saveToFile(String filePath) {
        try (PrintWriter writer = new PrintWriter(filePath, StandardCharsets.UTF_8)) {
            memberList.forEachAscending(member -> writer.println(member.toString()));
        } catch (IOException e) {
            System.out.println("Failed to save file: " + filePath);
        }
    }
}
