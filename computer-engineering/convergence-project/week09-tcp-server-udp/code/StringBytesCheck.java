import java.nio.charset.StandardCharsets;

/**
 * [9-2 UDP] 💡 확인용: String.length()(문자 수)와 getBytes().length(바이트 수)의 차이
 * 해설 · 실행 결과 → README.md
 */
public class StringBytesCheck {
    public static void main(String[] args) {
        String[] samples = {"abcd", "안녕", "Hi 안녕"};
        for (String s : samples) {
            System.out.println("\"" + s + "\"  length() = " + s.length()
                    + ", getBytes() = " + s.getBytes().length                              // 기본 문자 집합 (JDK 18부터 UTF-8)
                    + ", UTF-16 = " + s.getBytes(StandardCharsets.UTF_16BE).length);       // char 하나 = 2바이트
        }
    }
}
