package scheduler.gui;

import scheduler.Algorithm;
import scheduler.InputLoader;
import scheduler.ResultFormatter;
import scheduler.Scheduler;
import scheduler.model.Process;
import scheduler.model.ProcessResult;
import scheduler.model.ScheduleResult;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JSplitPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.table.TableCellRenderer;
import javax.swing.table.TableColumn;
import javax.swing.border.EmptyBorder;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

public class MainFrame extends JFrame {

    private static final String AVERAGE_LABEL = "Average (평균)";

    private final JLabel fileLabel = new JLabel();
    private final DefaultTableModel inputModel = readOnlyModel(
            header("Process", "프로세스"), header("Arrival Time", "도착 시간"), header("Burst Time", "작업 시간"));
    private final DefaultTableModel resultModel = readOnlyModel(
            header("Process", "프로세스"), header("Arrival", "도착 시간"), header("Burst", "작업 시간"),
            header("Completion", "종료 시각"), header("Waiting Time", "대기 시간"),
            header("Turnaround Time", "반환 시간"));
    private final DefaultTableModel compareModel = readOnlyModel(
            header("Algorithm", "알고리즘"), header("Average Waiting Time", "평균 대기 시간"),
            header("Average Turnaround Time", "평균 반환 시간"));

    private final Map<Algorithm, JRadioButton> algorithmButtons = new EnumMap<>(Algorithm.class);
    private final JSpinner quantumSpinner = new JSpinner(new SpinnerNumberModel(3, 1, 1000, 1));
    private final JLabel quantumLabel = new JLabel("Time Quantum :");
    private final JButton runButton = new JButton("Run (실행)");
    private final JButton compareButton = new JButton("Compare All (전체 알고리즘 비교)");

    private final JLabel resultTitle = new JLabel(" ");
    private final GanttChartPanel ganttPanel = new GanttChartPanel();
    private final JTextArea textOutput = new JTextArea();
    private final JPanel compareGanttBox = new JPanel();
    private final JTabbedPane tabs = new JTabbedPane();
    private final JLabel statusBar = new JLabel(" ");

    private Path inputPath;
    private List<Process> processes = new ArrayList<>();

    public MainFrame(Path initialInput) {
        super("CPU Scheduling Simulator");
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JPanel root = new JPanel(new BorderLayout(8, 8));
        root.setBorder(new EmptyBorder(10, 10, 6, 10));
        root.add(buildFileBar(), BorderLayout.NORTH);

        JComponent left = buildLeftPanel();
        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, left, buildTabs());
        split.setResizeWeight(0);
        split.setBorder(null);
        split.setDividerLocation(left.getPreferredSize().width + 4);   // 글꼴 크기(화면 배율)에 맞춘 폭
        root.add(split, BorderLayout.CENTER);

        statusBar.setForeground(Color.DARK_GRAY);
        root.add(statusBar, BorderLayout.SOUTH);
        setContentPane(root);

        setSize(1280, 760);
        setMinimumSize(new Dimension(900, 560));
        setLocationRelativeTo(null);

