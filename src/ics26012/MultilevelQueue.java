package ics26012;

import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import javax.swing.*;
import javax.swing.event.TableModelEvent;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

/**
 * Multilevel Queue (MLQ)
 * Owner: Leocadio IV R. Belaro
 */
public class MultilevelQueue {
    public interface CpuScheduler {
        List<Slice> schedule(List<Proc> processes);
    }

    public static class Proc {
        public final int pid, arrival, burst, priority, queue;
        int start;
        int end;
        int remaining;
        boolean started;

        public Proc(int pid, int arrival, int burst, int priority, int queue) {
            this.pid = pid; this.arrival = arrival; this.burst = burst;
            this.priority = priority; this.queue = queue;
        }

        public int turnaround() { return end - arrival; }
        public int waiting()    { return turnaround() - burst; }
        public int response()   { return start - arrival; }
    }

    public static class Slice {
        final int pid, queue, start, end;

        Slice(int pid, int queue, int start, int end) {
            this.pid = pid; this.queue = queue; this.start = start; this.end = end;
        }

        boolean idle() { return pid == 0; }
    }

    public enum Algo {
        FCFS("FCFS"), SJF("SJF"), PRIORITY("Priority"), ROUND_ROBIN("Round Robin");

        private final String label;

        Algo(String label) { this.label = label; }

        @Override public String toString() { return label; }
    }

    public static double[] summarize(List<Proc> procs, List<Slice> slices) {
        double completion = 0, turnaround = 0, waiting = 0, response = 0, busy = 0;
        for (Proc p : procs) {
            completion += p.end; turnaround += p.turnaround(); waiting += p.waiting(); response += p.response();
            busy += p.burst;
        }
        int n = procs.size(), total = slices.get(slices.size() - 1).end;
        return new double[] {completion / n, turnaround / n, waiting / n, response / n,
                100.0 * busy / total,
                (double) n / total};
    }

    public static class Scheduler implements CpuScheduler {
        private final List<Algo> algos;
        private final List<Integer> quanta;
        private final boolean preemptive;
        private List<Deque<Proc>> lines;
        private List<Proc> notJoined;

        public Scheduler(List<Algo> algos, List<Integer> quanta, boolean preemptive) {
            this.algos = algos;
            this.quanta = quanta;
            this.preemptive = preemptive;
        }

        @Override
        public List<Slice> schedule(List<Proc> processes) {
            List<Proc> pending = new ArrayList<>(processes);
            List<Slice> slices = new ArrayList<>();
            lines = new ArrayList<>();
            for (int i = 0; i < algos.size(); i++) lines.add(new ArrayDeque<>());
            notJoined = new ArrayList<>();
            for (Proc p : pending) {
                p.remaining = p.burst;
                p.started = false;
                if (isRoundRobin(p.queue)) notJoined.add(p);
            }
            notJoined.sort((a, b) -> a.arrival != b.arrival ? Integer.compare(a.arrival, b.arrival) : Integer.compare(a.pid, b.pid));

            int time = 0;
            while (!pending.isEmpty()) {
                joinLines(time);
                Proc p = pick(pending, time);

                if (p == null) {
                    int next = Integer.MAX_VALUE;
                    for (Proc x : pending) next = Math.min(next, x.arrival);
                    addSlice(slices, new Slice(0, 0, time, next));
                    time = next;
                    continue;
                }

                boolean roundRobin = isRoundRobin(p.queue);
                int run = roundRobin ? Math.min(quanta.get(p.queue - 1), p.remaining) : p.remaining;
                boolean stopped = false;
                if (preemptive) {
                    int limit = nextHigherArrival(pending, p.queue, time);
                    if (limit - time < run) {
                        run = limit - time;
                        stopped = true;
                    }
                }
                if (!p.started) {
                    p.start = time;
                    p.started = true;
                }
                addSlice(slices, new Slice(p.pid, p.queue, time, time + run));
                time += run;
                p.remaining -= run;

                if (roundRobin && stopped) {
                    joinLines(time);
                } else if (roundRobin) {
                    lines.get(p.queue - 1).pollFirst();
                    joinLines(time);
                    if (p.remaining > 0) lines.get(p.queue - 1).addLast(p);
                }
                if (p.remaining == 0) {
                    p.end = time;
                    pending.remove(p);
                }
            }
            return slices;
        }

