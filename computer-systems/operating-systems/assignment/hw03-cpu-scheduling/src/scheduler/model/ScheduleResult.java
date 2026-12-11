package scheduler.model;

import scheduler.Algorithm;

import java.util.List;

/**
 * 스케쥴링 실행 결과 (간트차트 + 프로세스별 결과).
 *
 * @param results 입력 파일 순서대로 정렬된 프로세스별 결과
 * @param quantum RR 일 때의 타임 퀀텀 (그 외에는 0)
 */
public record ScheduleResult(Algorithm algorithm, int quantum,
                             List<GanttSegment> gantt, List<ProcessResult> results) {

    public int totalWaiting() {
        return results.stream().mapToInt(ProcessResult::waiting).sum();
    }

    public int totalTurnaround() {
        return results.stream().mapToInt(ProcessResult::turnaround).sum();
    }

    public double averageWaiting() {
        return results.isEmpty() ? 0 : (double) totalWaiting() / results.size();
    }

    public double averageTurnaround() {
        return results.isEmpty() ? 0 : (double) totalTurnaround() / results.size();
    }

    public int startTime() {
        return gantt.isEmpty() ? 0 : gantt.get(0).start();
    }

    public int endTime() {
        return gantt.isEmpty() ? 0 : gantt.get(gantt.size() - 1).end();
    }
}
