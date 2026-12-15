package crowdfunding.network;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;


// 서버가 만든 조회 결과를 콘솔에서 읽기 쉬운 표로 바꾼다. 화면 표시만 바꾸고 DB 값은 건드리지 않는다.
final class TextTable {
    private static final Map<String, String> LABELS = Map.ofEntries(
            Map.entry("category_id", "번호"), Map.entry("name", "이름"),
            Map.entry("project_id", "번호"), Map.entry("project_name", "프로젝트"),
            Map.entry("maker_id", "메이커 번호"), Map.entry("maker_name", "메이커"),
            Map.entry("maker_phone", "메이커 연락처"), Map.entry("maker_address", "메이커 주소"),
            Map.entry("created_at", "등록일"), Map.entry("approval_status", "승인 상태"),
            Map.entry("rejection_reason", "거절 사유"), Map.entry("approved_by", "승인 관리자"),
            Map.entry("approved_at", "승인일"), Map.entry("funding_id", "후원 번호"),
            Map.entry("supporter_id", "서포터 번호"), Map.entry("supporter_name", "서포터"),
            Map.entry("supporter_phone", "서포터 연락처"), Map.entry("reward_id", "리워드 번호"),
            Map.entry("reward_name", "리워드"), Map.entry("reward_count", "리워드 수"),
            Map.entry("quantity", "수량"), Map.entry("requested_quantity", "신청 수량"),
            Map.entry("total_quantity", "전체 수량"), Map.entry("remaining_quantity", "잔여 수량"),
            Map.entry("amount", "금액"), Map.entry("unit_amount", "단가"),
            Map.entry("total_amount", "총 모금액"), Map.entry("target_amount", "목표 금액"),
            Map.entry("achievement_percent", "달성률(%)"), Map.entry("supporter_count", "서포터 수"),
            Map.entry("supporters", "서포터 수"), Map.entry("like_count", "좋아요"),
            Map.entry("funded_at", "후원일"), Map.entry("project_status", "진행 상태"),
            Map.entry("period_status", "진행 상태"), Map.entry("funding_result", "펀딩 결과"),
            Map.entry("funding_state", "후원 상태"), Map.entry("review_written", "리뷰"),
            Map.entry("review_id", "리뷰 번호"), Map.entry("rating", "별점"),
            Map.entry("content", "리뷰 내용"), Map.entry("avg_rating", "평균 별점"),
            Map.entry("has_image", "이미지"), Map.entry("delivery_date", "제공 예정일"),
            Map.entry("delivery_name_at_funding", "수령인(후원 당시)"),
            Map.entry("delivery_phone_at_funding", "연락처(후원 당시)"),
            Map.entry("delivery_address_at_funding", "배송지(후원 당시)"),
            Map.entry("availability", "신청 가능"), Map.entry("description", "설명"),
            Map.entry("category", "카테고리"), Map.entry("start_date", "시작일"), Map.entry("end_date", "종료일"));

    // 값 자체가 상태 코드인 칸만 한글로 바꾼다.
    private static final Map<String, String> VALUES = Map.ofEntries(
            Map.entry("ONGOING", "진행 중"), Map.entry("CLOSED", "마감"), Map.entry("UPCOMING", "시작 전"),
            Map.entry("DRAFT", "작성 중"), Map.entry("PENDING", "승인 대기"), Map.entry("APPROVED", "승인"),
            Map.entry("REJECTED", "거절"), Map.entry("SUCCESS", "성공"), Map.entry("FAILED", "실패"),
            Map.entry("ACTIVE", "후원 중"), Map.entry("CANCELLED", "취소"));

    private static final List<String> MONEY = List.of("amount", "unit_amount", "total_amount", "target_amount");

    private static final String GAP = "   ";
    private TextTable() {
    }

