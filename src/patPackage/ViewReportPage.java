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

/**
 * ViewReportPage
 * ------------------------
 * This page allows users to view all reported infrastructure issues.
 * Issues are read from a file (reports.txt) and displayed in a scrollable list.
 * The user can filter reports by category (Water, Electricity, Roads, Other).
 * A profile button in the header navigates to the ProfilePage.
 */
public class ViewReportPage extends JFrame {

    private JPanel issuesPanel;        // Panel to hold the displayed issues
    private List<String> allIssues;    // Stores all issues loaded from file
    private User currentUser;          // The currently logged-in user

    /**
     * Constructor
     * @param user (User) - the logged-in user, needed for navigation to profile and home
     */
    public ViewReportPage(User user) {
        this.currentUser = user;

        // Frame setup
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

        //  Profile Circle with Emoji (clickable)
        JPanel circlePanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                g.setColor(Color.WHITE); // white circular background
                g.fillOval(0, 0, getWidth(), getHeight());
            }
        };
        circlePanel.setPreferredSize(new Dimension(50, 50));
        circlePanel.setLayout(new BorderLayout());

        JLabel profileLabel = new JLabel("👤", SwingConstants.CENTER);
        profileLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 22));
        profileLabel.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        circlePanel.add(profileLabel, BorderLayout.CENTER);

        // Click - open ProfilePage
        circlePanel.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                dispose(); // Close current page
                new ProfilePage(currentUser).setVisible(true);
            }
        });

        headerPanel.add(circlePanel, BorderLayout.EAST);
        add(headerPanel, BorderLayout.NORTH);

        // ---------- Main Panel with dropdown + issues list ----------
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Dropdown filter for issue categories
        JComboBox<String> issueDropdown = new JComboBox<>(
                new String[]{"All Issues", "Water", "Electricity", "Roads", "Other"});
        issueDropdown.setFont(new Font("Arial", Font.PLAIN, 16));
        issueDropdown.setMaximumSize(new Dimension(200, 40));

        JPanel dropdownPanel = new JPanel();
        dropdownPanel.add(new JLabel("Filter by: "));
        dropdownPanel.add(issueDropdown);
        mainPanel.add(dropdownPanel, BorderLayout.NORTH);

        // Panel that holds the list of issues (scrollable)
        issuesPanel = new JPanel();
        issuesPanel.setLayout(new BoxLayout(issuesPanel, BoxLayout.Y_AXIS));

        JScrollPane scrollPane = new JScrollPane(issuesPanel);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
        mainPanel.add(scrollPane, BorderLayout.CENTER);

        add(mainPanel, BorderLayout.CENTER);

        // ---------- Load issues from file ----------
        allIssues = loadIssuesFromFile();

        // Initially display all issues
        displayIssues(allIssues);

        // Dropdown filter logic
        issueDropdown.addActionListener(e -> {
            String selected = (String) issueDropdown.getSelectedItem();
            List<String> filtered = new ArrayList<>();

            if ("All Issues".equals(selected)) {
                // Show everything
                filtered = allIssues;
            } else {
                // Filter based on keywords in issue text
                for (String issueBlock : allIssues) {
                    String lower = issueBlock.toLowerCase();
                    if (selected.equals("Water") && lower.contains("water")) {
                        filtered.add(issueBlock);
                    } else if (selected.equals("Electricity") && (lower.contains("electric") || lower.contains("power"))) {
                        filtered.add(issueBlock);
                    } else if (selected.equals("Roads") && (lower.contains("pothole") || lower.contains("road") || lower.contains("street"))) {
                        filtered.add(issueBlock);
                    } else if (selected.equals("Other") &&
                            !(lower.contains("water") || lower.contains("electric") || lower.contains("road") || lower.contains("street"))) {
                        filtered.add(issueBlock);
                    }
                }
            }
            displayIssues(filtered);
        });

        // ---------- Back Button ----------
        JButton backButton = new JButton("← Back to Home");
        backButton.setFont(new Font("Arial", Font.PLAIN, 16));
        backButton.setFocusPainted(false);
        backButton.addActionListener(e -> {
            new HomePage(currentUser).setVisible(true);
            dispose();
        });
        add(backButton, BorderLayout.SOUTH);
    }

    /**
     * Display issues in the panel
     * @param issues (List<String>) - list of issue blocks to display
     */
    private void displayIssues(List<String> issues) {
        issuesPanel.removeAll();

        if (issues.isEmpty()) {
            // Show "no issues" message if empty
            JLabel noIssuesLabel = new JLabel("No issues found.");
            noIssuesLabel.setFont(new Font("Arial", Font.ITALIC, 16));
            noIssuesLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
            issuesPanel.add(noIssuesLabel);
        } else {
            // Display each issue as a styled JTextArea
            for (String issue : issues) {
                JTextArea issueArea = new JTextArea(issue);
                issueArea.setFont(new Font("Arial", Font.PLAIN, 14));
                issueArea.setEditable(false);
                issueArea.setLineWrap(true);
                issueArea.setWrapStyleWord(true);
                issueArea.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Color.GRAY));
                issueArea.setBackground(new Color(250, 250, 250));

                issuesPanel.add(issueArea);
                issuesPanel.add(Box.createRigidArea(new Dimension(0, 15))); // spacing
            }
        }

        issuesPanel.revalidate();
        issuesPanel.repaint();
    }

    /**
     * Loads all reported issues from "reports.txt"
     * @return (List<String>) - each issue block as a string
     */
    private List<String> loadIssuesFromFile() {
        List<String> issues = new ArrayList<>();
        File file = new File("reports.txt");

        if (file.exists()) {
            try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
                StringBuilder issueBlock = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {
                    if (line.startsWith("----------------")) {
                        // Reached separator between issues → store collected block
                        issues.add(issueBlock.toString().trim());
                        issueBlock.setLength(0); // reset for next
                    } else {
                        issueBlock.append(line).append("\n");
                    }
                }
                // Add last issue if no separator at end
                if (issueBlock.length() > 0) {
                    issues.add(issueBlock.toString().trim());
                }
            } catch (IOException e) {
                JOptionPane.showMessageDialog(this,
                        "Error reading reports: " + e.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
        return issues;
    }
}


