package ics26012;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;

/**
 * Owner: Diesel Tau V. Cruz
 */
public class ScanApp {
    public static class Module implements MainDashboard.SchedulerModule {
        @Override public String getName() { return "SCAN"; }
        @Override public Category getCategory() { return Category.DISK; }

        @Override
        public JPanel createPanel(Runnable backToMenu) {
            ScanPanel scan = new ScanPanel(new SCANScheduler());
            scan.setOnExit(backToMenu);

            JButton back = new JButton("\u2190 Back to Main Menu");
            back.addActionListener(e -> backToMenu.run());
            JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
            bar.add(back);

            JPanel screen = new JPanel(new BorderLayout());
            screen.add(bar, BorderLayout.NORTH);
            screen.add(scan, BorderLayout.CENTER);
            return screen;
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Disk Scheduling Simulator - SCAN");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setContentPane(new ScanPanel(new SCANScheduler()));
            frame.pack();
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }
}

interface DiskScheduler {
    enum Direction {
        UP("Toward higher cylinders"),
        DOWN("Toward lower cylinders");

        private final String label;
        Direction(String label) { this.label = label; }
        @Override public String toString() { return label; }
    }

    final class Step {
        public final int from;
        public final int to;
        public final int distance;
        public final int cumulative;

        public Step(int from, int to, int cumulative) {
            this.from = from;
            this.to = to;
            this.distance = Math.abs(to - from);
            this.cumulative = cumulative;
        }
    }

    final class Result {
        public final int initialHead;
        public final List<Step> steps;
        public final int totalMovement;
        public final double averageSeek;

        public Result(int initialHead, List<Step> steps) {
            this.initialHead = initialHead;
            this.steps = Collections.unmodifiableList(new ArrayList<>(steps));
            this.totalMovement = steps.isEmpty() ? 0 : steps.get(steps.size() - 1).cumulative;
            this.averageSeek = steps.isEmpty() ? 0 : (double) totalMovement / steps.size();
        }

        public int[] path() {
            int[] p = new int[steps.size() + 1];
            p[0] = initialHead;
            for (int i = 0; i < steps.size(); i++) p[i + 1] = steps.get(i).to;
            return p;
        }
    }

    String getName();

    Result schedule(int[] requests, int head, int diskSize, Direction direction);
}


class SCANScheduler implements DiskScheduler {
    @Override
    public String getName() {
        return "SCAN Disk Scheduling";
    }

    @Override
    public DiskScheduler.Result schedule(
            int[] requests,
            int head,
            int diskSize,
            DiskScheduler.Direction direction) {
        if (diskSize <= 0) {
            throw new IllegalArgumentException("Disk size must be greater than zero.");
        }
        if (head < 0 || head >= diskSize) {
            throw new IllegalArgumentException("Invalid initial head position.");
        }
        if (requests == null || requests.length == 0) {
            throw new IllegalArgumentException("Request queue cannot be empty.");
        }
        if (direction == null) {
            throw new IllegalArgumentException("Direction must be selected.");
        }
        for (int request : requests) {
            if (request < 0 || request >= diskSize) {
                throw new IllegalArgumentException("Invalid cylinder request: " + request);
            }
        }

        boolean up = direction == DiskScheduler.Direction.UP;
        int edge = up ? diskSize - 1 : 0;

        int[] sorted = requests.clone();
        Arrays.sort(sorted);

        List<Integer> ahead = new ArrayList<>();
        List<Integer> behind = new ArrayList<>();
        for (int r : sorted) {
            boolean isAhead = up ? r >= head : r <= head;
            if (isAhead) ahead.add(r);
            else behind.add(r);
        }

        if (up) Collections.reverse(behind);
        else Collections.reverse(ahead);

        List<Integer> targets = new ArrayList<>(ahead);
        int lastAhead = ahead.isEmpty() ? head : ahead.get(ahead.size() - 1);
        if (lastAhead != edge) {
            targets.add(edge);
        }
        targets.addAll(behind);

        List<DiskScheduler.Step> steps = new ArrayList<>();
        int currentHead = head;
        int totalMovement = 0;
        for (int target : targets) {
            totalMovement += Math.abs(target - currentHead);
            steps.add(new DiskScheduler.Step(currentHead, target, totalMovement));
            currentHead = target;
        }

        return new DiskScheduler.Result(head, steps);
    }
}

class ScanPanel extends JPanel {
    private static final int MAX_REQUESTS = 50;
    private static final int DEFAULT_DISK_SIZE = 200;
    private static final String DEFAULT_SEEK_RATE = "4";

