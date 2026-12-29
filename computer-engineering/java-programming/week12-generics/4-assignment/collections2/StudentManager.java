import java.util.Iterator;
import java.util.LinkedList;
import java.util.Scanner;

/**
 * [12강 과제] 4. 학생 정보 저장 · 검색 · 삭제 (LinkedList<Student>, getter / setter, 메뉴 시스템)
 * 문제 · 해설 · 실행 결과 · 필기 → README.md
 */
class Student {
    private String name;
    private String address;
    private String id;
    private String phone;

    public Student(String name, String address, String id, String phone) {
        this.name = name;
        this.address = address;
        this.id = id;
        this.phone = phone;
    }

    public String getName()    { return name; }
    public String getAddress() { return address; }
    public String getId()      { return id; }
    public String getPhone()   { return phone; }

    public void setName(String name)       { this.name = name; }
    public void setAddress(String address) { this.address = address; }
    public void setId(String id)           { this.id = id; }
    public void setPhone(String phone)     { this.phone = phone; }

    public void print() {
        System.out.println("학생 이름 : " + name);
        System.out.println("주     소 : " + address);
        System.out.println("학     번 : " + id);
        System.out.println("전화 번호 : " + phone);
    }
}

public class StudentManager {
    private static LinkedList<Student> list = new LinkedList<>();
    private static Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {
        while (true) {
            System.out.println("1. 학생정보 추가 2. 학생정보 검색 3. 학생정보 삭제 4.EXIT");
            System.out.print(">>");
            String menu = sc.nextLine().trim();

            switch (menu) {
                case "1": addStudent();    break;
                case "2": searchStudent(); break;
                case "3": deleteStudent(); break;
                case "4": sc.close(); return;
                default: System.out.println("잘못된 메뉴입니다.");
            }
        }
    }

    private static void addStudent() {
        System.out.print("학생 이름 : ");
        String name = sc.nextLine().trim();
        System.out.print("주     소 : ");
        String address = sc.nextLine().trim();
        System.out.print("학     번 : ");
        String id = sc.nextLine().trim();
        System.out.print("전화 번호 : ");
        String phone = sc.nextLine().trim();

        if (findById(id) != null) {
            System.out.println("이미 존재하는 학번입니다.");
            return;
        }
        list.add(new Student(name, address, id, phone));
    }

    private static void searchStudent() {
        System.out.print("학번 : ");
        String id = sc.nextLine().trim();
        Student s = findById(id);
        if (s != null) {
            s.print();
        } else {
            System.out.println("찾는 이름이 없습니다.");
        }
    }

    private static void deleteStudent() {
        System.out.print("학번 : ");
        String id = sc.nextLine().trim();
        Iterator<Student> it = list.iterator();
        while (it.hasNext()) {
            if (it.next().getId().equals(id)) {
                it.remove();                      // 방금 next() 로 꺼낸 학생을 안전하게 삭제
                return;
            }
        }
        System.out.println("찾는 이름이 없습니다.");
    }

    private static Student findById(String id) {
        for (Student s : list) {
            if (s.getId().equals(id)) {
                return s;
            }
        }
        return null;
    }
}
