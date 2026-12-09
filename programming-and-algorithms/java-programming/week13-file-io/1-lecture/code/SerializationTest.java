import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.util.Iterator;
import java.util.Vector;

/**
 * [13-6 파일6] [실습] 객체 직렬화 하기 · 복원 · transient
 * 문제 · 해설 · 실행 결과 · 필기 → README.md
 */
public class SerializationTest {

    static class Student implements Serializable {   // 직렬화 하기 위해 인터페이스 구현
        String name;
        int id;
        String address;

        public Student(int id, String name, String add) {
            this.id = id;
            this.name = name;
            this.address = add;
        }
        public int getID() { return id; }
        public String getName() { return name; }
        public String getAddress() { return address; }
    }

    static class TransientStudent implements Serializable {
        String name;
        transient int id;                             // 직렬화 시에 제외됨 → 복원하면 기본값 0
        String address;

        public TransientStudent(int id, String name, String add) {
            this.id = id;
            this.name = name;
            this.address = add;
        }
        public int getID() { return id; }
        public String getName() { return name; }
        public String getAddress() { return address; }
    }

    public static void main(String[] args) {
        Vector<Object> v = new Vector<>();            // 강의 코드 : raw 타입 Vector
        v.add(new Student(2011, "홍길동", "경북 구미시"));
        v.add(new Student(2011, "장길산", "서울 도봉구"));
        v.add(new TransientStudent(2011, "임꺽정", "강원 춘천시"));
        try {
            FileOutputStream fos = new FileOutputStream(new File("test3.ser"));   // 강의: "c:\\Temp\\test3.txt"
            ObjectOutputStream oos = new ObjectOutputStream(fos);
            oos.writeObject(v);                       // 직렬화 : Vector 와 그 안의 객체들을 통째로
            oos.close();
            System.out.println("성공적으로 마쳤습니다.");
        } catch (IOException e) {
            e.printStackTrace();
        }

        try {
            FileInputStream fis = new FileInputStream(new File("test3.ser"));
            ObjectInputStream ois = new ObjectInputStream(fis);
            Vector<?> v2 = (Vector<?>) ois.readObject();   // 직렬화된 객체 읽기 (Object 로 반환 → 형변환)
            ois.close();
            Iterator<?> ite = v2.iterator();
            while (ite.hasNext()) {
                Object o = ite.next();
                if (o instanceof Student s) {
                    System.out.println(s.getID() + s.getName() + s.getAddress());
                } else if (o instanceof TransientStudent t) {
                    System.out.println(t.getID() + t.getName() + t.getAddress() + "   ← transient id");
                }
            }
        } catch (Exception e) {                       // IOException, ClassNotFoundException
            e.printStackTrace();
        }
    }
}
