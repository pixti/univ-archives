import java.io.*;

/**
 * [6-3 자바 IO 스트림] FileInputStream / FileOutputStream으로 1바이트씩 파일 복사 (test.txt → copy.txt), 걸린 시간 측정
 * 해설 · 실행 결과 → README.md
 */
public class ElapsedTime {

    public static void main(String[] args) {
        InputStream in = null;
        OutputStream out = null;

        try {
            in = new FileInputStream("test.txt");      // 실행 위치(현재 폴더)의 test.txt
            out = new FileOutputStream("copy.txt");

            int dataRead;
            int bytes = 0;
            long startTime = System.currentTimeMillis();

            while (true) {
                dataRead = in.read();                  // 1바이트 읽기 (파일 끝이면 -1)
                if (dataRead == -1)
                    break;

                out.write(dataRead);                   // 1바이트 쓰기
                bytes++;
            }

            long endTime = System.currentTimeMillis();
            long elapsedTime = endTime - startTime;

            System.out.println("Number of Bytes: " + bytes);
            System.out.println("Elapsed Time(ms) : " + elapsedTime);
        } catch (FileNotFoundException e) {
            e.printStackTrace();
        } catch (IOException e) {
            e.printStackTrace();
        } finally {                                    // 강의 코드에는 없음: 스트림 닫기
            try {
                if (in != null)
                    in.close();
                if (out != null)
                    out.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }
}
