package scheduler;

import scheduler.model.Process;
import scheduler.model.ScheduleResult;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.Scanner;

/**
 * 과제 실행예제와 동일한 콘솔 모드. (Main 에 --cli 옵션을 주면 실행됨)
 */
public final class ConsoleApp {

    private ConsoleApp() {
    }

    public static void run(Path inputPath) {
        List<Process> processes;
        try {
            processes = InputLoader.load(inputPath);
        } catch (IOException | IllegalArgumentException e) {
            System.out.println("[오류] " + e.getMessage());
            return;
        }
        System.out.println("입력 파일: " + inputPath + " (프로세스 " + processes.size() + "개)");

        Scanner scanner = new Scanner(System.in);
        while (true) {
            System.out.print("> Select Scheduling Algorithm (1. FCFS, 2. SJF, 3. HRN, 4. RR, 5. SRT) ? ");
            if (!scanner.hasNextLine()) {
                return;
            }
            String line = scanner.nextLine().replace("\uFEFF", "").trim();
            if (line.equalsIgnoreCase("q") || line.equals("0")) {
                return;
            }
            Algorithm algorithm = Algorithm.fromNumber(parseOrZero(line));
            if (algorithm == null) {
                System.out.println("1~5 사이의 번호를 입력하세요. (종료: 0 또는 q)");
                continue;
            }
            int quantum = 0;
            if (algorithm.needsQuantum()) {
                while (quantum <= 0) {
                    System.out.print("> Input Time Quantum ? ");
                    if (!scanner.hasNextLine()) {
                        return;
                    }
                    quantum = parseOrZero(scanner.nextLine().trim());
                    if (quantum <= 0) {
                        System.out.println("1 이상의 정수를 입력하세요.");
                    }
                }
            }
            ScheduleResult result = Scheduler.run(algorithm, processes, quantum);
            System.out.println();
            System.out.println(ResultFormatter.format(result));
        }
    }

    private static int parseOrZero(String s) {
        try {
            return Integer.parseInt(s.replace("\uFEFF", "").trim());
        } catch (NumberFormatException e) {
            return 0;
        }
    }
}
