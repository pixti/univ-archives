package crowdfunding.network;

import crowdfunding.dto.MemberDTO;
import crowdfunding.dto.ProjectDTO;
import crowdfunding.dto.RewardDTO;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * 서버와 클라이언트가 함께 사용하는 통신 규약(프로토콜) 정의.
 *
 * <p>모든 메시지는 다음 형식의 패킷으로 주고받는다. 정수는 빅 엔디언(네트워크 바이트 순서)이다.</p>
 * <pre>
 * +----------+----------+-------------------+------------------------+
 * | TYPE (1) | CODE (1) | LENGTH (2, 부호X) | DATA (LENGTH 바이트)    |
 * +----------+----------+-------------------+------------------------+
 * </pre>
 * <ul>
 *   <li>TYPE: REQUEST(1) 클라이언트 요청, RESPONSE(2) 데이터가 있는 응답, RESULT(3) 처리 결과 코드</li>
 *   <li>CODE: TYPE이 REQUEST/RESPONSE이면 요청 종류, RESULT이면 결과 코드</li>
 *   <li>DATA: 최대 65,535바이트. 문자열은 [UTF-8 바이트 길이 2바이트][UTF-8 바이트]로 담는다.</li>
 * </ul>
 *
 * <p>이 클래스에는 상수 정의, 패킷 읽기·쓰기, 요청·응답별 본문 직렬화(객체 → 바이트)와
 * 역직렬화(바이트 → 객체) 메서드가 있다. 받은 데이터는 길이·개수·UTF-8 형식을 모두 검사해서
 * 잘못된 패킷이 들어와도 서버가 비정상 종료되지 않게 한다.</p>
 */
public class Protocol {
    // ----- 패킷 TYPE -----
    public static final int REQUEST = 1;
    public static final int RESPONSE = 2;
    public static final int RESULT = 3;

    // ----- 요청 CODE (메뉴 요청 0x30~0x5a는 MakerActions·AdminActions·SupportActions에 정의) -----
    /** 리워드 목록 요청. DATA: 프로젝트 번호(8) / 응답: 리워드 목록 */
    public static final int REWARDS = 1;
    /** 리워드 신청. DATA: 프로젝트 번호(8) + 리워드 번호(8) + 수량(4) / 응답: RESULT */
    public static final int FUND = 2;
    /** 로그인. DATA: 아이디 + 비밀번호 / 응답: 회원 번호(8) + 역할 + 이름 */
    public static final int LOGIN = 0x10;
    /** 공개 프로젝트 목록 (서포터). DATA 없음 / 응답: 프로젝트 목록 */
    public static final int PROJECTS = 0x11;
    /** 로그아웃. DATA 없음 */
    public static final int LOGOUT = 0x12;
    /** 이미지 업로드 시작. DATA: 메타데이터 ({@link ImageTransfer} 참고) */
    public static final int UPLOAD_IMAGE = 0x20;
    /** 이미지 다운로드 요청. DATA: 리워드 번호(8) / 응답: 메타데이터 후 이미지 조각들 */
    public static final int DOWNLOAD_IMAGE = 0x21;
    /** 이미지 조각. DATA: 순번(4) + 이미지 바이트(최대 32KB) */
    public static final int IMAGE_CHUNK = 0x22;
    /** 이미지 전송 끝. DATA 없음 */
    public static final int IMAGE_END = 0x23;

    // ----- RESULT 패킷의 결과 CODE -----
    public static final int SUCCESS = 1;
    public static final int DUPLICATE = 2;  // 이미 후원한 프로젝트
    public static final int STOCK = 3;  // 리워드 재고 부족
    public static final int CLOSED = 4;  // 후원할 수 없는 프로젝트 (승인 전·시작 전·마감·없음)
    public static final int INVALID_REWARD = 5;  // 해당 프로젝트의 리워드가 아님
    public static final int BAD_REQUEST = 6;  // 로그인 상태·입력 형식 오류
    public static final int SERVER_ERROR = 255;  // 서버 내부 오류 (DB 오류 등)
    public static final int LOGIN_FAILED = 0x10;  // 아이디 또는 비밀번호 불일치
    public static final int NO_IMAGE = 0x20;  // 등록된 이미지 없음
    public static final int IMAGE_DENIED = 0x21;  // 이미지 처리 권한 없음
    public static final int INVALID_IMAGE = 0x22;  // 이미지 형식·크기 오류

