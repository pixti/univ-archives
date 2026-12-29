package crowdfunding.network;

import crowdfunding.dto.ProjectDTO;
import crowdfunding.dto.TableDTO;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.sql.Date;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * 메뉴 요청·응답의 본문(DATA) 형식을 다루는 도우미 클래스.
 *
 * <p>요청 본문: 입력값 여러 개를 이어 붙인다. 각 입력값은
 * [UTF-8 바이트 길이 2바이트][UTF-8 문자열] 형식이다.</p>
 * <pre>
 * 예) 입력값 "7", "abc" → [00 01][37] [00 03][61 62 63]
 * </pre>
 *
 * <p>응답 본문: 화면에 출력할 UTF-8 텍스트이다.
 * 텍스트가 한 패킷의 최대 크기(65,535바이트)를 넘으면 여러 패킷으로 나누어 보낸다.</p>
 * <ul>
 *   <li>중간 패킷: TYPE=RESPONSE, CODE=MORE(0x7e) → "아직 더 남았음"</li>
 *   <li>마지막 패킷: TYPE=RESPONSE, CODE=원래 요청 코드 → "여기까지가 끝"</li>
 *   <li>실패: TYPE=RESULT, CODE=ERROR(0x70), DATA=실패 사유</li>
 * </ul>
 * 이 밖에 입력값 검증(개수, 번호, 숫자, 날짜)과 조회 결과를 표 텍스트로 만드는 메서드를 제공한다.
 */
final class FinalWire {
    /** 처리 실패를 알리는 결과 코드 */
    static final int ERROR = 0x70;
    /** 분할 전송 중 "뒤에 패킷이 더 있음"을 알리는 응답 코드 */
    private static final int MORE = 0x7e;

    /**
     * 입력값들을 요청 본문 바이트로 변환한다.
     *
     * @throws IOException 전체 길이가 한 패킷 본문의 최대 크기를 넘는 경우
     */
    static byte[] encode(String... fields) throws IOException {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        DataOutputStream output = new DataOutputStream(bytes);
        for (String field : fields) {
            Protocol.writeString(output, field);
            if (bytes.size() > Protocol.MAX_BODY) {
                throw new IOException("한 번에 보낼 수 있는 입력 길이를 넘었습니다.");
            }
        }
        return bytes.toByteArray();
    }

    /**
     * 요청 본문을 다시 입력값 배열로 분리한다(서버에서 사용). {@link #encode}의 역과정이다.
     */
    static String[] decode(byte[] body) throws IOException {
        DataInputStream input = new DataInputStream(new ByteArrayInputStream(body));
        List<String> fields = new ArrayList<>();
        // 본문을 끝까지 읽을 때까지 [길이][문자열]을 반복해서 꺼낸다.
        while (input.available() > 0) {
            fields.add(Protocol.readString(input));
        }
        return fields.toArray(new String[0]);
    }

    /**
     * 결과 텍스트를 클라이언트로 보낸다(서버에서 사용).
     * 긴 조회 결과는 최대 크기 단위로 잘라 MORE 응답을 먼저 보내고,
     * 마지막 조각은 원래 요청 코드로 보내 수신 측이 끝을 알 수 있게 한다.
     *
     * @param code 클라이언트가 보낸 요청 코드 (마지막 패킷의 CODE로 사용)
     */
    static void sendText(DataOutputStream output, int code, String text) throws IOException {
        byte[] bytes = text.getBytes(StandardCharsets.UTF_8);
        int offset = 0;
        // 남은 바이트가 최대 크기보다 많은 동안 MORE 패킷으로 잘라서 보낸다.
        while (bytes.length - offset > Protocol.MAX_BODY) {
            int next = offset + Protocol.MAX_BODY;
            Protocol.write(output, new Packet(Protocol.RESPONSE, MORE, Arrays.copyOfRange(bytes, offset, next)));
            offset = next;
        }
        // 마지막 조각 (텍스트가 짧으면 이 패킷 하나만 전송된다)
        Protocol.write(output, new Packet(Protocol.RESPONSE, code, Arrays.copyOfRange(bytes, offset, bytes.length)));
    }

