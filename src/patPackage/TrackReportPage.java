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
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.io.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * TrackReportPage class - Displays a list of reported issues and their statuses.
 * Allows regular users to view progress, while Admins can update issue statuses.
 * Issues are read from and written back to "reports.txt".
 */
public class TrackReportPage extends JFrame {
    private User currentUser;                      // logged-in user
    private JComboBox<String> issueDropdown;       // dropdown to select an issue
    private JComboBox<String> statusDropdown;      // dropdown to update status (Admin only)
    private JPanel flowPanel;                      // panel showing issue status flow
    private Map<String, String> issueStatusMap = new HashMap<>(); // key → status
    private Map<String, String> issueKeyMap = new HashMap<>();    // display text → unique key
    private long reportsLastModified = 0L;         // track file timestamp for auto-refresh
    private boolean suppressEvents = false;        // prevents triggering events during reload

    /**
     * Constructor for TrackReportPage.
     * Builds the UI for tracking reports and sets up auto-refresh.
     *
     * @param user The logged-in user (determines if Admin controls are shown).
     */
    public TrackReportPage(User user) {
        this.currentUser = user;

        // ----- Frame setup -----
        setTitle("InfraConnect - Track Report");
        setSize(400, 650);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // ----- Header with title and profile icon -----
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(50, 150, 250));
        headerPanel.setPreferredSize(new Dimension(400, 60));

