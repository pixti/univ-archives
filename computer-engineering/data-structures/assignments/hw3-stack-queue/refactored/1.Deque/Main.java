import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.StringTokenizer;

public class Main {
    private static final int EMPTY_RESULT = -1;
    private static final int EMPTY_TRUE = 1;
    private static final int EMPTY_FALSE = 0;

    public static void main(String[] args) throws IOException {
        run();
    }

    private static void run() throws IOException {
        BufferedReader reader = new BufferedReader(new InputStreamReader(System.in));
        String firstLine = reader.readLine();
        if (firstLine == null || firstLine.trim().isEmpty()) {
            return;
        }

        int commandCount = Integer.parseInt(firstLine.trim());
        MyDeque<Integer> deque = new MyDeque<>();
        StringBuilder output = new StringBuilder();

        for (int i = 0; i < commandCount; i++) {
            String line = reader.readLine();
            if (line == null) {
                break;
            }
            executeCommand(deque, line.trim(), output);
        }
        System.out.print(output);
    }

    private static void executeCommand(MyDeque<Integer> deque, String line, StringBuilder output) {
        StringTokenizer tokenizer = new StringTokenizer(line);
        if (!tokenizer.hasMoreTokens()) {
            return;
        }

        String command = tokenizer.nextToken();
        switch (command) {
            case "push_front":
                deque.addFirst(Integer.parseInt(tokenizer.nextToken()));
                break;
            case "push_back":
                deque.addLast(Integer.parseInt(tokenizer.nextToken()));
                break;
            case "pop_front":
                appendNullable(output, deque.removeFirst());
                break;
            case "pop_back":
                appendNullable(output, deque.removeLast());
                break;
            case "size":
                output.append(deque.size()).append('\n');
                break;
            case "empty":
                output.append(deque.isEmpty() ? EMPTY_TRUE : EMPTY_FALSE).append('\n');
                break;
            case "front":
                appendNullable(output, deque.first());
                break;
            case "back":
                appendNullable(output, deque.last());
                break;
            default:
                break;
        }
    }

    private static void appendNullable(StringBuilder output, Integer value) {
        output.append(value == null ? EMPTY_RESULT : value).append('\n');
    }
}
