package scheduler;

import scheduler.model.Process;

import java.io.IOException;
import java.nio.charset.Charset;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * "이름, 도착시간, 작업시간" 형식의 입력 파일을 읽는다.
 */
public final class InputLoader {

    public static final String DEFAULT_FILE_NAME = "Input.txt";
    public static final int MAX_PROCESSES = 5;

    private InputLoader() {
    }

    /** 실행 위치(작업 디렉토리)의 Input.txt */
    public static Path defaultInputPath() {
        return Paths.get(DEFAULT_FILE_NAME).toAbsolutePath();
    }

    public static List<Process> load(Path path) throws IOException {
        if (!Files.exists(path)) {
            throw new IOException("입력 파일을 찾을 수 없습니다: " + path);
        }
        return parse(readText(path));
    }

    public static List<Process> parse(String text) {
        List<Process> processes = new ArrayList<>();
        Set<String> names = new HashSet<>();
        String[] lines = text.split("\\R");
        for (int i = 0; i < lines.length; i++) {
            String line = lines[i].replace("﻿", "").trim();
            if (line.isEmpty()) {
                continue;
            }
            int lineNo = i + 1;
            String[] parts = line.split(",");
            if (parts.length != 3) {
                throw new IllegalArgumentException(
                        lineNo + "번째 줄 형식 오류 (이름, 도착시간, 작업시간): \"" + line + "\"");
            }
            String name = parts[0].trim();
            int arrival = parseInt(parts[1], lineNo, "도착시간");
            int burst = parseInt(parts[2], lineNo, "작업시간");
            if (name.isEmpty()) {
                throw new IllegalArgumentException(lineNo + "번째 줄: 프로세스 이름이 비어 있습니다.");
            }
            if (!names.add(name)) {
                throw new IllegalArgumentException(lineNo + "번째 줄: 프로세스 이름이 중복됩니다 (" + name + ")");
            }
            if (arrival < 0) {
                throw new IllegalArgumentException(lineNo + "번째 줄: 도착시간은 0 이상이어야 합니다.");
            }
            if (burst <= 0) {
                throw new IllegalArgumentException(lineNo + "번째 줄: 작업시간은 1 이상이어야 합니다.");
            }
            processes.add(new Process(name, arrival, burst, processes.size()));
        }
        if (processes.isEmpty()) {
            throw new IllegalArgumentException("입력 파일에 프로세스가 없습니다.");
        }
        if (processes.size() > MAX_PROCESSES) {
            throw new IllegalArgumentException(
                    "프로세스는 최대 " + MAX_PROCESSES + "개까지 입력할 수 있습니다. (현재 " + processes.size() + "개)");
        }
        return processes;
    }

    private static int parseInt(String value, int lineNo, String field) {
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(
                    lineNo + "번째 줄: " + field + "이(가) 정수가 아닙니다 (\"" + value.trim() + "\")");
        }
    }

    /** UTF-8 로 읽어보고, 실패하면 Windows 메모장 기본 인코딩(MS949)으로 읽는다. */
    private static String readText(Path path) throws IOException {
        byte[] bytes = Files.readAllBytes(path);
        try {
            return StandardCharsets.UTF_8.newDecoder()
                    .onMalformedInput(CodingErrorAction.REPORT)
                    .decode(java.nio.ByteBuffer.wrap(bytes))
                    .toString();
        } catch (CharacterCodingException e) {
            Charset fallback = Charset.isSupported("MS949") ? Charset.forName("MS949") : Charset.defaultCharset();
            return new String(bytes, fallback);
        }
    }
}