        JLabel titleLabel = new JLabel("Track Report", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 22));
        titleLabel.setForeground(Color.WHITE);

        // Profile icon circle
        JPanel circlePanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                g.setColor(Color.WHITE);
                g.fillOval(0, 0, getWidth(), getHeight()); // draw circle
            }
        };
        circlePanel.setPreferredSize(new Dimension(45, 45));
        circlePanel.setLayout(new BorderLayout());

        JLabel profileLabel = new JLabel("👤", SwingConstants.CENTER);
        profileLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 20));
        profileLabel.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        circlePanel.add(profileLabel, BorderLayout.CENTER);

        // Clicking profile → go to ProfilePage
        circlePanel.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                dispose();
                new ProfilePage(currentUser).setVisible(true);
            }
        });

        headerPanel.add(titleLabel, BorderLayout.CENTER);
        headerPanel.add(circlePanel, BorderLayout.EAST);
        add(headerPanel, BorderLayout.NORTH);

        // ----- Load issues from file -----
        List<String> issues = loadIssuesFromFile();

        issueDropdown = new JComboBox<>(issues.toArray(new String[0]));
        issueDropdown.setFont(new Font("Arial", Font.PLAIN, 14));
        issueDropdown.setPreferredSize(new Dimension(300, 35));

        JPanel dropdownPanel = new JPanel();
        dropdownPanel.setBorder(BorderFactory.createEmptyBorder(20, 10, 10, 10));
        dropdownPanel.add(new JLabel("Select Issue: "));
        dropdownPanel.add(issueDropdown);

        JPanel topCenterPanel = new JPanel(new BorderLayout());
        topCenterPanel.add(dropdownPanel, BorderLayout.NORTH);

        // Status flow visualization
        flowPanel = new JPanel();
        flowPanel.setLayout(new BoxLayout(flowPanel, BoxLayout.Y_AXIS));
        flowPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        topCenterPanel.add(flowPanel, BorderLayout.CENTER);

        add(topCenterPanel, BorderLayout.CENTER);

        // ----- Bottom Controls -----
        JPanel bottomPanel = new JPanel();
        bottomPanel.setLayout(new BoxLayout(bottomPanel, BoxLayout.Y_AXIS));

        // Admin-only: change issue status
        if ("Admin".equalsIgnoreCase(currentUser.getRole())) {
            JPanel statusPanel = new JPanel();
            statusPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

            statusDropdown = new JComboBox<>(new String[]{"Submitted", "In Progress", "Resolved"});
            JButton updateButton = new JButton("Update Status");

            updateButton.addActionListener(e -> {
                String display = (String) issueDropdown.getSelectedItem();
                String issueKey = issueKeyMap.get(display);
                String newStatus = (String) statusDropdown.getSelectedItem();

                if (issueKey != null && !issueKey.equals("No issues available")) {
                    // Update status in memory
                    issueStatusMap.put(issueKey, newStatus);

                    // Save back to file
                    saveAllReports();

                    // Refresh flow display
                    updateFlow(issueKey);

                    if (statusDropdown != null) {
                        statusDropdown.setSelectedItem(newStatus);
                    }
                    JOptionPane.showMessageDialog(this, "Status updated to: " + newStatus);
                }
            });

            statusPanel.add(new JLabel("Change Status:"));
            statusPanel.add(statusDropdown);
            statusPanel.add(updateButton);
            bottomPanel.add(statusPanel);
        }

        // Back button to HomePage
        JPanel footerPanel = new JPanel();
        footerPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        JButton backButton = new JButton("← Back to Home");
        backButton.setFont(new Font("Arial", Font.BOLD, 16));
        backButton.setPreferredSize(new Dimension(250, 40));
        backButton.addActionListener(e -> {
            new HomePage(currentUser).setVisible(true);
            dispose();
        });
        footerPanel.add(backButton);
        bottomPanel.add(footerPanel);

        add(bottomPanel, BorderLayout.SOUTH);

        // ----- Dropdown listener -----
        issueDropdown.addActionListener(e -> {
            if (suppressEvents) return; // prevent firing during reload
            String display = (String) issueDropdown.getSelectedItem();
            String issueKey = issueKeyMap.get(display);
            updateFlow(issueKey);
            if (statusDropdown != null && issueKey != null) {
                statusDropdown.setSelectedItem(issueStatusMap.getOrDefault(issueKey, "Submitted"));
            }
        });

        // Show first issue by default (if any exist)
        if (!issues.isEmpty()) {
            String firstDisplay = issues.get(0);
            String firstKey = issueKeyMap.get(firstDisplay);
            updateFlow(firstKey);
            if (statusDropdown != null && firstKey != null) {
                statusDropdown.setSelectedItem(issueStatusMap.getOrDefault(firstKey, "Submitted"));
            }
        }

        // ----- Auto-refresh reports.txt -----
        Timer refreshTimer = new Timer(2000, e -> {
            File f = new File("reports.txt");
            long lm = f.exists() ? f.lastModified() : 0L;
            if (lm != reportsLastModified) {
                reloadIssuesPreserveSelection();
            }
        });
        refreshTimer.start();
    }

    /**
     * Updates the flow diagram for a given issue key.
     * Shows "Submitted → In Progress → Resolved" with highlighting.
     *
     * @param issueKey Unique issue identifier ("issue|location").
     */
    private void updateFlow(String issueKey) {
        flowPanel.removeAll();

        if (issueKey == null || issueKey.equals("No issues available")) {
            JLabel noIssue = new JLabel("No issue selected.", JLabel.CENTER);
            noIssue.setFont(new Font("Arial", Font.ITALIC, 16));
            flowPanel.add(noIssue);
        } else {
            String status = issueStatusMap.getOrDefault(issueKey, "Submitted");

            JLabel submitted = new JLabel("📌 Submitted", JLabel.CENTER);
            JLabel inProgress = new JLabel("⏳ In Progress", JLabel.CENTER);
            JLabel resolved = new JLabel("✅ Resolved", JLabel.CENTER);

            // Styling
            submitted.setFont(new Font("Arial", Font.PLAIN, 20));
            inProgress.setFont(new Font("Arial", Font.PLAIN, 20));
            resolved.setFont(new Font("Arial", Font.PLAIN, 20));
            submitted.setAlignmentX(Component.CENTER_ALIGNMENT);
            inProgress.setAlignmentX(Component.CENTER_ALIGNMENT);
            resolved.setAlignmentX(Component.CENTER_ALIGNMENT);

            // Default gray
            submitted.setForeground(Color.GRAY);
            inProgress.setForeground(Color.GRAY);
            resolved.setForeground(Color.GRAY);

            // Highlight based on status
            if (status.equalsIgnoreCase("Submitted")) {
                submitted.setForeground(Color.BLUE);
            } else if (status.equalsIgnoreCase("In Progress")) {
                inProgress.setForeground(Color.BLUE);
            } else if (status.equalsIgnoreCase("Resolved")) {
                resolved.setForeground(new Color(0, 150, 0));
            }

            // Add to panel
            flowPanel.add(submitted);
            flowPanel.add(Box.createRigidArea(new Dimension(0, 40)));
            flowPanel.add(inProgress);
            flowPanel.add(Box.createRigidArea(new Dimension(0, 40)));
            flowPanel.add(resolved);
        }

        flowPanel.revalidate();
        flowPanel.repaint();
    }

    /**
     * Loads issues and statuses from "reports.txt".
     *
     * @return List of display strings ("Issue (Location)")
     */
    private List<String> loadIssuesFromFile() {
        List<String> issues = new ArrayList<>();
        File file = new File("reports.txt");
        reportsLastModified = file.exists() ? file.lastModified() : 0L;

        if (file.exists()) {
            try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
                String line, issue = null, location = null;
                while ((line = reader.readLine()) != null) {
                    if (line.startsWith("Issue:")) {
                        issue = line.substring("Issue:".length()).trim();
                    } else if (line.startsWith("Location:")) {
                        location = line.substring("Location:".length()).trim();
                    } else if (line.startsWith("Status:") && issue != null) {
                        String status = line.substring("Status:".length()).trim();

                        // Create display + unique key
                        String display = issue + " (" + (location != null ? location : "No location") + ")";
                        issueKeyMap.put(display, issue + "|" + location);
                        issueStatusMap.put(issue + "|" + location, status);
                        issues.add(display);

                        // Reset for next report block
                        issue = null;
                        location = null;
                    }
                }
            } catch (IOException e) {
                JOptionPane.showMessageDialog(this, "Error reading reports: " + e.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        }

        // If no issues, show placeholder
        if (issues.isEmpty()) {
            issues.add("No issues available");
            issueKeyMap.put("No issues available", "No issues available");
        }

        return issues;
    }

    /**
     * Reloads the issues list from file while preserving
     * the user's current selection in the dropdown.
     */
    private void reloadIssuesPreserveSelection() {
        String previousDisplay = (String) issueDropdown.getSelectedItem();

        issueStatusMap.clear();
        issueKeyMap.clear();
        List<String> newIssues = loadIssuesFromFile();

        suppressEvents = true; // prevent triggering during update
        issueDropdown.setModel(new DefaultComboBoxModel<>(newIssues.toArray(new String[0])));

        if (previousDisplay != null && newIssues.contains(previousDisplay)) {
            issueDropdown.setSelectedItem(previousDisplay);
            updateFlow(issueKeyMap.get(previousDisplay));
            if (statusDropdown != null) {
                statusDropdown.setSelectedItem(issueStatusMap.getOrDefault(issueKeyMap.get(previousDisplay), "Submitted"));
            }
        } else if (!newIssues.isEmpty()) {
            String curDisplay = newIssues.get(0);
            issueDropdown.setSelectedIndex(0);
            updateFlow(issueKeyMap.get(curDisplay));
            if (statusDropdown != null) {
                statusDropdown.setSelectedItem(issueStatusMap.getOrDefault(issueKeyMap.get(curDisplay), "Submitted"));
            }
        }
        suppressEvents = false;
    }

    /**
     * Saves all updated statuses back to "reports.txt".
     * Reads the file, updates Status lines, and rewrites it.
     */
    private void saveAllReports() {
        File file = new File("reports.txt");
        if (!file.exists()) return;

        List<String> outLines = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line, issue = null, location = null;
            while ((line = reader.readLine()) != null) {
                if (line.startsWith("Issue:")) {
                    issue = line.substring("Issue:".length()).trim();
                    outLines.add(line);
                } else if (line.startsWith("Location:")) {
                    location = line.substring("Location:".length()).trim();
                    outLines.add(line);
                } else if (line.startsWith("Status:") && issue != null) {
                    String key = issue + "|" + location;
                    String newStatus = issueStatusMap.getOrDefault(key, "Submitted");
                    outLines.add("Status: " + newStatus);
                } else {
                    outLines.add(line);
                }
            }
        } catch (IOException ex) {
            return; // fail silently
        }

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(file))) {
            for (String l : outLines) {
                writer.write(l);
                writer.newLine();
            }
        } catch (IOException ex) {
            return;
        }

        reportsLastModified = file.lastModified();
    }
}











