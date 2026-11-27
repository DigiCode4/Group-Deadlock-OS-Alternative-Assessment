package ics26012;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

public class MainDashboard extends JFrame {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new MainDashboard().setVisible(true));
    }

    private static final String MENU_CARD = "menu";

    private final CardLayout cards = new CardLayout();
    private final JPanel root = new JPanel(cards);

    private final List<SchedulerModule> modules = new ArrayList<>();

    private final Map<SchedulerModule, String> openedCards = new HashMap<>();

    public MainDashboard() {
        super("CPU and Disk Scheduling Simulator");
        registerModules();

        root.add(buildMenuPanel(), MENU_CARD);
        setContentPane(root);

        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                confirmExit();
            }
        });
        setMinimumSize(new Dimension(820, 600));
        setSize(1000, 760);
        setLocationRelativeTo(null);
    }

    private void registerModules() {
        modules.add(new MultilevelQueue.Module());
        modules.add(new SJF.Module());
        modules.add(new LookModule.Module());
        modules.add(new ScanApp.Module());
    }

    private JPanel buildMenuPanel() {
        JPanel menu = new JPanel(new BorderLayout(0, 16));
        menu.setBorder(BorderFactory.createEmptyBorder(24, 32, 24, 32));

        JLabel title = new JLabel("CPU and Disk Scheduling Simulator", SwingConstants.CENTER);
        title.setFont(title.getFont().deriveFont(Font.BOLD, 28f));
        JLabel subtitle = new JLabel("Main Menu \u2013 " + AboutDialog.COURSE, SwingConstants.CENTER);
        subtitle.setFont(subtitle.getFont().deriveFont(Font.PLAIN, 15f));
        JPanel heading = new JPanel(new GridLayout(2, 1, 0, 4));
        heading.add(title);
        heading.add(subtitle);

        JPanel groups = new JPanel(new GridLayout(1, 2, 24, 0));
        for (SchedulerModule.Category category : SchedulerModule.Category.values()) {
            groups.add(buildGroupPanel(category));
        }

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.CENTER, 16, 0));
        JButton about = bigButton("About");
        JButton exit = bigButton("Exit");
        about.addActionListener(e -> AboutDialog.show(this));
        exit.addActionListener(e -> confirmExit());
        footer.add(about);
        footer.add(exit);

        menu.add(heading, BorderLayout.NORTH);
        menu.add(groups, BorderLayout.CENTER);
        menu.add(footer, BorderLayout.SOUTH);
        return menu;
    }

    private JPanel buildGroupPanel(SchedulerModule.Category category) {
        JPanel buttons = new JPanel(new GridLayout(0, 1, 0, 12));
        for (SchedulerModule module : modules) {
            if (module.getCategory() == category) {
                JButton button = bigButton(module.getName());
                button.addActionListener(e -> openModule(module));
                buttons.add(button);
            }
        }
        JPanel group = new JPanel(new BorderLayout());
        group.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder(category.getTitle()),
                BorderFactory.createEmptyBorder(12, 16, 12, 16)));
        group.add(buttons, BorderLayout.NORTH);
        return group;
    }

    private JButton bigButton(String text) {
        JButton button = new JButton(text);
        button.setFont(button.getFont().deriveFont(Font.BOLD, 15f));
        button.setPreferredSize(new Dimension(220, 52));
        return button;
    }

    private void openModule(SchedulerModule module) {
        String cardName = openedCards.get(module);
        if (cardName == null) {
            cardName = "module-" + openedCards.size();
            root.add(module.createPanel(this::showMenu), cardName);
            openedCards.put(module, cardName);
        }
        cards.show(root, cardName);
    }

    private void showMenu() {
        cards.show(root, MENU_CARD);
    }

    private void confirmExit() {
        int choice = JOptionPane.showConfirmDialog(this, "Exit the simulator?", "Exit",
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (choice == JOptionPane.YES_OPTION) {
            dispose();
            System.exit(0);
        }
    }

    public interface SchedulerModule {

        enum Category {
            CPU("CPU Scheduling"),
            DISK("Disk Scheduling");

            private final String title;

            Category(String title) {
                this.title = title;
            }

            public String getTitle() {
                return title;
            }
        }

        String getName();

        Category getCategory();

        JPanel createPanel(Runnable backToMenu);
    }

    public static final class AboutDialog {
        public static final String GROUP_NUMBER = "Group Deadlock";
        public static final String COURSE = "ICS26012 \u2013 Operating Systems";

        public static final String[][] MEMBERS = {
                {"Leocadio IV R. Belaro", "Multilevel Queue (MLQ)", "Leader"},
                {"Marquin Angelo Budomo", "Shoretest Job First (SJF)", "Documentation Lead"},
                {"Diesel Tau Cruz", "Scan", "Testing Lead"},
                {"Charles Kianne Militante", "Look", "Video Lead"}
        };

        private AboutDialog() { }

        public static void show(Component parent) {
            StringBuilder html = new StringBuilder("<html><body style='width:420px'>");
            html.append("<h2>CPU and Disk Scheduling Simulator</h2>");
            html.append("<p>").append(COURSE).append("<br>").append(GROUP_NUMBER).append("</p><table cellpadding='3'>");
            html.append("<tr><td><b>Member</b></td><td><b>Algorithm</b></td><td><b>Role</b></td></tr>");
            for (String[] m : MEMBERS) {
                html.append("<tr><td>").append(m[0]).append("</td><td>").append(m[1])
                        .append("</td><td>").append(m[2]).append("</td></tr>");
            }
            html.append("</table></body></html>");
            JOptionPane.showMessageDialog(parent, html.toString(), "About", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    public static class PlaceholderModule implements SchedulerModule {
        private final String name;
        private final Category category;

        public PlaceholderModule(String name, Category category) {
            this.name = name;
            this.category = category;
        }

        @Override
        public String getName() {
            return name;
        }

        @Override
        public Category getCategory() {
            return category;
        }

        @Override
        public JPanel createPanel(Runnable backToMenu) {
            JPanel panel = new JPanel(new BorderLayout());
            panel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

            JButton back = new JButton("\u2190 Back to Main Menu");
            back.addActionListener(e -> backToMenu.run());
            JPanel top = new JPanel(new BorderLayout());
            top.add(back, BorderLayout.WEST);

            JLabel message = new JLabel("<html><div style='text-align:center'>" + name
                    + "<br><br>This module has not been integrated yet.</div></html>", SwingConstants.CENTER);
            message.setFont(message.getFont().deriveFont(Font.PLAIN, 18f));

            panel.add(top, BorderLayout.NORTH);
            panel.add(message, BorderLayout.CENTER);
            return panel;
        }
    }
}