    private final DiskScheduler scheduler;
    private Runnable onExit;

    private final JTextField headField = new JTextField(8);
    private final JTextField sizeField = new JTextField(DEFAULT_DISK_SIZE + "", 8);
    private final JTextField rateField = new JTextField(DEFAULT_SEEK_RATE, 8);
    private final JTextField requestField = new JTextField(40);
    private final JComboBox<DiskScheduler.Direction> directionBox =
            new JComboBox<>(DiskScheduler.Direction.values());
    private final JCheckBox askAgainBox = new JCheckBox("Ask \"Input again (Y/N)?\" after each run", false);

    private final DefaultTableModel tableModel = new DefaultTableModel(
            new String[] {"Step", "From", "To", "Head Movement", "Cumulative"}, 0) {
        @Override public boolean isCellEditable(int row, int col) { return false; }
    };
    private final ScanPathGraph graph = new ScanPathGraph();
    private final JTextArea summary = new JTextArea(7, 40);

    ScanPanel(DiskScheduler scheduler) {
        this.scheduler = scheduler;
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        add(buildInputPanel(), BorderLayout.NORTH);
        add(buildOutputPanel(), BorderLayout.CENTER);
        add(buildButtonPanel(), BorderLayout.SOUTH);
        setPreferredSize(new Dimension(980, 660));
    }

    void setOnExit(Runnable onExit) {
        this.onExit = onExit;
    }

    private JPanel buildInputPanel() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBorder(BorderFactory.createTitledBorder(scheduler.getName() + " - Input"));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(3, 6, 3, 6);
        c.anchor = GridBagConstraints.WEST;

        addRow(p, c, 0, "Initial head position:", headField, "Disk size (cylinders):", sizeField);
        addRow(p, c, 1, "Initial direction:", directionBox, "Seek rate (ms/cylinder):", rateField);

        c.gridx = 0; c.gridy = 2; c.gridwidth = 1;
        p.add(new JLabel("Request queue:"), c);
        c.gridx = 1; c.gridwidth = 3; c.fill = GridBagConstraints.HORIZONTAL;
        p.add(requestField, c);

        c.gridx = 1; c.gridy = 3; c.fill = GridBagConstraints.NONE;
        p.add(new JLabel("Separate cylinders with spaces or commas (max " + MAX_REQUESTS
                + "). SCAN sweeps to the disk edge: 0 or (disk size - 1)."), c);
        return p;
    }

    private void addRow(JPanel p, GridBagConstraints c, int row,
                        String l1, java.awt.Component f1, String l2, java.awt.Component f2) {
        c.gridwidth = 1; c.fill = GridBagConstraints.NONE; c.gridy = row;
        c.gridx = 0; p.add(new JLabel(l1), c);
        c.gridx = 1; p.add(f1, c);
        c.gridx = 2; p.add(new JLabel(l2), c);
        c.gridx = 3; p.add(f2, c);
    }

