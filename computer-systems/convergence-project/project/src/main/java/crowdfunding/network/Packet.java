package crowdfunding.network;

/**
 * 네트워크로 주고받는 패킷 한 개.
 *
 * <p>패킷 구조 (헤더 4바이트 + 본문)</p>
 * <pre>
 * +--------+--------+-----------------+----------------------+
 * |  TYPE  |  CODE  |  LENGTH (2byte) |  DATA (LENGTH byte)  |
 * +--------+--------+-----------------+----------------------+
 * </pre>
 * <ul>
 *   <li>TYPE: 1=요청, 2=응답, 3=결과 ({@link Protocol} 참고)</li>
 *   <li>CODE: 요청 종류 또는 처리 결과 코드</li>
 *   <li>LENGTH: DATA의 길이 (부호 없는 2바이트, 최대 65,535)</li>
 * </ul>
 * 이 클래스는 읽어 들인 헤더 값과 본문을 보관하기만 하는 불변 객체이다.
 */
public class Packet {
    private final int type;
    private final int code;
    private final byte[] data;

    public Packet(int type, int code, byte[] data) {
        this.type = type;
        this.code = code;
        this.data = data;
    }

    public int getType() {
        return type;
    }

    public int getCode() {
        return code;
    }

    public byte[] getData() {
        return data;
    }
}
