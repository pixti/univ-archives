package scheduler;

import scheduler.gui.MainFrame;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import java.awt.GraphicsEnvironment;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;

/**
 * 실행 방법
 * <pre>
 *   java scheduler.Main                 GUI 모드 (기본)
 *   java scheduler.Main --cli           콘솔 모드
 *   java scheduler.Main [--cli] 파일경로   Input.txt 대신 다른 파일 사용
 * </pre>
 */
public class Main {

    public static void main(String[] args) {
        boolean cli = Arrays.asList(args).contains("--cli") || GraphicsEnvironment.isHeadless();
        Path input = Arrays.stream(args)
                .filter(a -> !a.startsWith("--"))
                .findFirst()
                .map(a -> Paths.get(a).toAbsolutePath())
                .orElse(InputLoader.defaultInputPath());

        if (cli) {
            ConsoleApp.run(input);
            return;
        }
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {
                // 기본 Look & Feel 사용
            }
            new MainFrame(input).setVisible(true);
        });
    }
}
