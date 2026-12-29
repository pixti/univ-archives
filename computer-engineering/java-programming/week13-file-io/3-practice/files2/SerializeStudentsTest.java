import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;

/**
 * [13강 실습 · 파일2] 2. 1번 문제를 객체 직렬화 방식으로
 * 문제 · 해설 · 실행 결과 · 필기 → README.md
 */
public class SerializeStudentsTest {              // 원래: Test2
    public static void main(String[] args) throws IOException {
        SStudent[] list = new SStudent[5];
        list[0] = new SStudent("1", "kim", 40, 50, 60);
        list[1] = new SStudent("2", "lee", 30, 40, 50);
        list[2] = new SStudent("3", "kang", 40, 50, 60);
        list[3] = new SStudent("4", "ko", 30, 50, 30);
        list[4] = new SStudent("5", "park", 70, 20, 60);

        String fname = "tmp/data32.ser";          // 원래: "d:\\tmp\\data32.txt"

        File parentDir = new File(fname).getParentFile();
        if (parentDir != null && !parentDir.exists()) {
            parentDir.mkdirs();
        }

        // 객체 직렬화 : 배열도 객체이므로 한 번에
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(fname))) {
            oos.writeObject(list);
        }

        list = null;

        // 객체 역직렬화 : readObject() 는 Object 를 반환 → 형변환
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(fname))) {
            list = (SStudent[]) ois.readObject();
        } catch (ClassNotFoundException e) {
            e.printStackTrace();
        }

        for (SStudent s : list) {
            System.out.println(s);
        }
    }
}

class SStudent implements Serializable {          // 원래 이름은 Student (같은 폴더의 CsvTest 와 겹치지 않게 바꿈)
    private static final long serialVersionUID = 1L;

    private String id;
    private String name;
    private int kor;
    private int eng;
    private int math;

    public SStudent(String id, String name, int kor, int eng, int math) {
        this.id = id;
        this.name = name;
        this.kor = kor;
        this.eng = eng;
        this.math = math;
    }

    @Override
    public String toString() {
        return id + "," + name + "," + kor + "," + eng + "," + math;
    }
}