        private boolean isRoundRobin(int queue) { return algos.get(queue - 1) == Algo.ROUND_ROBIN; }

        private void joinLines(int time) {
            while (!notJoined.isEmpty() && notJoined.get(0).arrival <= time) {
                Proc p = notJoined.remove(0);
                lines.get(p.queue - 1).addLast(p);
            }
        }

        private int nextHigherArrival(List<Proc> pending, int queue, int time) {
            int next = Integer.MAX_VALUE;
            for (Proc x : pending) {
                if (x.queue < queue && x.arrival > time) next = Math.min(next, x.arrival);
            }
            return next;
        }

        private Proc pick(List<Proc> pending, int time) {
            for (int q = 1; q <= algos.size(); q++) {
                if (isRoundRobin(q)) {
                    Proc head = lines.get(q - 1).peekFirst();
                    if (head != null) return head;
                    continue;
                }
                for (Proc p : pending) {
                    if (p.queue == q && p.started && p.arrival <= time) return p;
                }
                Proc best = null;
                for (Proc p : pending) {
                    if (p.queue == q && p.arrival <= time && (best == null || better(p, best, algos.get(q - 1)))) best = p;
                }
                if (best != null) return best;
            }
            return null;
        }

        private boolean better(Proc p, Proc b, Algo a) {
            int result = 0;
            if (a == Algo.SJF) result = Integer.compare(p.burst, b.burst);
            if (a == Algo.PRIORITY) result = Integer.compare(p.priority, b.priority);
            if (result == 0) result = Integer.compare(p.arrival, b.arrival);
            if (result == 0) result = Integer.compare(p.pid, b.pid);
            return result < 0;
        }

        private void addSlice(List<Slice> slices, Slice s) {
            if (!slices.isEmpty() && !s.idle()) {
                Slice last = slices.get(slices.size() - 1);
                if (last.pid == s.pid && last.end == s.start) {
                    slices.set(slices.size() - 1, new Slice(s.pid, s.queue, last.start, s.end));
                    return;
                }
            }
            slices.add(s);
        }
    }

    public static class GanttPanel extends JPanel {
        private static final int UNIT = 30, MARGIN = 20, TOP = 15, HEIGHT = 44;
        private List<Slice> slices = new ArrayList<>();

        public GanttPanel() { setBackground(Color.WHITE); }

        public void setSlices(List<Slice> newSlices) {
            slices = newSlices;
            int total = slices.isEmpty() ? 0 : slices.get(slices.size() - 1).end;
            setPreferredSize(new Dimension(2 * MARGIN + total * UNIT, 90));
            revalidate();
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            FontMetrics fm = g.getFontMetrics();
            for (Slice s : slices) {
                int x = MARGIN + s.start * UNIT, w = (s.end - s.start) * UNIT;
                g.setColor(s.idle() ? Color.LIGHT_GRAY : Color.getHSBColor((s.pid * 0.618034f) % 1f, 0.35f, 0.95f));
                g.fillRect(x, TOP, w, HEIGHT);
                g.setColor(Color.BLACK);
                g.drawRect(x, TOP, w, HEIGHT);
                String name = s.idle() ? "Idle" : "P" + s.pid;
                g.drawString(name, x + (w - fm.stringWidth(name)) / 2, TOP + 20);
                if (!s.idle()) g.drawString("Q" + s.queue, x + (w - fm.stringWidth("Q" + s.queue)) / 2, TOP + 36);
                drawTime(g, fm, s.start);
            }
            if (!slices.isEmpty()) drawTime(g, fm, slices.get(slices.size() - 1).end);
        }