    private JSplitPane buildOutputPanel() {
        JTable table = new JTable(tableModel);
        table.setFillsViewportHeight(true);
        JScrollPane tableScroll = new JScrollPane(table);
        tableScroll.setBorder(BorderFactory.createTitledBorder("Seek sequence and head movement per step"));

        graph.setBorder(BorderFactory.createTitledBorder("Graph of the head's path"));

        summary.setEditable(false);
        summary.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        summary.setLineWrap(true);
        summary.setWrapStyleWord(true);
        JScrollPane summaryScroll = new JScrollPane(summary);
        summaryScroll.setBorder(BorderFactory.createTitledBorder("Summary"));

        JPanel left = new JPanel(new BorderLayout(4, 4));
        left.add(tableScroll, BorderLayout.CENTER);
        left.add(summaryScroll, BorderLayout.SOUTH);

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, left, graph);
        split.setResizeWeight(0.42);
        return split;
    }

    private JPanel buildButtonPanel() {
        JButton compute = new JButton("Compute");
        JButton sample = new JButton("Load Sample Data");
        JButton reset = new JButton("Reset / Clear");
        compute.addActionListener(e -> compute());
        sample.addActionListener(e -> loadSample());
        reset.addActionListener(e -> reset());

        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        p.add(compute);
        p.add(sample);
        p.add(reset);
        p.add(askAgainBox);
        return p;
    }

    private void compute() {
        try {
            int size = parseInt(sizeField, "Disk size");
            int head = parseInt(headField, "Initial head position");
            int[] requests = parseRequests(requestField.getText(), size);
            double rate = parseRate(rateField);
            DiskScheduler.Direction dir = (DiskScheduler.Direction) directionBox.getSelectedItem();

            DiskScheduler.Result r = scheduler.schedule(requests, head, size, dir);
            display(r, requests, rate, size, dir);

            if (askAgainBox.isSelected()) {
                SwingUtilities.invokeLater(this::askInputAgain);
            }
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Input error", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void display(DiskScheduler.Result r, int[] requests, double rate, int size,
                         DiskScheduler.Direction dir) {
        int edge = (dir == DiskScheduler.Direction.UP) ? size - 1 : 0;
        int edgeStep = findEdgeStep(r, requests, edge);

        tableModel.setRowCount(0);
        int i = 1;
        for (DiskScheduler.Step s : r.steps) {
            Object to = (i - 1 == edgeStep) ? s.to + " (edge)" : (Object) s.to;
            tableModel.addRow(new Object[] {i, s.from, to, s.distance, s.cumulative});
            i++;
        }

        StringBuilder seq = new StringBuilder();
        for (int cyl : r.path()) {
            if (seq.length() > 0) seq.append(" -> ");
            seq.append(cyl);
        }
        StringBuilder calc = new StringBuilder();
        for (DiskScheduler.Step s : r.steps) {
            if (calc.length() > 0) calc.append(" + ");
            calc.append("(").append(Math.max(s.from, s.to)).append(" - ")
                .append(Math.min(s.from, s.to)).append(")");
        }

        double avgPerRequest = (double) r.totalMovement / requests.length;

        summary.setText(
                "Seek sequence      : " + seq + "\n"
              + "Edge reached       : " + (edgeStep >= 0 ? edge : edge + " (a request was already there)") + "\n"
              + "Total head movement: " + r.totalMovement + " cylinders\n"
              + "Average seek dist. : " + String.format("%.2f", avgPerRequest) + " cylinders ("
              + r.totalMovement + " / " + requests.length + " requests)\n"
              + "Seek time          : " + formatMs(r.totalMovement * rate) + " ms  ("
              + r.totalMovement + " x " + formatMs(rate) + " ms)\n"
              + "Calculation        : " + calc + " = " + r.totalMovement);
        summary.setCaretPosition(0);

        graph.setPath(r.path(), size, edgeStep >= 0 ? edgeStep + 1 : -1);
    }

    private static int findEdgeStep(DiskScheduler.Result r, int[] requests, int edge) {
        for (int req : requests) {
            if (req == edge) return -1;
        }
        for (int i = 0; i < r.steps.size(); i++) {
            if (r.steps.get(i).to == edge) return i;
        }
        return -1;
    }

    private void askInputAgain() {
        int choice = JOptionPane.showConfirmDialog(this, "Input again (Y/N)?",
                scheduler.getName(), JOptionPane.YES_NO_OPTION);
        if (choice == JOptionPane.YES_OPTION) {
            reset();
        } else if (choice == JOptionPane.NO_OPTION) {
            if (onExit != null) {
                onExit.run();
            } else {
                java.awt.Window w = SwingUtilities.getWindowAncestor(this);
                if (w != null) w.dispose();
            }
        }
    }

    private void loadSample() {
        headField.setText("53");
        sizeField.setText("200");
        rateField.setText(DEFAULT_SEEK_RATE);
        directionBox.setSelectedItem(DiskScheduler.Direction.UP);
        requestField.setText("98 183 37 122 14 124 65 67");
    }

    private void reset() {
        headField.setText("");
        sizeField.setText(String.valueOf(DEFAULT_DISK_SIZE));
        rateField.setText(DEFAULT_SEEK_RATE);
        requestField.setText("");
        directionBox.setSelectedIndex(0);
        tableModel.setRowCount(0);
        summary.setText("");
        graph.setPath(null, DEFAULT_DISK_SIZE, -1);
    }

    private static int parseInt(JTextField field, String name) {
        String t = field.getText().trim();
        if (t.isEmpty()) throw new IllegalArgumentException(name + " is required.");
        try {
            int v = Integer.parseInt(t);
            if (v < 0) throw new IllegalArgumentException(name + " cannot be negative.");
            return v;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(name + " must be a whole number (got \"" + t + "\").");
        }
    }

    private static double parseRate(JTextField field) {
        String t = field.getText().trim();
        if (t.isEmpty()) return 0;
        try {
            double v = Double.parseDouble(t);
            if (v < 0 || Double.isNaN(v) || Double.isInfinite(v))
                throw new IllegalArgumentException("Seek rate must be a non-negative number.");
            return v;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Seek rate must be a number (got \"" + t + "\").");
        }
    }

    private static int[] parseRequests(String text, int diskSize) {
        String t = text.trim();
        if (t.isEmpty()) throw new IllegalArgumentException("Request queue is empty. Enter at least one cylinder.");
        String[] parts = t.split("[,\\s]+");
        if (parts.length > MAX_REQUESTS)
            throw new IllegalArgumentException("Too many requests (" + parts.length + "). Maximum is " + MAX_REQUESTS + ".");
        int[] out = new int[parts.length];
        for (int i = 0; i < parts.length; i++) {
            try {
                out[i] = Integer.parseInt(parts[i]);
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("\"" + parts[i] + "\" is not a valid cylinder number.");
            }
            if (out[i] < 0 || out[i] > diskSize - 1)
                throw new IllegalArgumentException("Request " + out[i]
                        + " is outside the valid range 0 to " + (diskSize - 1) + ".");
        }
        return out;
    }

    private static String formatMs(double v) {
        return (v == Math.rint(v)) ? String.valueOf((long) v) : String.format("%.2f", v);
    }
}

