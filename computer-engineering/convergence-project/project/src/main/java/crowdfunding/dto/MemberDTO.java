package crowdfunding.dto;

/**
 * 회원 정보 DTO.
 *
 * <p>역할(role)은 MAKER(메이커), SUPPORTER(서포터), ADMIN(관리자) 중 하나이며,
 * 서버는 로그인한 회원의 역할로 메뉴별 요청 권한을 판단한다.
 * 비밀번호는 보안을 위해 이 객체에 담지 않는다.</p>
 */
public class MemberDTO {
    private final long memberId;
    private final String loginId;
    private final String role;
    private final String name;
    private final String phone;
    private final String address;

    /** 로그인 아이디가 필요 없는 경우(검사용 조회 등)에 사용하는 생성자. 아이디는 빈 문자열이 된다. */
    public MemberDTO(long memberId, String role, String name, String phone, String address) {
        this(memberId, "", role, name, phone, address);
    }

    public MemberDTO(long memberId, String loginId, String role, String name, String phone, String address) {
        this.memberId = memberId;
        this.loginId = loginId;
        this.role = role;
        this.name = name;
        this.phone = phone;
        this.address = address;
    }

    public long getMemberId() {
        return memberId;
    }

    public String getLoginId() {
        return loginId;
    }

    public String getRole() {
        return role;
    }

    public String getName() {
        return name;
    }

    public String getPhone() {
        return phone;
    }

    public String getAddress() {
        return address;
    }
}