        private void drawTime(Graphics g, FontMetrics fm, int time) {
            String text = String.valueOf(time);
            g.drawString(text, MARGIN + time * UNIT - fm.stringWidth(text) / 2, TOP + HEIGHT + 16);
        }
    }

    public static class MlqPanel extends JPanel {
        private static final int MAX_PROCS = 10, MAX_VALUE = 9999;

        private static final int PID = 0, QUEUE = 1, ARRIVAL = 2, BURST = 3, PRIORITY = 4,
                COMPLETION = 5, TURNAROUND = 6, WAITING = 7, RESPONSE = 8;
        private static final String[] COLUMNS = {"Process ID", "Queue", "Arrival Time", "Burst Time", "Priority",
                "Completion Time", "Turn Around Time", "Waiting Time", "Response Time"};
        private static final String[] LABELS = {"Avg. Completion Time", "Avg. Turn Around Time", "Avg. Waiting Time",
                "Avg. Response Time", "CPU Utilization", "Throughput"};
        private static final String[] UNITS = {" ms", " ms", " ms", " ms", " %", " processes/ms"};

        private final JSpinner procCount = new JSpinner(new SpinnerNumberModel(3, 1, MAX_PROCS, 1));
        private final JSpinner queueCount = new JSpinner(new SpinnerNumberModel(2, 2, 3, 1));
        private final JCheckBox preemptBox = new JCheckBox("Higher queue preempts a lower queue when a process arrives", true);
        private final List<JPanel> queueRows = new ArrayList<>();
        private final List<JComboBox<Algo>> algoBoxes = new ArrayList<>();
        private final List<JLabel> quantumLabels = new ArrayList<>();
        private final List<JTextField> quantumFields = new ArrayList<>();

        private final DefaultTableModel model = new DefaultTableModel(COLUMNS, 0) {
            @Override public boolean isCellEditable(int row, int col) {
                return col == PID || col == QUEUE || col == ARRIVAL || col == BURST || (col == PRIORITY && usesPriority(row));
            }

            @Override public void setValueAt(Object value, int row, int col) {
                if ((col == PID || col == QUEUE) && value != null) {
                    String t = value.toString().trim().replaceFirst("^[PpQq]", "");
                    if (t.matches("[0-9]{1,9}")) value = (col == PID ? "P" : "Q") + Integer.parseInt(t);
                }
                super.setValueAt(value, row, col);
            }
        };
        private final JTable table = new JTable(model);
        private final GanttPanel gantt = new GanttPanel();
        private final JLabel[] summary = new JLabel[LABELS.length];
        private boolean rebuilding;
        private boolean updating;
        private int nextSample;
        private final JLabel sampleLabel = new JLabel(" ");

