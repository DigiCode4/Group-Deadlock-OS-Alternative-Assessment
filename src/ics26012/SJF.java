package ics26012;


/*
 * Budomo, Marquin Angelo N.
 * 3 - ITh
 * Shortest Job First (SJF)
 */

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class SJF extends JPanel {

    static class Proc {
        int id, at, bt, ct, tat, wt;
        boolean done;
        Proc(int id, int at, int bt) { this.id = id; this.at = at; this.bt = bt; }
    }

    static class Seg {
        int pid, start, end; // pid = -1 means idle
        Seg(int pid, int start, int end) { this.pid = pid; this.start = start; this.end = end; }
    }

    private static final int MAX_PROCS = 10;
    private final JSpinner countSpinner = new JSpinner(new SpinnerNumberModel(3, 1, MAX_PROCS, 1));
    private final DefaultTableModel inputModel = new DefaultTableModel(
            new Object[]{"Process", "Arrival Time", "Burst Time"}, 0) {
        public boolean isCellEditable(int r, int c) { return c > 0; }
    };

    private final DefaultTableModel resultModel = new DefaultTableModel(
            new Object[]{"Process", "Completion", "Turnaround", "Waiting", "Response"}, 0) {
        public boolean isCellEditable(int r, int c) { return false; }
    };

    private final JTable inputTable = new JTable(inputModel);
    private final JTable resultTable = new JTable(resultModel);
    private final JLabel averages = new JLabel(" ");
    private final JLabel summary = new JLabel(" ");
    private final GanttPanel gantt = new GanttPanel();
    private final JLabel sampleLabel = new JLabel(" ");
    private int nextSample = 0;


    private static final int[][][] SAMPLES = {
            {{0, 5}, {1, 8}, {2, 4}, {3, 3}, {5, 6}, {6, 2}},
            {{0, 7}, {2, 4}, {1, 6}, {4, 3}, {22, 4}, {23, 2}},
            {{0, 6}, {1, 4}, {2, 3}, {3, 2}, {4, 5}},
            {{0, 5}, {1, 4}, {2, 2}, {3, 3}, {4, 1}, {5, 6}}
    };

    public SJF(Runnable backToMenu) {
        setLayout(new BorderLayout());

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton reset = new JButton("Reset / Clear");
        JButton compute = new JButton("Compute");
        JButton sample = new JButton("Load Sample Data");
        JButton back = new JButton("\u2190 Back to Main Menu");
        back.addActionListener(e -> backToMenu.run());
        top.add(back);
        top.add(new JLabel("Number of processes [1-" + MAX_PROCS + "]:"));
        top.add(countSpinner);
        top.add(compute);
        top.add(sample);
        top.add(reset);
        top.add(sampleLabel);

        JPanel tables = new JPanel(new GridLayout(1, 2));
        tables.add(new JScrollPane(inputTable));
        tables.add(new JScrollPane(resultTable));

        JPanel bottom = new JPanel(new BorderLayout());
        JPanel stats = new JPanel(new GridLayout(2, 1));
        stats.add(averages);
        stats.add(summary);
        bottom.add(stats, BorderLayout.NORTH);

        JScrollPane ganttScroll = new JScrollPane(gantt);
        ganttScroll.setPreferredSize(new Dimension(100, 130));
        bottom.add(ganttScroll, BorderLayout.CENTER);

        add(top, BorderLayout.NORTH);
        add(tables, BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);

        countSpinner.addChangeListener(e -> resizeRows());
        sample.addActionListener(e -> loadSample());
        reset.addActionListener(e -> resetAll());
        compute.addActionListener(e -> compute());

        resizeRows();
    }


    private void resizeRows() {
        if (inputTable.isEditing()) inputTable.getCellEditor().stopCellEditing();
        int n = (Integer) countSpinner.getValue();
        while (inputModel.getRowCount() > n) inputModel.removeRow(inputModel.getRowCount() - 1);
        for (int i = inputModel.getRowCount() + 1; i <= n; i++) inputModel.addRow(new Object[]{"P" + i, "", ""});
        clearResults();
    }

    private void clearResults() {
        resultModel.setRowCount(0);
        averages.setText(" ");
        summary.setText(" ");
        gantt.setSegments(new ArrayList<>());
    }

    private void resetAll() {
        if (inputTable.isEditing()) inputTable.getCellEditor().stopCellEditing();
        countSpinner.setValue(3);
        for (int r = 0; r < inputModel.getRowCount(); r++) {
            inputModel.setValueAt("", r, 1);
            inputModel.setValueAt("", r, 2);
        }
        nextSample = 0;
        sampleLabel.setText(" ");
        clearResults();
    }

    private void loadSample() {
        if (inputTable.isEditing()) inputTable.getCellEditor().stopCellEditing();
        int[][] data = SAMPLES[nextSample];
        countSpinner.setValue(data.length);
        for (int i = 0; i < data.length; i++) {
            inputModel.setValueAt(data[i][0], i, 1);
            inputModel.setValueAt(data[i][1], i, 2);
        }
        clearResults();
        sampleLabel.setText("Sample " + (nextSample + 1) + " of " + SAMPLES.length);
        nextSample = (nextSample + 1) % SAMPLES.length;
    }

    private void compute() {
        if (inputTable.isEditing()) inputTable.getCellEditor().stopCellEditing();

        List<Proc> process = new ArrayList<>();
        for (int i = 0; i < inputModel.getRowCount(); i++) {
            try {
                int at = Integer.parseInt(String.valueOf(inputModel.getValueAt(i, 1)).trim());
                int bt = Integer.parseInt(String.valueOf(inputModel.getValueAt(i, 2)).trim());
                if (at < 0 || bt < 1) {
                    error("P" + (i + 1) + ": arrival must be >= 0 and burst must be >= 1.");
                    return;
                }
                process.add(new Proc(i + 1, at, bt));
            } catch (NumberFormatException ex) {
                error("P" + (i + 1) + ": enter whole numbers for arrival and burst time.");
                return;
            }
        }

        List<Seg> timeline = simulate(process);

        resultModel.setRowCount(0);
        double ct = 0, tat = 0, wt = 0;
        int n = process.size(), busy = 0, total = timeline.get(timeline.size() - 1).end;
        for (Proc p : process) {
            resultModel.addRow(new Object[]{"P" + p.id, p.ct, p.tat, p.wt, p.wt}); // non-preemptive: RT = WT
            ct += p.ct; tat += p.tat; wt += p.wt; busy += p.bt;
        }
        averages.setText(String.format("Avg Completion: %.2fms   Avg Turnaround: %.2fms   Avg Waiting: %.2fms   Avg Response: %.2fms",
                ct / n, tat / n, wt / n, wt / n));
        summary.setText(String.format("CPU Utilization: %.2f%%   Throughput: %.2f processes/ms   Total Idle Time: %dms",
                busy * 100.0 / total, (double) n / total, total - busy));
        gantt.setSegments(timeline);
    }

    private List<Seg> simulate(List<Proc> process) {
        List<Seg> timeline = new ArrayList<>();
        int time = 0, done = 0;
        while (done < process.size()) {
            Proc cur = null;
            int nextAt = Integer.MAX_VALUE;
            for (Proc p : process) {
                if (p.done) continue;
                if (p.at > time) { nextAt = Math.min(nextAt, p.at); continue; }
                if (cur == null || p.bt < cur.bt || (p.bt == cur.bt && p.at < cur.at)) cur = p;
            }
            if (cur == null) {
                timeline.add(new Seg(-1, time, nextAt));
                time = nextAt;
                continue;
            }
            timeline.add(new Seg(cur.id, time, time + cur.bt));
            time += cur.bt;
            cur.ct = time;
            cur.tat = cur.ct - cur.at;
            cur.wt = cur.tat - cur.bt;
            cur.done = true;
            done++;
        }
        return timeline;
    }

    private void error(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Invalid Input", JOptionPane.ERROR_MESSAGE);
    }

    static class GanttPanel extends JPanel {
        private static final int UNIT = 38, LEFT = 20, TOP = 15, BAR_H = 50;
        private List<Seg> segs = new ArrayList<>();

        void setSegments(List<Seg> s) {
            segs = s;
            int end = s.isEmpty() ? 0 : s.get(s.size() - 1).end;
            setPreferredSize(new Dimension(LEFT * 2 + end * UNIT, 90));
            revalidate();
            repaint();
        }

        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            FontMetrics fm = g.getFontMetrics();
            for (Seg s : segs) {
                int x = LEFT + s.start * UNIT, w = (s.end - s.start) * UNIT;
                g.setColor(s.pid == -1 ? Color.LIGHT_GRAY
                        : Color.getHSBColor((s.pid * 0.17f) % 1f, 0.45f, 0.95f));
                g.fillRect(x, TOP, w, BAR_H);
                g.setColor(Color.BLACK);
                g.drawRect(x, TOP, w, BAR_H);
                String label = s.pid == -1 ? "Idle" : "P" + s.pid;
                if (fm.stringWidth(label) < w)
                    g.drawString(label, x + (w - fm.stringWidth(label)) / 2, TOP + BAR_H / 2 + 5);
                String t = String.valueOf(s.start);
                g.drawString(t, x - fm.stringWidth(t) / 2, TOP + BAR_H + 16);
            }
            if (!segs.isEmpty()) {
                int end = segs.get(segs.size() - 1).end;
                String t = String.valueOf(end);
                g.drawString(t, LEFT + end * UNIT - fm.stringWidth(t) / 2, TOP + BAR_H + 16);
            }
        }
    }

    public static class Module implements MainDashboard.SchedulerModule {
        @Override public String getName() { return "Shortest Job First (SJF)"; }
        @Override public Category getCategory() { return Category.CPU; }
        @Override public JPanel createPanel(Runnable backToMenu) { return new SJF(backToMenu); }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("SJF");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setContentPane(new SJF(() -> { }));
            frame.setSize(850, 500);
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }
}