import java.io.File;

/**
 * [13-7 파일7] 파일 관리 - isFile · getPath · list · length · mkdir
 * 문제 · 해설 · 실행 결과 · 필기 → README.md
 */
public class FileClassTest {
    public static void main(String[] args) {
        System.out.println("---- isFile · getPath ----");
        File f = new File("score.txt");                   // 강의: "c:\\windows\\system.ini"
        String res;
        if (f.isFile())                                   // 파일 타입이면
            res = "파일";
        else                                              // 디렉터리 타입이면
            res = "디렉터리";
        System.out.println(f.getPath() + "은 " + res + "입니다.");

        System.out.println("---- list · length ----");
        f = new File("java_sample");                      // 강의: "c:\\tmp\\java_sample"
        String[] filenames = f.list();                    // 파일명 리스트 얻기
        java.util.Arrays.sort(filenames);                 // 💡 list() 의 순서는 정해져 있지 않아서 정렬
        for (int i = 0; i < filenames.length; i++) {
            File sf = new File(f, filenames[i]);          // File(File parent, String child)
            System.out.print(filenames[i]);
            System.out.println("\t파일 크기: " + sf.length());
        }

        System.out.println("---- mkdir ----");
        File dir = new File("Texts");                     // 강의: "C:/Texts"
        boolean bool = dir.mkdir();                       // 이미 있으면 false
        System.out.println("Directory created? " + bool);
        System.out.println("Directory created again? " + dir.mkdir());
        dir.delete();                                     // 💡 확인용으로 만든 디렉터리 삭제
    }
}
