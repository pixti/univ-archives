package crowdfunding.service;

/**
 * 업무 규칙 위반을 나타내는 예외.
 *
 * <p>예: 재고 부족, 이미 후원한 프로젝트, 권한 없는 수정 요청 등.
 * SQL 오류와 같은 시스템 오류와 구분하기 위해 사용한다.
 * 서버는 메뉴 요청이면 이 예외의 메시지를 실패 사유로 그대로 보내고,
 * 기본 프로토콜(로그인·리워드 신청·이미지) 요청이면 code를 프로토콜 결과 코드로 바꿔서 보낸다.</p>
 *
 * <p>{@link RuntimeException}을 상속하므로 메서드 선언에 throws를 적지 않아도 된다.</p>
 */
public class BusinessException extends RuntimeException {
    /** 실패 종류를 구분하는 코드 (예: INVALID_REQUEST, INVALID_REWARD, PROJECT_NOT_FOUND) */
    private final String code;

    /**
     * 기본 코드(INVALID_REQUEST)로 예외를 만든다.
     *
     * @param message 사용자에게 보여줄 실패 사유
     */
    public BusinessException(String message) {
        this("INVALID_REQUEST", message);
    }

    /**
     * @param code    실패 종류 코드
     * @param message 사용자에게 보여줄 실패 사유
     */
    public BusinessException(String code, String message) {
        super(message);
        this.code = code;
    }

    public String getCode() {
        return code;
    }
}
