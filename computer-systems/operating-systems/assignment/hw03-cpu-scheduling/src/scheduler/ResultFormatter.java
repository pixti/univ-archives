package scheduler;

import scheduler.model.GanttSegment;
import scheduler.model.ProcessResult;
import scheduler.model.ScheduleResult;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

/**
 * 과제 출력예제 형식의 텍스트 결과를 만든다.
 */
public final class ResultFormatter {

    private ResultFormatter() {
    }

    public static String format(ScheduleResult result) {
        return formatGantt(result) + System.lineSeparator() + formatTable(result);
    }

    /**
     * 간트차트
     * Time Process
     *  0   P1
     * ...  P1
     * 30   P2
     * ...
     */
    public static String formatGantt(ScheduleResult result) {
        StringBuilder sb = new StringBuilder();
        String nl = System.lineSeparator();
        sb.append("간트차트").append(nl);
        sb.append(String.format("%-6s%s", "Time", "Process")).append(nl);
        List<GanttSegment> gantt = result.gantt();
        for (GanttSegment s : gantt) {
            sb.append(String.format("%4d  %s", s.start(), s.label())).append(nl);
            sb.append(String.format("%4s  %s", "...", s.label())).append(nl);
        }
        GanttSegment last = gantt.get(gantt.size() - 1);
        sb.append(String.format("%4d  %s", last.end(), last.label())).append(nl);
        return sb.toString();
    }

    public static String formatTable(ScheduleResult result) {
        StringBuilder sb = new StringBuilder();
        String nl = System.lineSeparator();
        String row = "%-10s%-15s%s";
        sb.append(String.format(row, "Process", "Waiting Time", "Turnaround Time")).append(nl);
        for (ProcessResult r : result.results()) {
            sb.append(String.format(row, r.process().name(), r.waiting(), r.turnaround())).append(nl);
        }
        sb.append(String.format(row, "Average",
                formatNumber(result.averageWaiting()), formatNumber(result.averageTurnaround()))).append(nl);
        return sb.toString();
    }

    /** 평균을 소수와 분수(합계/개수)로 함께 표기. 예: "23.667 (= 71/3)" */
    public static String formatAverage(int total, int count) {
        return formatNumber((double) total / count) + " (= " + total + "/" + count + ")";
    }

    public static String averageWaiting(ScheduleResult result) {
        return formatAverage(result.totalWaiting(), result.results().size());
    }

    public static String averageTurnaround(ScheduleResult result) {
        return formatAverage(result.totalTurnaround(), result.results().size());
    }

    /** 23 → "23", 26.5 → "26.5", 23.6666… → "23.667" (소수점 셋째 자리 반올림) */
    public static String formatNumber(double value) {
        BigDecimal bd = BigDecimal.valueOf(value).setScale(3, RoundingMode.HALF_UP).stripTrailingZeros();
        return bd.scale() < 0 ? bd.setScale(0).toPlainString() : bd.toPlainString();
    }
}