    /** DATA의 최대 길이. LENGTH가 부호 없는 2바이트이므로 2^16 - 1 = 65,535 */
    public static final int MAX_BODY = 65535;

    /**
     * 패킷 하나를 읽는다. 헤더(TYPE 1바이트, CODE 1바이트, LENGTH 2바이트)를 읽고
     * LENGTH만큼 DATA를 끝까지 읽는다(readFully는 다 읽을 때까지 기다린다).
     *
     * @return 읽은 패킷, 상대가 연결을 정상적으로 닫았으면 null
     */
    public static Packet read(DataInputStream input) throws IOException {
        int type = input.read();
        // read()가 -1이면 스트림의 끝 = 상대방이 연결을 닫음
        if (type == -1) {
            return null;
        }
        int code = input.readUnsignedByte();
        int length = input.readUnsignedShort();
        byte[] data = new byte[length];
        input.readFully(data);
        return new Packet(type, code, data);
    }

    /**
     * 패킷 하나를 보낸다. TYPE·CODE가 1바이트 범위인지, DATA가 최대 길이 이하인지 먼저 검사한다.
     * 마지막에 flush()로 버퍼에 남은 내용을 바로 전송한다.
     */
    public static void write(DataOutputStream output, Packet packet) throws IOException {
        if (packet == null || packet.getType() < 0 || packet.getType() > 255
                || packet.getCode() < 0 || packet.getCode() > 255) {
            throw new IOException("패킷의 TYPE과 CODE를 확인하세요.");
        }
        byte[] data = packet.getData();
        checkBody(data);
        output.writeByte(packet.getType());
        output.writeByte(packet.getCode());
        output.writeShort(data.length);
        output.write(data);
        output.flush();
    }

    /** 로그인 요청 본문: [아이디][비밀번호] */
    public static byte[] loginData(String id, String password) throws IOException {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (DataOutputStream output = new DataOutputStream(bytes)) {
            writeString(output, id);
            writeString(output, password);
        }
        return bodyBytes(bytes);
    }

    /** 로그인 요청 본문을 읽는다. 반환값: [0] 아이디, [1] 비밀번호 */
    public static String[] readLoginData(byte[] data) throws IOException {
        try (DataInputStream input = bodyInput(data)) {
            String[] values = {readString(input), readString(input)};
            expectEnd(input);
            return values;
        }
    }

    /** 로그인 응답 본문: [회원 번호 8바이트][역할][이름]. 연락처·주소는 보내지 않는다. */
    public static byte[] memberData(MemberDTO member) throws IOException {
        if (member == null) {
            throw new IOException("회원 정보가 없습니다.");
        }
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (DataOutputStream output = new DataOutputStream(bytes)) {
            output.writeLong(member.getMemberId());
            writeString(output, member.getRole());
            writeString(output, member.getName());
        }
        return bodyBytes(bytes);
    }

    /** 로그인 응답 본문을 읽어 MemberDTO로 만든다 (연락처·주소는 빈 문자열). */
    public static MemberDTO readMemberData(byte[] data) throws IOException {
        try (DataInputStream input = bodyInput(data)) {
            long id = input.readLong();
            String role = readString(input);
            String name = readString(input);
            expectEnd(input);
            return new MemberDTO(id, role, name, "", "");
        }
    }

    /** 리워드 목록 요청 본문: [프로젝트 번호 8바이트] */
    public static byte[] projectRequestData(long projectId) throws IOException {
        return idData(projectId);
    }

    /** 번호 하나(8바이트)만 담은 본문을 만든다. */
    static byte[] idData(long id) throws IOException {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (DataOutputStream output = new DataOutputStream(bytes)) {
            output.writeLong(id);
        }
        return bodyBytes(bytes);
    }

    /** 리워드 목록 요청 본문에서 프로젝트 번호를 읽는다. */
    public static long readProjectId(byte[] data) throws IOException {
        return readId(data);
    }

