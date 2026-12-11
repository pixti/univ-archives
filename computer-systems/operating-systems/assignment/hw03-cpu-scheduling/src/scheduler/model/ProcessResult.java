package scheduler.model;

/**
 * 프로세스 하나의 스케쥴링 결과.
 */
public record ProcessResult(Process process, int completion) {

    /** 반환시간 = 종료시간 - 도착시간 */
    public int turnaround() {
        return completion - process.arrival();
    }

    /** 대기시간 = 반환시간 - 작업시간 */
    public int waiting() {
        return turnaround() - process.burst();
    }
}