class ScanPathGraph extends JPanel {
    private static final Color LINE = new Color(30, 90, 200);
    private static final Color START = new Color(0, 140, 60);
    private static final Color EDGE = new Color(220, 120, 0);

    private int[] path;
    private int diskSize = 200;
    private int edgeIndex = -1;

    ScanPathGraph() {
        setBackground(Color.WHITE);
        setPreferredSize(new Dimension(520, 420));
    }

    void setPath(int[] path, int diskSize, int edgeIndex) {
        this.path = path;
        this.diskSize = diskSize;
        this.edgeIndex = edgeIndex;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g0) {
        super.paintComponent(g0);
        Graphics2D g = (Graphics2D) g0.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int left = 30, right = 30, top = 50, bottom = 20;
        int plotW = getWidth() - left - right;
        int plotH = getHeight() - top - bottom;
        int max = Math.max(1, diskSize - 1);

        g.setColor(Color.DARK_GRAY);
        if (path == null) {
            g.drawString("The head path appears here after you press Compute.", left, top);
            g.dispose();
            return;
        }

        g.setColor(new Color(215, 215, 215));
        g.drawLine(left, top - 10, left, top + plotH);
        g.drawLine(left + plotW, top - 10, left + plotW, top + plotH);

        g.setColor(Color.DARK_GRAY);
        g.drawLine(left, top - 14, left + plotW, top - 14);
        for (int i = 0; i <= 10; i++) {
            int cyl = (int) Math.round(max * i / 10.0);
            int x = left + (int) Math.round(plotW * (double) cyl / max);
            g.drawLine(x, top - 18, x, top - 10);
            String label = String.valueOf(cyl);
            g.drawString(label, x - g.getFontMetrics().stringWidth(label) / 2, top - 22);
        }

        int n = path.length;
        int[] xs = new int[n];
        int[] ys = new int[n];
        for (int i = 0; i < n; i++) {
            xs[i] = left + (int) Math.round(plotW * (double) path[i] / max);
            ys[i] = top + (n == 1 ? 0 : (int) Math.round(plotH * (double) i / (n - 1)));
        }

        g.setStroke(new BasicStroke(2f));
        g.setColor(LINE);
        for (int i = 0; i < n - 1; i++) g.drawLine(xs[i], ys[i], xs[i + 1], ys[i + 1]);

        g.setStroke(new BasicStroke(1f));
        for (int i = 0; i < n; i++) {
            Color dot = (i == 0) ? START : (i == edgeIndex ? EDGE : LINE);
            g.setColor(dot);
            g.fillOval(xs[i] - 4, ys[i] - 4, 8, 8);

            g.setColor(Color.BLACK);
            String label = String.valueOf(path[i]);
            int labelX = xs[i] + 6;
            if (i == edgeIndex) {
                label += " (edge)";

                int w = g.getFontMetrics().stringWidth(label);
                if (labelX + w > getWidth() - 4) labelX = xs[i] - 6 - w;
            }
            g.drawString(label, labelX, ys[i] - 4);
        }
        g.dispose();
    }
}