    /** 번호 하나(8바이트)만 담은 본문을 읽는다. 남는 바이트가 있으면 오류. */
    static long readId(byte[] data) throws IOException {
        try (DataInputStream input = bodyInput(data)) {
            long id = input.readLong();
            expectEnd(input);
            return id;
        }
    }

    /** 리워드 신청 본문: [프로젝트 번호 8][리워드 번호 8][수량 4] = 20바이트 */
    public static byte[] fundingData(long projectId, long rewardId, int quantity) throws IOException {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (DataOutputStream output = new DataOutputStream(bytes)) {
            output.writeLong(projectId);
            output.writeLong(rewardId);
            output.writeInt(quantity);
        }
        return bodyBytes(bytes);
    }

    /** 리워드 신청 본문을 읽는다. 반환값: [0] 프로젝트 번호, [1] 리워드 번호, [2] 수량 */
    public static long[] readFundingData(byte[] data) throws IOException {
        try (DataInputStream input = bodyInput(data)) {
            long[] values = {input.readLong(), input.readLong(), input.readInt()};
            expectEnd(input);
            return values;
        }
    }

    /**
     * 리워드 목록 응답 본문: [개수 4] + 개수만큼 반복 [리워드 번호 8][금액 8][남은 수량 4][이름]
     * 리워드를 하나 쓸 때마다 전체 길이가 최대 크기를 넘지 않는지 확인한다.
     */
    public static byte[] rewardListData(List<RewardDTO> rewards) throws IOException {
        if (rewards == null) {
            throw new IOException("리워드 목록이 없습니다.");
        }
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (DataOutputStream output = new DataOutputStream(bytes)) {
            output.writeInt(rewards.size());
            for (RewardDTO reward : rewards) {
                if (reward == null) {
                    throw new IOException("리워드 정보를 확인하세요.");
                }
                output.writeLong(reward.getRewardId());
                output.writeLong(reward.getAmount());
                output.writeInt(reward.getRemainingQuantity());
                writeString(output, reward.getName());
                checkSize(bytes);
            }
        }
        return bodyBytes(bytes);
    }

    /** 리워드 목록 응답 본문을 읽는다. {@link #rewardListData}의 역과정이다. */
    public static List<RewardDTO> readRewardListData(byte[] data) throws IOException {
        try (DataInputStream input = bodyInput(data)) {
            int count = input.readInt();
            // 리워드 한 개는 최소 22바이트(8+8+4+문자열 길이 2)이다.
            // 남은 바이트로 담을 수 없을 만큼 큰 개수가 오면 잘못된 패킷으로 본다(메모리 낭비 방지).
            checkCount(count, input.available(), 22);
            List<RewardDTO> rewards = new ArrayList<>();
            for (int i = 0; i < count; i++) {
                RewardDTO reward = new RewardDTO();
                reward.setRewardId(input.readLong());
                reward.setAmount(input.readLong());
                reward.setRemainingQuantity(input.readInt());
                reward.setName(readString(input));
                rewards.add(reward);
            }
            expectEnd(input);
            return rewards;
        }
    }

    /**
     * 프로젝트 목록 응답 본문: [개수 4] + 개수만큼 반복
     * [프로젝트 번호 8][목표 금액 8][모금액 8][이름][카테고리 이름][진행 상태]
     */
    public static byte[] projectListData(List<ProjectDTO> projects) throws IOException {
        if (projects == null) {
            throw new IOException("프로젝트 목록이 없습니다.");
        }
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (DataOutputStream output = new DataOutputStream(bytes)) {
            output.writeInt(projects.size());
            for (ProjectDTO project : projects) {
                if (project == null) {
                    throw new IOException("프로젝트 정보를 확인하세요.");
                }
                output.writeLong(project.getProjectId());
                output.writeLong(project.getTargetAmount());
                output.writeLong(project.getTotalAmount());
                writeString(output, project.getName());
                writeString(output, project.getCategoryName());
                writeString(output, project.getPeriodStatus());
                checkSize(bytes);
            }
        }
        return bodyBytes(bytes);
    }

