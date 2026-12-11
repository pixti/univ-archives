package scheduler;

import scheduler.model.GanttSegment;
import scheduler.model.Process;
import scheduler.model.ProcessResult;
import scheduler.model.ScheduleResult;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Deque;
import java.util.List;

/**
 * CPU 스케쥴링 알고리즘 구현.
 *
 * <p>공통 규칙
 * <ul>
 *   <li>Job 큐 삽입 순서 = 도착시간 오름차순, 도착시간이 같으면 파일에 적힌 순서</li>
 *   <li>우선순위가 같으면 먼저 Job 큐에 삽입된 프로세스를 먼저 처리</li>
 *   <li>선점형 알고리즘의 문맥교환시간은 0</li>
 *   <li>RR 에서 타임아웃과 신규도착이 같은 시각이면 신규도착 프로세스를 큐에 먼저 넣음</li>
 * </ul>
 */
public final class Scheduler {

    /** Job 큐 삽입 순서 */
    private static final Comparator<Process> ARRIVAL_ORDER =
            Comparator.comparingInt(Process::arrival).thenComparingInt(Process::order);

    private Scheduler() {
    }

    public static ScheduleResult run(Algorithm algorithm, List<Process> processes, int quantum) {
        if (processes.isEmpty()) {
            throw new IllegalArgumentException("프로세스가 없습니다.");
        }
        if (algorithm.needsQuantum() && quantum <= 0) {
            throw new IllegalArgumentException("Time Quantum 은 1 이상이어야 합니다.");
        }
        Timeline timeline = switch (algorithm) {
            case FCFS -> nonPreemptive(processes, (a, b) -> 0);
            case SJF -> nonPreemptive(processes, Comparator.comparingInt(Process::burst));
            case HRN -> nonPreemptive(processes, null);
            case RR -> roundRobin(processes, quantum);
            case SRT -> shortestRemainingTime(processes);
        };
        List<ProcessResult> results = new ArrayList<>();
        for (Process p : processes) {
            results.add(new ProcessResult(p, timeline.completion[p.order()]));
        }
        return new ScheduleResult(algorithm, algorithm.needsQuantum() ? quantum : 0,
                timeline.segments, results);
    }

    /**
     * 비선점형 스케쥴링 (FCFS, SJF, HRN).
     * CPU 가 비면 준비 큐에서 priority 기준으로 가장 앞서는 프로세스를 골라 끝까지 실행한다.
     *
     * @param priority 앞설수록 작은 값을 주는 비교자. null 이면 HRN (응답비율이 높은 순)
     */
    private static Timeline nonPreemptive(List<Process> processes, Comparator<Process> priority) {
        List<Process> jobQueue = sortedByArrival(processes);
        Timeline timeline = new Timeline(processes.size());
        int time = jobQueue.get(0).arrival();

        while (!jobQueue.isEmpty()) {
            Process selected = null;
            for (Process p : jobQueue) {          // jobQueue 는 삽입 순서이므로 동률이면 앞의 것이 유지됨
                if (p.arrival() > time) {
                    break;
                }
                if (selected == null || isBetter(p, selected, priority, time)) {
                    selected = p;
                }
            }
            if (selected == null) {               // 준비된 프로세스가 없으면 다음 도착까지 유휴
                time = jobQueue.get(0).arrival();
                continue;
            }
            jobQueue.remove(selected);
            timeline.run(selected, time, time + selected.burst());
            time += selected.burst();
            timeline.completion[selected.order()] = time;
        }
        return timeline;
    }

    private static boolean isBetter(Process candidate, Process current,
                                    Comparator<Process> priority, int time) {
        if (priority != null) {
            return priority.compare(candidate, current) < 0;
        }
        // HRN: 응답비율 = (대기시간 + 작업시간) / 작업시간, 큰 것이 우선
        // 실수 오차를 피하기 위해 교차곱으로 비교
        long candidateSide = (long) (time - candidate.arrival() + candidate.burst()) * current.burst();
        long currentSide = (long) (time - current.arrival() + current.burst()) * candidate.burst();
        return candidateSide > currentSide;
    }

