import java.io.*;

/**
 * [6-3 자바 IO 스트림] BufferedInputStream / BufferedOutputStream으로 파일 복사 (test.txt → copy.txt), 걸린 시간 측정
 * 해설 · 실행 결과 → README.md
 */
public class ElapsedTimeBuffered {

    public static void main(String[] args) {
        InputStream in = null;
        BufferedInputStream bin = null;
        OutputStream out = null;
        BufferedOutputStream bout = null;

        try {
            in = new FileInputStream("test.txt");      // 기반 스트림
            bin = new BufferedInputStream(in);         // 보조 스트림 (기반 스트림을 생성자 인자로 받음)

            out = new FileOutputStream("copy.txt");
            bout = new BufferedOutputStream(out);

            byte[] buf = new byte[1024];
            int dataRead;
            int bytes = 0;
            long startTime = System.currentTimeMillis();

            while (true) {
                dataRead = bin.read(buf);              // 최대 1024바이트를 buf에 읽음, 읽은 개수 반환
                if (dataRead == -1)
                    break;

                bout.write(buf, 0, dataRead);          // 읽은 만큼만 쓰기
                bytes += dataRead;
            }
            bout.flush();                              // 💡 버퍼에 남은 내용까지 파일에 쓴 뒤 시간을 잰다

            long endTime = System.currentTimeMillis();
            long elapsedTime = endTime - startTime;

            System.out.println("Number of Bytes: " + bytes);
            System.out.println("Elapsed Time(ms) : " + elapsedTime);
        } catch (FileNotFoundException e) {
            e.printStackTrace();
        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            try {
                if (bin != null)
                    bin.close();                       // 보조 스트림을 닫으면 연결된 기반 스트림도 닫힌다
                if (bout != null)
                    bout.close();                      // close() 하면서 남은 버퍼 내용도 flush
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }
}
