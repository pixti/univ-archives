package scheduler;

public enum Algorithm {
    FCFS(1, "FCFS", "First Come First Served", false),
    SJF(2, "SJF", "Shortest Job First", false),
    HRN(3, "HRN", "Highest Response-ratio Next", false),
    RR(4, "RR", "Round Robin", true),
    SRT(5, "SRT", "Shortest Remaining Time", true);

    private final int number;
    private final String shortName;
    private final String fullName;
    private final boolean preemptive;

    Algorithm(int number, String shortName, String fullName, boolean preemptive) {
        this.number = number;
        this.shortName = shortName;
        this.fullName = fullName;
        this.preemptive = preemptive;
    }

    public int number() {
        return number;
    }

    public String shortName() {
        return shortName;
    }

    public String fullName() {
        return fullName;
    }

    public boolean isPreemptive() {
        return preemptive;
    }

    public boolean needsQuantum() {
        return this == RR;
    }

    public static Algorithm fromNumber(int number) {
        for (Algorithm a : values()) {
            if (a.number == number) {
                return a;
            }
        }
        return null;
    }

    @Override
    public String toString() {
        return number + ". " + shortName + " (" + fullName + ")";
    }
}