    /** 처리 실패 사유를 RESULT/ERROR 패킷으로 보낸다(서버에서 사용). */
    static void sendError(DataOutputStream output, String message) throws IOException {
        Protocol.write(output, new Packet(Protocol.RESULT, ERROR, message.getBytes(StandardCharsets.UTF_8)));
    }

    /**
     * 서버의 텍스트 응답을 받는다(클라이언트에서 사용). {@link #sendText}의 역과정이다.
     *
     * @param code 보낸 요청 코드. 마지막 패킷의 코드가 이것과 다르면 프로토콜 오류로 본다.
     * @return 화면에 출력할 텍스트 (실패이면 "처리 실패: 사유")
     */
    static String receiveText(DataInputStream input, int code) throws IOException {
        Packet packet = ClientMain.readResponse(input);
        if (packet.getType() == Protocol.RESULT && packet.getCode() == ERROR) {
            return "처리 실패: " + new String(packet.getData(), StandardCharsets.UTF_8);
        }
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        // MORE 패킷이 오는 동안 본문을 차례로 이어 붙인다.
        while (packet.getType() == Protocol.RESPONSE && packet.getCode() == MORE) {
            bytes.write(packet.getData());
            packet = ClientMain.readResponse(input);
        }
        ClientMain.expect(packet, code);
        bytes.write(packet.getData());
        return bytes.toString(StandardCharsets.UTF_8);
    }

    /** 입력값 개수가 요청 종류에 맞는지 확인한다. */
    static void count(String[] fields, int expected) {
        if (fields.length != expected) {
            throw new IllegalArgumentException("입력 항목 수를 확인해주세요.");
        }
    }

    /**
     * 번호(프로젝트·리워드 번호 등)를 양의 정수로 변환한다.
     *
     * @throws IllegalArgumentException 숫자가 아니거나 0 이하인 경우
     */
    static long id(String value) {
        long id;
        try {
            id = Long.parseLong(value);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("양의 정수로 입력해주세요.");
        }
        if (id <= 0) {
            throw new IllegalArgumentException("양의 정수로 입력해주세요.");
        }
        return id;
    }

    /** 수량·별점 같은 정수 입력을 변환한다. 범위 검사는 서비스 계층에서 한다. */
    static int number(String value) {
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("숫자를 확인해주세요.");
        }
    }

    /**
     * YYYY-MM-DD 형식의 문자열을 SQL Date로 변환한다.
     * DB의 DATE 형식이 다룰 수 있도록 연도는 네 자리로 제한한다.
     */
    static Date date(String value) {
        try {
            LocalDate date = LocalDate.parse(value);
            if (date.getYear() < 1000 || date.getYear() > 9999) {
                throw new IllegalArgumentException("연도는 1000~9999 사이로 입력해주세요.");
            }
            return Date.valueOf(date);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("날짜는 YYYY-MM-DD 형식으로 입력해주세요.");
        }
    }

    /** 조회 결과를 "[제목] / 열 이름 / 행들 / (N행)" 형태의 텍스트로 만든다. */
    static String table(String title, TableDTO table) {
        return TextTable.render(title, table.getColumns(), table.getRows(), "행");
    }

    static String projects(String title, List<ProjectDTO> projects) {
        List<String> columns = List.of("project_id", "project_name", "카테고리", "target_amount", "total_amount",
                "achievement_percent", "supporter_count", "like_count", "기간", "period_status", "funding_result");
        List<List<String>> rows = new ArrayList<>();
        for (ProjectDTO p : projects) {
            rows.add(List.of(String.valueOf(p.getProjectId()), p.getName(), p.getCategoryName(),
                    String.valueOf(p.getTargetAmount()), String.valueOf(p.getTotalAmount()),
                    String.format("%.1f", p.getAchievementRate()), String.valueOf(p.getSupporterCount()),
                    String.valueOf(p.getLikeCount()), p.getStartDate() + " ~ " + p.getEndDate(),
                    String.valueOf(p.getPeriodStatus()), String.valueOf(p.getFundingResult())));
        }
        return TextTable.render(title, columns, rows, "개 프로젝트");
    }
}