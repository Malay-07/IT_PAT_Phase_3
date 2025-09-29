/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package patPackage;

/**
 *
 * @author malay
 */
import javax.swing.*;
import java.awt.*;
import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class ViewReportPage extends JFrame {

    private JPanel issuesPanel;        // panel to hold issue blocks
    private List<String> allIssues;    // keep all reports in memory
    private User currentUser;          // keep logged-in user

    // Constructor takes User
    public ViewReportPage(User user) {
        this.currentUser = user;

        setTitle("InfraConnect - View Issues");
        setSize(400, 700); // Phone-friendly window size
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // ---------- Header with title + profile icon ----------
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(50, 150, 250));
        headerPanel.setPreferredSize(new Dimension(400, 70));

        JLabel titleLabel = new JLabel("InfraConnect", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 22));
        titleLabel.setForeground(Color.WHITE);
        headerPanel.add(titleLabel, BorderLayout.CENTER);

        // ✅ Profile Circle with Emoji
        JPanel circlePanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                g.setColor(Color.WHITE); // white background circle
                g.fillOval(0, 0, getWidth(), getHeight());
            }
        };
        circlePanel.setPreferredSize(new Dimension(50, 50));
        circlePanel.setLayout(new BorderLayout());

        JLabel profileLabel = new JLabel("👤", SwingConstants.CENTER);
        profileLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 22));
        profileLabel.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        circlePanel.add(profileLabel, BorderLayout.CENTER);

        // Click event -> open ProfilePage
        circlePanel.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                dispose();
                new ProfilePage(currentUser).setVisible(true);
            }
        });

        headerPanel.add(circlePanel, BorderLayout.EAST);
        add(headerPanel, BorderLayout.NORTH);

        // ---------- Main Panel with dropdown + issues list ----------
        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BorderLayout());
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Dropdown filter
        JComboBox<String> issueDropdown = new JComboBox<>(
                new String[]{"All Issues", "Water", "Electricity", "Roads", "Other"});
        issueDropdown.setFont(new Font("Arial", Font.PLAIN, 16));
        issueDropdown.setMaximumSize(new Dimension(200, 40));

        JPanel dropdownPanel = new JPanel();
        dropdownPanel.add(new JLabel("Filter by: "));
        dropdownPanel.add(issueDropdown);
        mainPanel.add(dropdownPanel, BorderLayout.NORTH);

        // Issues Panel (scrollable list)
        issuesPanel = new JPanel();
        issuesPanel.setLayout(new BoxLayout(issuesPanel, BoxLayout.Y_AXIS));

        JScrollPane scrollPane = new JScrollPane(issuesPanel);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
        mainPanel.add(scrollPane, BorderLayout.CENTER);

        add(mainPanel, BorderLayout.CENTER);

        // Load all issues from file
        allIssues = loadIssuesFromFile();

        // Initially display all
        displayIssues(allIssues);

        // Dropdown filter logic
        issueDropdown.addActionListener(e -> {
            String selected = (String) issueDropdown.getSelectedItem();
            List<String> filtered = new ArrayList<>();

            if ("All Issues".equals(selected)) {
                filtered = allIssues;
            } else {
                for (String issueBlock : allIssues) {
                    String lower = issueBlock.toLowerCase();
                    if (selected.equals("Water") && lower.contains("water")) {
                        filtered.add(issueBlock);
                    } else if (selected.equals("Electricity") && (lower.contains("electric") || lower.contains("power"))) {
                        filtered.add(issueBlock);
                    } else if (selected.equals("Roads") && (lower.contains("pothole") || lower.contains("road") || lower.contains("street"))) {
                        filtered.add(issueBlock);
                    } else if (selected.equals("Other") && !(lower.contains("water") || lower.contains("electric") || lower.contains("road") || lower.contains("street"))) {
                        filtered.add(issueBlock);
                    }
                }
            }
            displayIssues(filtered);
        });

        // Back Button
        JButton backButton = new JButton("← Back to Home");
        backButton.setFont(new Font("Arial", Font.PLAIN, 16));
        backButton.setFocusPainted(false);
        backButton.addActionListener(e -> {
            new HomePage(currentUser).setVisible(true);
            dispose();
        });
        add(backButton, BorderLayout.SOUTH);
    }

    // Display issues nicely in the panel
    private void displayIssues(List<String> issues) {
        issuesPanel.removeAll();

        if (issues.isEmpty()) {
            JLabel noIssuesLabel = new JLabel("No issues found.");
            noIssuesLabel.setFont(new Font("Arial", Font.ITALIC, 16));
            noIssuesLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
            issuesPanel.add(noIssuesLabel);
        } else {
            for (String issue : issues) {
                JTextArea issueArea = new JTextArea(issue);
                issueArea.setFont(new Font("Arial", Font.PLAIN, 14));
                issueArea.setEditable(false);
                issueArea.setLineWrap(true);
                issueArea.setWrapStyleWord(true);
                issueArea.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Color.GRAY));
                issueArea.setBackground(new Color(250, 250, 250));

                issuesPanel.add(issueArea);
                issuesPanel.add(Box.createRigidArea(new Dimension(0, 15)));
            }
        }

        issuesPanel.revalidate();
        issuesPanel.repaint();
    }

    // Load issues from reports.txt
    private List<String> loadIssuesFromFile() {
        List<String> issues = new ArrayList<>();
        File file = new File("reports.txt");

        if (file.exists()) {
            try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
                StringBuilder issueBlock = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {
                    if (line.startsWith("----------------")) {
                        issues.add(issueBlock.toString().trim());
                        issueBlock.setLength(0);
                    } else {
                        issueBlock.append(line).append("\n");
                    }
                }
                if (issueBlock.length() > 0) {
                    issues.add(issueBlock.toString().trim());
                }
            } catch (IOException e) {
                JOptionPane.showMessageDialog(this, "Error reading reports: " + e.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
        return issues;
    }
}