    /** 프로젝트 목록 응답 본문을 읽는다. 프로젝트 한 개는 최소 30바이트(8+8+8+2+2+2)이다. */
    public static List<ProjectDTO> readProjectListData(byte[] data) throws IOException {
        try (DataInputStream input = bodyInput(data)) {
            int count = input.readInt();
            checkCount(count, input.available(), 30);
            List<ProjectDTO> projects = new ArrayList<>();
            for (int i = 0; i < count; i++) {
                ProjectDTO project = new ProjectDTO();
                project.setProjectId(input.readLong());
                project.setTargetAmount(input.readLong());
                project.setTotalAmount(input.readLong());
                project.setName(readString(input));
                project.setCategoryName(readString(input));
                project.setPeriodStatus(readString(input));
                projects.add(project);
            }
            expectEnd(input);
            return projects;
        }
    }

    /** 본문이 없어야 하는 패킷(로그아웃, IMAGE_END 등)인데 본문이 있으면 오류로 처리한다. */
    public static void expectEmpty(byte[] data) throws IOException {
        checkBody(data);
        if (data.length != 0) {
            throw new IOException("바디가 없는 메시지입니다.");
        }
    }

    /**
     * 문자열을 [UTF-8 바이트 길이 2바이트][UTF-8 바이트] 형식으로 쓴다. null은 빈 문자열로 보낸다.
     * DataOutputStream.writeUTF()의 변형 UTF-8(modified UTF-8)이 아니라 표준 UTF-8을 사용한다.
     */
    static void writeString(DataOutputStream output, String value) throws IOException {
        byte[] data = value == null ? new byte[0] : value.getBytes(StandardCharsets.UTF_8);
        if (data.length > MAX_BODY) {
            throw new IOException("문자열이 너무 깁니다.");
        }
        output.writeShort(data.length);
        output.write(data);
    }

    /**
     * [길이 2바이트][UTF-8 바이트] 형식의 문자열을 읽는다.
     * 길이가 남은 데이터보다 크거나, 올바른 UTF-8이 아니면 오류로 처리한다.
     */
    static String readString(DataInputStream input) throws IOException {
        int length = input.readUnsignedShort();
        if (length > input.available()) {
            throw new IOException("문자열 길이가 맞지 않습니다.");
        }
        byte[] data = new byte[length];
        input.readFully(data);
        String value = new String(data, StandardCharsets.UTF_8);
        // 잘못된 UTF-8 바이트는 디코딩 시 다른 문자로 바뀌므로, 다시 인코딩한 결과와 비교해 검사한다.
        if (!Arrays.equals(data, value.getBytes(StandardCharsets.UTF_8))) {
            throw new IOException("UTF-8 문자열이 아닙니다.");
        }
        return value;
    }

    /** 본문 바이트 배열을 읽기용 스트림으로 감싼다. */
    private static DataInputStream bodyInput(byte[] data) throws IOException {
        checkBody(data);
        return new DataInputStream(new ByteArrayInputStream(data));
    }

    /** 본문이 null이 아니고 최대 길이 이하인지 확인한다. */
    private static void checkBody(byte[] data) throws IOException {
        if (data == null || data.length > MAX_BODY) {
            throw new IOException("바디 길이는 0~65535바이트여야 합니다.");
        }
    }

    /** 만들고 있는 본문이 최대 길이를 넘었는지 확인한다. */
    private static void checkSize(ByteArrayOutputStream bytes) throws IOException {
        if (bytes.size() > MAX_BODY) {
            throw new IOException("바디가 65535바이트를 넘습니다.");
        }
    }

    /** 완성된 본문의 길이를 확인하고 바이트 배열로 돌려준다. */
    private static byte[] bodyBytes(ByteArrayOutputStream bytes) throws IOException {
        checkSize(bytes);
        return bytes.toByteArray();
    }

    /** 목록 개수가 음수이거나, 남은 바이트에 다 들어갈 수 없을 만큼 크면 오류로 처리한다. */
    private static void checkCount(int count, int remaining, int minimumSize) throws IOException {
        if (count < 0 || count > remaining / minimumSize) {
            throw new IOException("목록 개수가 바디 길이와 맞지 않습니다.");
        }
    }

    /** 정해진 항목을 모두 읽은 뒤 남는 바이트가 있으면 형식이 잘못된 패킷으로 본다. */
    static void expectEnd(DataInputStream input) throws IOException {
        if (input.available() != 0) {
            throw new IOException("바디에 읽지 않은 데이터가 있습니다.");
        }
    }
}