        public MlqPanel(Runnable backToMenu) {
            setLayout(new BorderLayout());

            JButton back = new JButton("\u2190 Back to Main Menu");
            back.addActionListener(e -> backToMenu.run());
            JLabel title = new JLabel("CPU Scheduling \u2013 Multilevel Queue (MLQ)", SwingConstants.CENTER);
            title.setFont(title.getFont().deriveFont(Font.BOLD, 18f));
            JPanel header = new JPanel(new BorderLayout(12, 0));
            header.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
            header.add(back, BorderLayout.WEST);
            header.add(title, BorderLayout.CENTER);

            JPanel config = new JPanel();
            config.setLayout(new BoxLayout(config, BoxLayout.Y_AXIS));
            JPanel counts = leftRow();
            counts.add(new JLabel("Number of processes [1-" + MAX_PROCS + "]:"));
            counts.add(procCount);
            counts.add(new JLabel("     Number of queues [2-3]:"));
            counts.add(queueCount);
            config.add(counts);
            JPanel preemptRow = leftRow();
            preemptRow.add(preemptBox);
            config.add(preemptRow);
            for (int i = 0; i < 3; i++) {
                JComboBox<Algo> box = new JComboBox<>(Algo.values());
                JLabel quantumLabel = new JLabel("     Time quantum (ms):");
                JTextField quantum = new JTextField(4);
                JPanel row = leftRow();
                row.add(new JLabel("Queue " + (i + 1) + (i == 0 ? " (highest priority)" : "") + ":"));
                row.add(box);
                row.add(quantumLabel);
                row.add(quantum);
                queueRows.add(row);
                algoBoxes.add(box);
                quantumLabels.add(quantumLabel);
                quantumFields.add(quantum);
                config.add(row);
            }
            algoBoxes.get(0).setSelectedItem(Algo.ROUND_ROBIN);
            algoBoxes.get(1).setSelectedItem(Algo.SJF);

            table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
                @Override
                public Component getTableCellRendererComponent(JTable t, Object value, boolean selected, boolean focus, int row, int col) {
                    super.getTableCellRendererComponent(t, value, false, false, row, col);
                    setHorizontalAlignment(SwingConstants.CENTER);
                    boolean grey = col >= COMPLETION || (col == PRIORITY && !t.isCellEditable(row, col));
                    if (col == PRIORITY && grey) setText("-");
                    setBackground(grey ? new Color(235, 235, 235) : Color.WHITE);
                    return this;
                }
            });
            table.getTableHeader().setReorderingAllowed(false);
            table.putClientProperty("terminateEditOnFocusLost", Boolean.TRUE);
            JButton run = new JButton("Run Simulation"), sample = new JButton("Load Sample Data"),
                    reset = new JButton("Reset / Clear");
            run.addActionListener(e -> runSimulation());
            sample.addActionListener(e -> loadSample());
            reset.addActionListener(e -> resetAll());
            JPanel buttons = leftRow();
            buttons.add(run);
            buttons.add(sample);
            buttons.add(reset);
            buttons.add(sampleLabel);

            JPanel summaryGrid = new JPanel(new GridLayout(2, 3, 12, 6));
            for (int i = 0; i < summary.length; i++) {
                summary[i] = new JLabel();
                summaryGrid.add(summary[i]);
            }

            JScrollPane ganttScroll = new JScrollPane(gantt);
            ganttScroll.setPreferredSize(new Dimension(640, 130));

            JPanel body = new JPanel();
            body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
            body.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
            body.add(section("1. Configuration", config));
            body.add(section("2. Processes (double-click a white cell to type; grey cells are filled in by the simulation)", new JScrollPane(table)));
            body.add(buttons);
            body.add(section("3. Averages", summaryGrid));
            body.add(section("4. Gantt Chart", ganttScroll));
            JPanel wrapper = new JPanel(new BorderLayout());
            wrapper.add(body, BorderLayout.NORTH);
            add(header, BorderLayout.NORTH);
            add(new JScrollPane(wrapper), BorderLayout.CENTER);

            preemptBox.addActionListener(e -> clearResults());
            procCount.addChangeListener(e -> resizeRows());
            queueCount.addChangeListener(e -> refreshQueues());
            for (JComboBox<Algo> box : algoBoxes) {
                box.addActionListener(e -> {
                    if (rebuilding) return;
                    updateQuantumFields();
                    table.repaint();
                    clearResults();
                });
            }
            for (JTextField field : quantumFields) {
                field.addKeyListener(new KeyAdapter() {
                    @Override public void keyReleased(KeyEvent e) { clearResults(); }
                });
            }
            model.addTableModelListener(e -> {
                if (!updating && e.getType() == TableModelEvent.UPDATE && e.getColumn() <= PRIORITY) clearResults();
            });