    /**
     * Round Robin. 단위 시간씩 진행하며, 같은 시각에 도착한 프로세스를
     * 타임아웃된 프로세스보다 먼저 준비 큐에 넣는다.
     */
    private static Timeline roundRobin(List<Process> processes, int quantum) {
        List<Process> jobQueue = sortedByArrival(processes);
        Timeline timeline = new Timeline(processes.size());
        int[] remaining = burstArray(processes);
        Deque<Process> readyQueue = new ArrayDeque<>();
        int next = 0;
        int finished = 0;
        int time = jobQueue.get(0).arrival();
        Process running = null;
        int used = 0;

        while (finished < processes.size()) {
            while (next < jobQueue.size() && jobQueue.get(next).arrival() <= time) {
                readyQueue.addLast(jobQueue.get(next++));      // 신규 도착 먼저
            }
            if (running != null && used == quantum) {
                readyQueue.addLast(running);                    // 그 다음 타임아웃된 프로세스
                running = null;
            }
            if (running == null) {
                if (readyQueue.isEmpty()) {
                    time = jobQueue.get(next).arrival();
                    continue;
                }
                running = readyQueue.pollFirst();
                used = 0;
            }
            timeline.run(running, time, time + 1);
            time++;
            used++;
            if (--remaining[running.order()] == 0) {
                timeline.completion[running.order()] = time;
                finished++;
                running = null;
            }
        }
        return timeline;
    }

    /**
     * SRT (선점형 SJF). 남은 시간이 더 짧은 프로세스가 도착하면 즉시 선점한다.
     * 남은 시간이 같으면 선점하지 않고, 준비 큐 안에서는 먼저 삽입된 프로세스가 우선이다.
     */
    private static Timeline shortestRemainingTime(List<Process> processes) {
        List<Process> jobQueue = sortedByArrival(processes);
        Timeline timeline = new Timeline(processes.size());
        int[] remaining = burstArray(processes);
        List<Process> readyQueue = new ArrayList<>();           // 리스트 순서 = 삽입 순서
        int next = 0;
        int finished = 0;
        int time = jobQueue.get(0).arrival();
        Process running = null;

        while (finished < processes.size()) {
            while (next < jobQueue.size() && jobQueue.get(next).arrival() <= time) {
                readyQueue.add(jobQueue.get(next++));
            }
            Process shortest = null;
            for (Process p : readyQueue) {
                if (shortest == null || remaining[p.order()] < remaining[shortest.order()]) {
                    shortest = p;
                }
            }
            if (running != null && shortest != null
                    && remaining[shortest.order()] < remaining[running.order()]) {
                readyQueue.add(running);                         // 선점된 프로세스는 큐 맨 뒤로
                running = null;
            }
            if (running == null) {
                if (shortest == null) {
                    time = jobQueue.get(next).arrival();
                    continue;
                }
                readyQueue.remove(shortest);
                running = shortest;
            }
            timeline.run(running, time, time + 1);
            time++;
            if (--remaining[running.order()] == 0) {
                timeline.completion[running.order()] = time;
                finished++;
                running = null;
            }
        }
        return timeline;
    }

    private static List<Process> sortedByArrival(List<Process> processes) {
        List<Process> sorted = new ArrayList<>(processes);
        sorted.sort(ARRIVAL_ORDER);
        return sorted;
    }

    private static int[] burstArray(List<Process> processes) {
        int[] burst = new int[processes.size()];
        for (Process p : processes) {
            burst[p.order()] = p.burst();
        }
        return burst;
    }

    /** 간트차트 구간과 종료 시각을 모으는 도우미. 연속된 같은 프로세스 구간은 하나로 합친다. */
    private static final class Timeline {
        final List<GanttSegment> segments = new ArrayList<>();
        final int[] completion;

        Timeline(int size) {
            completion = new int[size];
        }

        void run(Process p, int start, int end) {
            if (!segments.isEmpty()) {
                GanttSegment last = segments.get(segments.size() - 1);
                if (last.end() < start) {
                    segments.add(new GanttSegment(null, last.end(), start));   // 유휴 구간
                } else if (last.process() == p) {
                    segments.set(segments.size() - 1, new GanttSegment(p, last.start(), end));
                    return;
                }
            }
            segments.add(new GanttSegment(p, start, end));
        }
    }
}
