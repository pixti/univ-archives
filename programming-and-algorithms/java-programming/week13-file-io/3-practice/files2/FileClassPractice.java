import java.io.File;
import java.util.Arrays;
import java.util.Date;

/**
 * [13강 실습 · 파일2] 4 ~ 8. File 클래스
 *   4. 디렉토리의 파일 목록  5. 존재 확인  6. 디렉토리인지 파일인지  7. 마지막 수정 날짜  8. 파일 크기 (바이트 · KB · MB)
 * 문제 · 해설 · 실행 결과 · 필기 → README.md
 */
public class FileClassPractice {                  // 원래: Test4 ~ Test8
    public static void main(String[] args) {
        System.out.println("===== 4 =====");
        q4();
        System.out.println("===== 5 =====");
        q5("tmp/not_exist.txt");
        q5("tmp/data2.csv");
        System.out.println("===== 6 =====");
        q6("/home/students/abc.txt");
        q6("tmp");
        q6("tmp/data2.csv");
        System.out.println("===== 7 =====");
        q7("tmp/none.txt");
        System.out.println("===== 8 =====");
        q8("tmp/data2.csv");
    }

    // 4. 주어진 디렉토리에 있는 모든 파일/디렉토리 이름 목록 출력
    static void q4() {
        File dir = new File("tmp");                // 원래: "d:\\tmp"
        if (!dir.exists() || !dir.isDirectory()) {
            System.out.println("유효한 디렉토리가 아닙니다: " + dir.getPath());
            return;
        }
        String[] list = dir.list();                // 이름만 String[] 로 (File[] 가 필요하면 listFiles())
        if (list != null) {                        // 접근 권한이 없으면 null
            Arrays.sort(list);                     // 💡 순서가 정해져 있지 않아서 정렬
            for (String name : list) {
                System.out.println(name);
            }
        }
    }

    // 5. 지정된 파일이나 디렉토리가 존재하는지 확인
    static void q5(String path) {
        File target = new File(path);              // File 객체를 만들어도 실제 파일이 생기지는 않는다
        if (target.exists()) {
            System.out.println("The directory or file exists.");
        } else {
            System.out.println("The directory or file does not exist.");
        }
    }

    // 6. 주어진 경로명이 디렉토리인지 파일인지 확인
    static void q6(String path) {
        File target = new File(path);
        if (target.isDirectory()) {
            System.out.println(path + " is a directory.");
        } else {
            System.out.println(path + " is not a directory.");
        }
        if (target.isFile()) {
            System.out.println(path + " is a file.");
        } else {
            System.out.println(path + " is not a file.");
        }
    }

    // 7. 파일의 마지막 수정 날짜 (없는 파일은 0 → 1970년 1월 1일)
    static void q7(String path) {
        File file = new File(path);
        long lastModified = file.lastModified();   // 1970-01-01 00:00:00 UTC 부터의 밀리초
        Date date = new Date(lastModified);
        System.out.println("lastModified() = " + lastModified);
        System.out.println("The file was last modified on: " + date);
    }

    // 8. 파일 크기를 바이트, KB, MB 단위로 출력
    static void q8(String path) {
        File file = new File(path);
        if (!file.exists()) {
            System.out.println("파일이 존재하지 않습니다.");
            return;
        }
        long bytes = file.length();                // long 타입
        double kb = bytes / 1024.0;                // ⚠ 1024 로 나누면 정수 나눗셈 → 0
        double mb = kb / 1024.0;
        System.out.println(bytes + " bytes");
        System.out.println(kb + " kb");
        System.out.println(mb + " mb");
    }
}
