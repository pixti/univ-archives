import java.io.File;
import java.io.FilenameFilter;
import java.util.Arrays;

/**
 * [13강 과제 · 파일2] 2. 지정된 폴더에서 특정 확장자를 가진 파일명을 출력
 * 문제 · 해설 · 실행 결과 · 필기 → README.md
 */
public class FilterFiles {
    public static void main(String[] args) {
        File dir = new File("tmp");                // 원래: "d:\\tmp"
        String ext = ".py";                        // 문제의 실행 결과 : abc.py

        if (!dir.exists() || !dir.isDirectory()) {
            System.out.println("유효한 디렉토리가 아닙니다.");
            return;
        }

        System.out.println("---- 방법 1 : FilenameFilter (익명 클래스) ----");
        String[] list = dir.list(new FilenameFilter() {
            @Override
            public boolean accept(File d, String name) {     // 파일마다 호출 : true 면 결과에 포함
                return name.toLowerCase().endsWith(ext);
            }
        });
        print(list);

        System.out.println("---- 방법 2 : 람다식 (.txt) ----");
        list = dir.list((d, name) -> name.toLowerCase().endsWith(".txt"));
        print(list);

        System.out.println("---- 방법 3 : for 문 + if 문 ----");
        for (String name : sorted(dir.list())) {
            if (name.toLowerCase().endsWith(ext)) {
                System.out.println(name);
            }
        }
    }

    static String[] sorted(String[] a) {
        Arrays.sort(a);                            // 💡 list() 의 순서는 정해져 있지 않아서 정렬
        return a;
    }

    static void print(String[] list) {
        if (list != null) {
            for (String f : sorted(list)) {
                System.out.println(f);
            }
        }
    }
}
