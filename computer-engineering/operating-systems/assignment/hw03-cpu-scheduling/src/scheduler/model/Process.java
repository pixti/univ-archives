package scheduler.model;

/**
 * Input.txt 한 줄에 해당하는 프로세스 정보.
 *
 * @param name    프로세스 이름 (예: P1)
 * @param arrival 도착 시간
 * @param burst   작업 시간 (CPU Burst Time)
 * @param order   파일에서 읽힌 순서 (0부터). 도착 시간이 같을 때 Job 큐 삽입 순서로 사용
 */
public record Process(String name, int arrival, int burst, int order) {
}