        updateQuantumEnabled();
        loadFile(initialInput, false);
    }

    // ------------------------------------------------------------------ 화면 구성

    private JComponent buildFileBar() {
        JPanel bar = new JPanel(new BorderLayout(8, 0));
        bar.add(fileLabel, BorderLayout.CENTER);

        JButton reload = new JButton("Reload Input.txt (불러오기)");
        reload.setToolTipText("실행 폴더의 " + InputLoader.DEFAULT_FILE_NAME + " 를 다시 읽습니다.");
        reload.addActionListener(e -> loadFile(InputLoader.defaultInputPath(), true));

        JButton open = new JButton("Open File... (다른 파일 열기)");
        open.addActionListener(e -> chooseFile());

        JButton random = new JButton("Random (랜덤 생성)");
        random.setToolTipText("무작위 프로세스를 화면에만 불러옵니다. Input.txt 는 바뀌지 않습니다.");
        random.addActionListener(e -> loadRandom());

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        buttons.add(reload);
        buttons.add(open);
        buttons.add(random);
        bar.add(buttons, BorderLayout.EAST);
        return bar;
    }

    private JComponent buildLeftPanel() {
        JPanel left = new JPanel();
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));

        JTable inputTable = createTable(inputModel);
        inputTable.setDefaultRenderer(Object.class, new ProcessColorRenderer());
        fitColumns(inputTable);
        JScrollPane inputScroll = new JScrollPane(inputTable);
        inputScroll.setPreferredSize(new Dimension(inputTable.getPreferredSize().width + 20,
                inputTable.getTableHeader().getPreferredSize().height
                        + inputTable.getRowHeight() * InputLoader.MAX_PROCESSES + 40));
        inputScroll.setBorder(BorderFactory.createTitledBorder(
                "Processes (입력 프로세스, 최대 " + InputLoader.MAX_PROCESSES + "개)"));
        inputScroll.setAlignmentX(Component.LEFT_ALIGNMENT);
        left.add(inputScroll);
        left.add(Box.createVerticalStrut(8));

        JPanel algoPanel = new JPanel(new GridLayout(0, 1, 0, 2));
        algoPanel.setBorder(BorderFactory.createTitledBorder("Scheduling Algorithm (스케쥴링 알고리즘)"));
        ButtonGroup group = new ButtonGroup();
        for (Algorithm a : Algorithm.values()) {
            JRadioButton rb = new JRadioButton("<html>" + a + "<br><font color='#666666'>"
                    + (a.isPreemptive() ? "Preemptive (선점)" : "Non-preemptive (비선점)") + "</font></html>");
            rb.addActionListener(e -> updateQuantumEnabled());
            group.add(rb);
            algoPanel.add(rb);
            algorithmButtons.put(a, rb);
        }
        algorithmButtons.get(Algorithm.FCFS).setSelected(true);

        JPanel quantumRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        quantumRow.add(quantumLabel);
        quantumSpinner.setPreferredSize(new Dimension(70, quantumSpinner.getPreferredSize().height));
        quantumRow.add(quantumSpinner);
        algoPanel.add(quantumRow);
        algoPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        algoPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, algoPanel.getPreferredSize().height));
        left.add(algoPanel);
        left.add(Box.createVerticalStrut(10));

        runButton.setFont(runButton.getFont().deriveFont(Font.BOLD, runButton.getFont().getSize2D() + 1));
        runButton.addActionListener(e -> runSelected());
        compareButton.addActionListener(e -> runComparison());
        JPanel buttonPanel = new JPanel(new GridLayout(0, 1, 0, 6));
        buttonPanel.add(runButton);
        buttonPanel.add(compareButton);
        buttonPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        buttonPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, buttonPanel.getPreferredSize().height));
        left.add(buttonPanel);
        left.add(Box.createVerticalGlue());

        getRootPane().setDefaultButton(runButton);
        left.setMinimumSize(new Dimension(left.getPreferredSize().width, 0));
        return left;
    }

    private JComponent buildTabs() {
        // 실행 결과 탭
        JPanel resultPanel = new JPanel(new BorderLayout(6, 6));
        resultTitle.setFont(resultTitle.getFont().deriveFont(Font.BOLD, resultTitle.getFont().getSize2D() + 4));
        resultPanel.add(resultTitle, BorderLayout.NORTH);

        JScrollPane ganttScroll = new JScrollPane(ganttPanel);
        ganttScroll.setBorder(BorderFactory.createTitledBorder("Gantt Chart (간트차트)"));
        ganttScroll.setPreferredSize(new Dimension(600, ganttPanel.getPreferredSize().height + 40));

        JTable resultTable = createTable(resultModel);
        resultTable.setDefaultRenderer(Object.class, new ProcessColorRenderer());
        JScrollPane tableScroll = new JScrollPane(resultTable);
        tableScroll.setBorder(BorderFactory.createTitledBorder("Result (결과)"));

        textOutput.setEditable(false);
        textOutput.setFont(new Font(Font.MONOSPACED, Font.PLAIN, textOutput.getFont().getSize() + 1));
        JScrollPane textScroll = new JScrollPane(textOutput);
        textScroll.setBorder(BorderFactory.createTitledBorder("Logs"));
        textScroll.setPreferredSize(new Dimension(textOutput.getFontMetrics(textOutput.getFont()).charWidth('0') * 28, 0));
        tableScroll.setPreferredSize(new Dimension(400, 0));

        JSplitPane bottom = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, tableScroll, textScroll);
        bottom.setResizeWeight(1.0);
        bottom.setBorder(null);

        JPanel center = new JPanel(new BorderLayout(6, 6));
        center.add(ganttScroll, BorderLayout.NORTH);
        center.add(bottom, BorderLayout.CENTER);
        resultPanel.add(center, BorderLayout.CENTER);
        resultPanel.setBorder(new EmptyBorder(6, 6, 6, 6));

        // 비교 탭
        JPanel comparePanel = new JPanel(new BorderLayout(6, 6));
        comparePanel.setBorder(new EmptyBorder(6, 6, 6, 6));
        JTable compareTable = createTable(compareModel);
        DefaultTableCellRenderer center2 = new DefaultTableCellRenderer();
        center2.setHorizontalAlignment(SwingConstants.CENTER);
        compareTable.setDefaultRenderer(Object.class, center2);
        fitColumns(compareTable);
        JScrollPane compareScroll = new JScrollPane(compareTable);
        int headerHeight = compareTable.getTableHeader().getPreferredSize().height;
        compareScroll.setPreferredSize(new Dimension(600,
                headerHeight + compareTable.getRowHeight() * Algorithm.values().length + 26));
        comparePanel.add(compareScroll, BorderLayout.NORTH);

        compareGanttBox.setLayout(new BoxLayout(compareGanttBox, BoxLayout.Y_AXIS));
        JScrollPane boxScroll = new JScrollPane(compareGanttBox);
        boxScroll.getVerticalScrollBar().setUnitIncrement(16);
        comparePanel.add(boxScroll, BorderLayout.CENTER);

        tabs.addTab("Result (실행 결과)", resultPanel);
        tabs.addTab("Comparison (알고리즘 비교)", comparePanel);
        return tabs;
    }

    // ------------------------------------------------------------------ 동작

    private void chooseFile() {
        JFileChooser chooser = new JFileChooser(inputPath != null ? inputPath.getParent().toFile()
                : new File(System.getProperty("user.dir")));
        chooser.setFileFilter(new FileNameExtensionFilter("텍스트 파일 (*.txt)", "txt"));
        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            loadFile(chooser.getSelectedFile().toPath(), true);
        }
    }

    private void loadFile(Path path, boolean showErrorDialog) {
        inputPath = path;
        fileLabel.setForeground(Color.BLACK);
        fileLabel.setText("입력 파일 : " + path);
        List<Process> loaded;
        try {
            loaded = InputLoader.load(path);
        } catch (IOException | IllegalArgumentException e) {
            setProcesses(new ArrayList<>());
            setStatus("입력 파일 오류: " + e.getMessage(), true);
            if (showErrorDialog) {
                JOptionPane.showMessageDialog(this, e.getMessage(), "입력 파일 오류", JOptionPane.ERROR_MESSAGE);
            }
            return;
        }
        setProcesses(loaded);
        setStatus("프로세스 " + loaded.size() + "개를 불러왔습니다.", false);
    }

    /**
     * 1~5개의 무작위 프로세스를 화면에만 불러온다. 검사용 Input.txt 를 지키기 위해 파일에는 저장하지 않는다.
     * 도착시간 0~20, 작업시간 1~30. 생성된 값은 Input.txt 형식으로 Logs 에 표시한다.
     */
    private void loadRandom() {
        Random random = new Random();
        int count = 1 + random.nextInt(InputLoader.MAX_PROCESSES);
        int[] arrivals = new int[count];
        for (int i = 0; i < count; i++) {
            arrivals[i] = random.nextInt(21);
        }
        Arrays.sort(arrivals);

        StringBuilder text = new StringBuilder();
        for (int i = 0; i < count; i++) {
            text.append("P").append(i + 1).append(", ").append(arrivals[i]).append(", ")
                    .append(1 + random.nextInt(30)).append(System.lineSeparator());
        }
        setProcesses(InputLoader.parse(text.toString()));

        fileLabel.setForeground(new Color(0xC62828));
        fileLabel.setText("입력 : Random data (랜덤 데이터) - Input.txt 는 바뀌지 않음. 되돌리려면 [Reload Input.txt]");
        textOutput.setText("Random input (랜덤 입력)" + System.lineSeparator() + text);
        setStatus("랜덤 프로세스 " + count + "개를 생성했습니다.", false);
    }

    private void setProcesses(List<Process> loaded) {
        processes = loaded;
        clearResults();
        inputModel.setRowCount(0);
        for (Process p : processes) {
            inputModel.addRow(new Object[]{p.name(), p.arrival(), p.burst()});
        }
        updateButtons();
    }

    private void runSelected() {
        Algorithm algorithm = selectedAlgorithm();
        int quantum = algorithm.needsQuantum() ? askQuantum() : 0;
        if (quantum < 0) {
            return;
        }
        ScheduleResult result = Scheduler.run(algorithm, processes, quantum);
        showResult(result);
        tabs.setSelectedIndex(0);
        setStatus(algorithm.shortName() + " 실행 완료", false);
    }

    /** Time Quantum 입력칸의 값을 읽는다. 잘못된 값이면 안내 후 -1 */
    private int askQuantum() {
        try {
            quantumSpinner.commitEdit();
        } catch (java.text.ParseException e) {
            JOptionPane.showMessageDialog(this, "Time Quantum 은 1 이상의 정수를 입력하세요.",
                    "Time Quantum 오류", JOptionPane.WARNING_MESSAGE);
            quantumSpinner.requestFocusInWindow();
            return -1;
        }
        return (Integer) quantumSpinner.getValue();
    }

    private void showResult(ScheduleResult result) {
        String title = result.algorithm().shortName() + " - " + result.algorithm().fullName();
        if (result.algorithm().needsQuantum()) {
            title += "   (Time Quantum = " + result.quantum() + ")";
        }
        resultTitle.setText(title);
        ganttPanel.setResult(result);

        resultModel.setRowCount(0);
        for (ProcessResult r : result.results()) {
            Process p = r.process();
            resultModel.addRow(new Object[]{p.name(), p.arrival(), p.burst(),
                    r.completion(), r.waiting(), r.turnaround()});
        }
        resultModel.addRow(new Object[]{AVERAGE_LABEL, "", "", "",
                ResultFormatter.averageWaiting(result),
                ResultFormatter.averageTurnaround(result)});

        textOutput.setText(ResultFormatter.format(result));
        textOutput.setCaretPosition(0);
    }

    private void runComparison() {
        int quantum = askQuantum();
        if (quantum < 0) {
            return;
        }
        compareModel.setRowCount(0);
        compareGanttBox.removeAll();
        for (Algorithm a : Algorithm.values()) {
            ScheduleResult r = Scheduler.run(a, processes, quantum);
            String name = a.needsQuantum() ? a.shortName() + " (Q=" + quantum + ")" : a.shortName();
            compareModel.addRow(new Object[]{name,
                    ResultFormatter.averageWaiting(r),
                    ResultFormatter.averageTurnaround(r)});

            GanttChartPanel chart = new GanttChartPanel();
            chart.setResult(r);
            JScrollPane chartScroll = new JScrollPane(chart);
            chartScroll.setBorder(BorderFactory.createTitledBorder(name
                    + "  |  Avg Waiting (평균 대기) " + ResultFormatter.averageWaiting(r)
                    + "  /  Avg Turnaround (평균 반환) " + ResultFormatter.averageTurnaround(r)));
            int chartHeight = chart.getPreferredSize().height + 40;
            chartScroll.setPreferredSize(new Dimension(600, chartHeight));
            chartScroll.setMaximumSize(new Dimension(Integer.MAX_VALUE, chartHeight));
            compareGanttBox.add(chartScroll);
        }
        compareGanttBox.revalidate();
        compareGanttBox.repaint();
        tabs.setSelectedIndex(1);
        setStatus("5개 알고리즘 비교 완료 (RR Time Quantum = " + quantum + ")", false);
    }

    private void clearResults() {
        resultTitle.setText(" ");
        ganttPanel.setResult(null);
        resultModel.setRowCount(0);
        textOutput.setText("");
        compareModel.setRowCount(0);
        compareGanttBox.removeAll();
        compareGanttBox.revalidate();
        compareGanttBox.repaint();
    }

    private Algorithm selectedAlgorithm() {
        for (Map.Entry<Algorithm, JRadioButton> e : algorithmButtons.entrySet()) {
            if (e.getValue().isSelected()) {
                return e.getKey();
            }
        }
        return Algorithm.FCFS;
    }

    private void updateQuantumEnabled() {
        boolean rr = selectedAlgorithm().needsQuantum();
        quantumLabel.setEnabled(rr);
        quantumSpinner.setEnabled(rr);
    }

    private void updateButtons() {
        boolean ready = !processes.isEmpty();
        runButton.setEnabled(ready);
        compareButton.setEnabled(ready);
    }

    private void setStatus(String message, boolean error) {
        statusBar.setForeground(error ? new Color(0xC62828) : Color.DARK_GRAY);
        statusBar.setText(message);
    }

    /** 영어 아래 줄에 한글을 병기한 표 머리글. 높이는 글꼴 크기에 맞춰 자동으로 정해진다. */
    private static String header(String english, String korean) {
        return "<html><center>" + english + "<br>(" + korean + ")</center></html>";
    }

    /**
     * 화면 배율(125%, 150% 등)이나 큰 글꼴에서도 글자가 잘리지 않는 표.
     * 행 높이는 글꼴 높이 기준, 열 너비는 내용 기준으로 정하고, 창이 좁으면 가로 스크롤한다.
     */
    private static JTable createTable(DefaultTableModel model) {
        JTable table = new JTable(model) {
            @Override
            public boolean getScrollableTracksViewportWidth() {
                return getParent() == null || getPreferredSize().width <= getParent().getWidth();
            }
        };
        table.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
        table.getTableHeader().setReorderingAllowed(false);
        table.setRowHeight(table.getFontMetrics(table.getFont()).getHeight() + 10);
        model.addTableModelListener(e -> SwingUtilities.invokeLater(() -> fitColumns(table)));
        return table;
    }

    /** 각 열의 기본 너비를 머리글과 셀 내용 중 가장 넓은 것에 맞춘다. */
    private static void fitColumns(JTable table) {
        for (int c = 0; c < table.getColumnCount(); c++) {
            TableColumn column = table.getColumnModel().getColumn(c);
            TableCellRenderer headerRenderer = column.getHeaderRenderer() != null
                    ? column.getHeaderRenderer() : table.getTableHeader().getDefaultRenderer();
            int width = headerRenderer.getTableCellRendererComponent(
                    table, column.getHeaderValue(), false, false, -1, c).getPreferredSize().width;
            for (int r = 0; r < table.getRowCount(); r++) {
                width = Math.max(width,
                        table.prepareRenderer(table.getCellRenderer(r, c), r, c).getPreferredSize().width);
            }
            column.setPreferredWidth(width + 14);
        }
        table.revalidate();
    }

    private static DefaultTableModel readOnlyModel(String... columns) {
        return new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    /** 첫 열(프로세스 이름)에 간트차트와 같은 색 표시, Average 행은 굵게 */
    private class ProcessColorRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                       boolean hasFocus, int row, int column) {
            super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            setHorizontalAlignment(column == 0 ? SwingConstants.LEFT : SwingConstants.CENTER);
            Object first = table.getValueAt(row, 0);
            boolean average = AVERAGE_LABEL.equals(first);
            setFont(getFont().deriveFont(average ? Font.BOLD : Font.PLAIN));
            setIcon(null);
            if (column == 0 && !average) {
                for (Process p : processes) {
                    if (p.name().equals(first)) {
                        setIcon(new ColorIcon(GanttChartPanel.colorOf(p.order())));
                        break;
                    }
                }
            }
            if (!isSelected) {
                setBackground(average ? new Color(0xF1F3F6) : Color.WHITE);
            }
            return this;
        }
    }
}