    static String render(String title, List<String> columns, List<List<String>> rows, String unit) {
        List<String> labels = new ArrayList<>();
        for (String column : columns) {
            String label = LABELS.getOrDefault(column, column);
            if (column.equals("name") && columns.contains("project_id")) {
                label = "프로젝트명";
            }
            if (column.equals("project_id") && columns.contains("funding_id")) {
                label = "프로젝트 번호";
            }
            labels.add(label);
        }
        List<List<String>> cells = new ArrayList<>();
        for (List<String> row : rows) {
            List<String> cell = new ArrayList<>();
            for (int i = 0; i < row.size(); i++) {
                cell.add(value(columns.get(i), row.get(i)));
            }
            cells.add(cell);
        }
        int[] width = new int[labels.size()];
        for (int i = 0; i < width.length; i++) {
            width[i] = displayWidth(labels.get(i));
            for (List<String> cell : cells) {
                width[i] = Math.max(width[i], displayWidth(cell.get(i)));
            }
        }
        StringBuilder text = new StringBuilder();
        text.append("\n▶ ").append(title).append('\n');
        if (cells.isEmpty()) {
            return text.append("  (표시할 항목이 없습니다)").toString();
        }
        int total = -GAP.length();
        for (int w : width) {
            total += w + GAP.length();
        }
        String thick = "=".repeat(Math.max(total, 1));
        text.append(thick).append('\n');
        text.append(line(labels, width)).append('\n');
        text.append("-".repeat(Math.max(total, 1))).append('\n');
        for (List<String> cell : cells) {
            text.append(line(cell, width)).append('\n');
        }
        text.append(thick).append('\n');
        return text.append("총 ").append(cells.size()).append(unit).toString();
    }

    private static String value(String column, String raw) {
        if (raw == null || raw.equals("NULL")) {
            return "-";
        }
        if (column.equals("review_written")) {
            return raw.equals("Y") ? "작성" : "미작성";
        }
        if (column.equals("has_image")) {
            return raw.equals("1") || raw.equalsIgnoreCase("true") ? "있음" : "없음";
        }
        if (MONEY.contains(column)) {
            return money(raw);
        }
        String text = raw;
        if (text.endsWith(" 00:00:00")) {
            text = text.substring(0, text.length() - " 00:00:00".length());
        }
        return VALUES.getOrDefault(text, text);
    }

    // 상태 코드(ONGOING 등)를 한글로 바꾼다.
    static String status(String code) {
        return VALUES.getOrDefault(code, code);
    }

    // "라벨   값" 형태의 한 줄. 라벨 폭을 맞춰서 값이 한 줄로 정렬되게 한다.
    static String field(String label, String value) {
        return "  " + label + " ".repeat(Math.max(2, 12 - displayWidth(label))) + value;
    }

    static String money(String raw) {
        try {
            return String.format("%,d", Long.parseLong(raw));
        } catch (NumberFormatException e) {
            return raw;
        }
    }

    private static String line(List<String> cells, int[] width) {
        StringBuilder line = new StringBuilder();
        for (int i = 0; i < cells.size(); i++) {
            String cell = cells.get(i);
            line.append(cell).append(" ".repeat(width[i] - displayWidth(cell)));
            if (i < cells.size() - 1) {
                line.append(GAP);
            }
        }
        return line.toString().stripTrailing();
    }

    // 한글 같은 전각 문자는 영문 두 글자 폭으로 계산해서 칸을 맞춘다.
    static int displayWidth(String text) {
        int width = 0;
        for (int i = 0; i < text.length(); ) {
            int code = text.codePointAt(i);
            i += Character.charCount(code);
            boolean wide = (code >= 0x1100 && code <= 0x115F) || (code >= 0x2E80 && code <= 0xA4CF)
                    || (code >= 0xAC00 && code <= 0xD7A3) || (code >= 0xF900 && code <= 0xFAFF)
                    || (code >= 0xFE30 && code <= 0xFE6F) || (code >= 0xFF00 && code <= 0xFF60)
                    || (code >= 0xFFE0 && code <= 0xFFE6);
            width += wide ? 2 : 1;
        }
        return width;
    }
}