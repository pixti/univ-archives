package scheduler.model;

/**
 * 간트차트의 한 구간. process 가 null 이면 CPU 유휴(Idle) 구간이다.
 */
public record GanttSegment(Process process, int start, int end) {

    public static final String IDLE = "Idle";

    public boolean isIdle() {
        return process == null;
    }

    public String label() {
        return isIdle() ? IDLE : process.name();
    }

    public int length() {
        return end - start;
    }
}
