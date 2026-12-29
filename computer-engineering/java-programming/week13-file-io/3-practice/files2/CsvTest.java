import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;

/**
 * [13강 실습 · 파일2] 1. csv 파일로 저장 및 읽기
 * 문제 · 해설 · 실행 결과 · 필기 → README.md
 */
public class CsvTest {                            // 원래: Main
    public static void main(String[] args) throws IOException {
        // Student 배열 준비
        Student[] list = new Student[5];
        list[0] = new Student("1", "kim", 40, 50, 60);
        list[1] = new Student("2", "lee", 30, 40, 50);
        list[2] = new Student("3", "kang", 40, 50, 60);
        list[3] = new Student("4", "ko", 30, 50, 30);
        list[4] = new Student("5", "park", 70, 20, 60);

        String fname = "tmp/data2.csv";           // 원래: "d:\\tmp\\data2.txt"

        File parentDir = new File(fname).getParentFile();
        if (parentDir != null && !parentDir.exists()) {
            parentDir.mkdirs();                   // 폴더가 없으면 만든다 (중간 폴더까지)
        }

        // csv 파일로 저장
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(fname))) {
            for (Student s : list) {
                bw.write(s.toString());           // "1,kim,40,50,60"
                bw.newLine();
            }
        }

        list = new Student[5];                    // 메모리의 데이터를 비워서 정말 파일에서 읽는지 확인

        // csv 파일로부터 읽기
        try (BufferedReader br = new BufferedReader(new FileReader(fname))) {
            String line;
            int idx = 0;
            while ((line = br.readLine()) != null && idx < list.length) {
                String[] parts = line.split(",");

                String id = parts[0];
                String name = parts[1];
                int kor = Integer.parseInt(parts[2]);
                int eng = Integer.parseInt(parts[3]);
                int math = Integer.parseInt(parts[4]);

                list[idx++] = new Student(id, name, kor, eng, math);
            }
        }
        for (Student s : list) {
            System.out.println(s);
        }
    }
}

class Student {
    private String id;
    private String name;
    private int kor;
    private int eng;
    private int math;

    public Student(String id, String name, int kor, int eng, int math) {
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
