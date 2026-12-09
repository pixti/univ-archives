import java.io.File;

/**
 * [13강 과제 · 파일2] 3. 파일이나 디렉토리에 읽기 및 쓰기 권한이 있는지 확인
 * 문제 · 해설 · 실행 결과 · 필기 → README.md
 */
public class CheckPermission {
    public static void main(String[] args) {
        check("tmp/data2.txt");                    // 원래: "d:\\tmp\\data2.txt"
        check("/home/students/abc.txt");           // 없는 파일 → 둘 다 false
    }

    static void check(String path) {
        File target = new File(path);

        if (target.canWrite()) {
            System.out.println(path + " can write.");
        } else {
            System.out.println(path + " cannot write.");
        }

        if (target.canRead()) {
            System.out.println(path + " can read.");
        } else {
            System.out.println(path + " cannot read.");
        }
    }
}