            refreshQueues();
            resizeRows();
            clearResults();
        }

        private int queues() { return (Integer) queueCount.getValue(); }

        private int cellInt(int row, int col) {
            try {
                return Integer.parseInt(String.valueOf(model.getValueAt(row, col)).trim().replaceFirst("^[PpQq]", ""));
            } catch (NumberFormatException ex) {
                return 0;
            }
        }

        private boolean usesPriority(int row) {
            int q = cellInt(row, QUEUE);
            return q >= 1 && q <= queues() && algoBoxes.get(q - 1).getSelectedItem() == Algo.PRIORITY;
        }

        private int nextFreePid() {
            Set<Integer> used = new HashSet<>();
            for (int r = 0; r < model.getRowCount(); r++) {
                if (model.getValueAt(r, PID) != null) used.add(cellInt(r, PID));
            }
            int pid = 1;
            while (used.contains(pid)) pid++;
            return pid;
        }

        private List<Proc> readInput() {
            List<Proc> list = new ArrayList<>();
            Set<Integer> usedPids = new HashSet<>();
            for (int r = 0; r < model.getRowCount(); r++) {
                int pid = number(r, PID, "Process ID", 1, MAX_VALUE);
                if (!usedPids.add(pid)) {
                    throw new IllegalArgumentException("Row " + (r + 1) + ": Process ID P" + pid
                            + " is already used by another row. Every Process ID must be different.");
                }
                int queue = number(r, QUEUE, "Queue", 1, queues());
                int arrival = number(r, ARRIVAL, "Arrival time", 0, MAX_VALUE);
                int burst = number(r, BURST, "Burst time", 1, MAX_VALUE);
                int priority = usesPriority(r) ? number(r, PRIORITY, "Priority", 0, MAX_VALUE) : 0;
                list.add(new Proc(pid, arrival, burst, priority, queue));
            }
            return list;
        }

        private int number(int row, int col, String field, int min, int max) {
            String text = String.valueOf(model.getValueAt(row, col)).trim();
            String digits = (col == PID || col == QUEUE) ? text.replaceFirst("^[PpQq]", "") : text;
            int pid = cellInt(row, PID);
            String who = (pid > 0 ? "P" + pid : "Row " + (row + 1)) + ": " + field;
            if (digits.isEmpty() || text.equals("null")) throw new IllegalArgumentException(who + " is empty. Please enter a whole number.");
            int value;
            try {
                value = Integer.parseInt(digits);
            } catch (NumberFormatException ex) {
                throw new IllegalArgumentException(who + " \"" + text + "\" is not a whole number.");
            }
            if (value < min || value > max) throw new IllegalArgumentException(who + " must be between " + min + " and " + max + ".");
            return value;
        }

        private List<Integer> readQuanta() {
            List<Integer> list = new ArrayList<>();
            for (int i = 0; i < queues(); i++) {
                if (algoBoxes.get(i).getSelectedItem() != Algo.ROUND_ROBIN) {
                    list.add(0);
                    continue;
                }
                String who = "Queue " + (i + 1) + " (Round Robin): Time quantum";
                String text = quantumFields.get(i).getText().trim();
                if (text.isEmpty()) throw new IllegalArgumentException(who + " is empty. Please enter a whole number.");
                int value;
                try {
                    value = Integer.parseInt(text);
                } catch (NumberFormatException ex) {
                    throw new IllegalArgumentException(who + " \"" + text + "\" is not a whole number.");
                }
                if (value < 1 || value > MAX_VALUE) throw new IllegalArgumentException(who + " must be between 1 and " + MAX_VALUE + ".");
                list.add(value);
            }
            return list;
        }

        private void runSimulation() {
            if (table.isEditing()) table.getCellEditor().stopCellEditing();
            List<Proc> procs;
            List<Integer> quanta;
            try {
                quanta = readQuanta();
                procs = readInput();
            } catch (IllegalArgumentException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Invalid input", JOptionPane.WARNING_MESSAGE);
                return;
            }
            List<Algo> algos = new ArrayList<>();
            for (int i = 0; i < queues(); i++) algos.add((Algo) algoBoxes.get(i).getSelectedItem());
            List<Slice> slices = new Scheduler(algos, quanta, preemptBox.isSelected()).schedule(procs);

            updating = true;
            for (int row = 0; row < procs.size(); row++) {
                Proc p = procs.get(row);
                model.setValueAt(p.end, row, COMPLETION);
                model.setValueAt(p.turnaround(), row, TURNAROUND);
                model.setValueAt(p.waiting(), row, WAITING);
                model.setValueAt(p.response(), row, RESPONSE);
            }
            updating = false;
            double[] values = MultilevelQueue.summarize(procs, slices);
            for (int i = 0; i < summary.length; i++) {
                summary[i].setText(LABELS[i] + ": " + String.format(Locale.US, "%.2f", values[i]) + UNITS[i]);
            }
            gantt.setSlices(slices);
        }

        private void resetAll() {
            queueCount.setValue(2);
            preemptBox.setSelected(true);
            algoBoxes.get(0).setSelectedItem(Algo.ROUND_ROBIN);
            algoBoxes.get(1).setSelectedItem(Algo.SJF);
            algoBoxes.get(2).setSelectedItem(Algo.FCFS);
            for (JTextField f : quantumFields) f.setText("");
            nextSample = 0;
            sampleLabel.setText(" ");
            procCount.setValue(3);
            for (int r = 0; r < model.getRowCount(); r++) {
                model.setValueAt("P" + (r + 1), r, PID);
                for (int c = QUEUE; c <= PRIORITY; c++) model.setValueAt(c == QUEUE ? "Q1" : "", r, c);
            }
            clearResults();
        }

        private static final class Sample {
            final String title;
            final Algo[] algos;
            final int[] quanta;
            final boolean preemptive;
            final int[][] rows;

            Sample(String title, Algo[] algos, int[] quanta, boolean preemptive, int[][] rows) {
                this.title = title; this.algos = algos; this.quanta = quanta;
                this.preemptive = preemptive; this.rows = rows;
            }
        }

        private static final Sample[] SAMPLES = {
                new Sample("3 queues - Round Robin (q=2), Round Robin (q=4), FCFS",
                        new Algo[] {Algo.ROUND_ROBIN, Algo.ROUND_ROBIN, Algo.FCFS},
                        new int[] {2, 4, 0}, true,
                        new int[][] {
                                {1, 0, 5, -1},
                                {2, 1, 8, -1},
                                {3, 2, 4, -1},
                                {1, 3, 3, -1},
                                {2, 5, 6, -1},
                                {3, 6, 2, -1}}),
                new Sample("2 queues - Round Robin (q=3), SJF, with CPU idle time",
                        new Algo[] {Algo.ROUND_ROBIN, Algo.SJF},
                        new int[] {3, 0}, true,
                        new int[][] {
                                {1, 0, 7, -1},
                                {1, 2, 4, -1},
                                {2, 1, 6, -1},
                                {2, 4, 3, -1},
                                {2, 22, 4, -1},
                                {1, 23, 2, -1}}),
                new Sample("2 queues - Priority, FCFS, higher queue does not preempt",
                        new Algo[] {Algo.PRIORITY, Algo.FCFS},
                        new int[] {0, 0}, false,
                        new int[][] {
                                {1, 0, 6, 3},
                                {2, 1, 4, -1},
                                {1, 2, 3, 1},
                                {2, 3, 2, -1},
                                {1, 4, 5, 1}}),
                new Sample("3 queues - Round Robin (q=2), Priority, SJF (practice problem)",
                        new Algo[] {Algo.ROUND_ROBIN, Algo.PRIORITY, Algo.SJF},
                        new int[] {2, 0, 0}, true,
                        new int[][] {
                                {2, 0, 5, 1},
                                {1, 1, 4, -1},
                                {3, 2, 2, -1},
                                {2, 3, 3, 2},
                                {1, 4, 1, -1},
                                {3, 5, 6, -1}})
        };

        private void loadSample() {
            if (table.isEditing()) table.getCellEditor().stopCellEditing();
            Sample s = SAMPLES[nextSample];

            queueCount.setValue(s.algos.length);
            for (int i = 0; i < 3; i++) {
                boolean used = i < s.algos.length;
                algoBoxes.get(i).setSelectedItem(used ? s.algos[i] : Algo.FCFS);
                quantumFields.get(i).setText(used && s.quanta[i] > 0 ? String.valueOf(s.quanta[i]) : "");
            }
            preemptBox.setSelected(s.preemptive);
            procCount.setValue(s.rows.length);
            updateQuantumFields();

            updating = true;
            for (int r = 0; r < s.rows.length; r++) {
                int[] row = s.rows[r];
                model.setValueAt("P" + (r + 1), r, PID);
                model.setValueAt("Q" + row[0], r, QUEUE);
                model.setValueAt(row[1], r, ARRIVAL);
                model.setValueAt(row[2], r, BURST);
                model.setValueAt(row[3] >= 0 ? String.valueOf(row[3]) : "", r, PRIORITY);
            }
            updating = false;

            clearResults();
            table.repaint();
            sampleLabel.setText("     Sample " + (nextSample + 1) + " of " + SAMPLES.length + ": " + s.title);
            nextSample = (nextSample + 1) % SAMPLES.length;
        }

        private void clearResults() {
            boolean before = updating;
            updating = true;
            for (int r = 0; r < model.getRowCount(); r++) {
                for (int c = COMPLETION; c <= RESPONSE; c++) model.setValueAt("", r, c);
            }
            updating = before;
            gantt.setSlices(new ArrayList<>());
            for (int i = 0; i < summary.length; i++) summary[i].setText(LABELS[i] + ": -");
        }

        private void refreshQueues() {
            rebuilding = true;
            int k = queues();
            for (int i = 0; i < 3; i++) {
                queueRows.get(i).setVisible(i < k);
            }
            rebuilding = false;
            updateQuantumFields();
            table.repaint();
            clearResults();
        }

        private void updateQuantumFields() {
            for (int i = 0; i < 3; i++) {
                boolean roundRobin = i < queues() && algoBoxes.get(i).getSelectedItem() == Algo.ROUND_ROBIN;
                quantumLabels.get(i).setVisible(roundRobin);
                quantumFields.get(i).setVisible(roundRobin);
            }
            revalidate();
            repaint();
        }

        private void resizeRows() {
            int n = (Integer) procCount.getValue(), old = model.getRowCount();
            model.setRowCount(n);
            for (int i = old; i < n; i++) {
                model.setValueAt("P" + nextFreePid(), i, PID);
                model.setValueAt("Q1", i, QUEUE);
                for (int c = ARRIVAL; c <= RESPONSE; c++) model.setValueAt("", i, c);
            }
            table.setPreferredScrollableViewportSize(new Dimension(900, table.getRowHeight() * n));
            revalidate();
            clearResults();
        }

        private static JPanel leftRow() {
            JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT));
            row.setAlignmentX(Component.LEFT_ALIGNMENT);
            return row;
        }

        private static JPanel section(String title, JComponent content) {
            JPanel panel = new JPanel(new BorderLayout());
            panel.setBorder(BorderFactory.createTitledBorder(title));
            panel.add(content);
            panel.setAlignmentX(Component.LEFT_ALIGNMENT);
            return panel;
        }
    }

    public static class Module implements MainDashboard.SchedulerModule {
        @Override public String getName() { return "Multilevel Queue (MLQ)"; }
        @Override public Category getCategory() { return Category.CPU; }
        @Override public JPanel createPanel(Runnable backToMenu) { return new MlqPanel(backToMenu); }
    }
}