import java.io.Serializable;

/**
 * [10-3 자바 직렬화] 로그인 프로그램의 메시지 클래스 (Serializable). LoginServer_TCP · LoginClient_TCP 가 함께 쓴다
 * 해설 · 실행 결과 → README.md
 */
public class LoginMessage implements Serializable {
    private static final long serialVersionUID = 1L;   // 보내는 쪽과 받는 쪽의 클래스 버전

    // Protocol Type
    public static final int REQUEST = 1;    // 로그인 정보 요청
    public static final int RESPONSE = 2;   // 로그인 정보 응답
    public static final int RESULT = 3;     // 로그인 결과

    // Protocol Code (Type 이 RESULT 일 때만 사용)
    public static final int SUCCESS = 1;
    public static final int FAIL_ID = 2;    // Wrong ID
    public static final int FAIL_PWD = 3;   // Wrong PWD

    private int type;
    private int code;
    private String id;
    private String pwd;

    public LoginMessage() {
        this.type = 0;   // not defined yet
        this.code = 0;   // not defined yet
        this.id = null;
        this.pwd = null;
    }

    public int getType() {
        return type;
    }

    public void setType(int type) {
        this.type = type;
    }

    public int getCode() {
        return code;
    }

    public void setCode(int code) {
        this.code = code;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getPwd() {
        return pwd;
    }

    public void setPwd(String pwd) {
        this.pwd = pwd;
    }
}
