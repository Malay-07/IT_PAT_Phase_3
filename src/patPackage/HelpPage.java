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
 * HelpPage
 * ------------------------
 * This page provides help features:
 *  - For normal users: access to an FAQ section and ability to submit feedback.
 *  - For admins: view a list of all submitted feedback.
 * 
 * Feedback is stored in "feedback.txt". Each entry includes the username and message.
 */
public class HelpPage extends JFrame {

    private User currentUser; // Keeps the logged-in user for navigation and personalization

    /**
     * Constructor for HelpPage
     * @param user (User) - the currently logged-in user
     *                Determines if "User" or "Admin" mode should be shown.
     */
    public HelpPage(User user) {
        this.currentUser = user;

        // Frame setup
        setTitle("InfraConnect - Help");
        setSize(400, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // ---------- Header with title + profile icon ----------
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(50, 150, 250));
        headerPanel.setPreferredSize(new Dimension(400, 70));

        JLabel titleLabel = new JLabel("Help", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 22));
        titleLabel.setForeground(Color.WHITE);
        headerPanel.add(titleLabel, BorderLayout.CENTER);

        //  Profile circle with emoji (clickable)
        JPanel circlePanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                g.setColor(Color.WHITE); // White background circle
                g.fillOval(0, 0, getWidth(), getHeight());
            }
        };
        circlePanel.setPreferredSize(new Dimension(50, 50));
        circlePanel.setLayout(new BorderLayout());

        JLabel profileLabel = new JLabel("👤", SwingConstants.CENTER);
        profileLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 22));
        profileLabel.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        circlePanel.add(profileLabel, BorderLayout.CENTER);

        // On click - navigate to ProfilePage
        circlePanel.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                dispose(); // Close current page
                new ProfilePage(currentUser).setVisible(true);
            }
        });

        headerPanel.add(circlePanel, BorderLayout.EAST);
        add(headerPanel, BorderLayout.NORTH);

        // ---------- Center panel (different for User vs Admin) ----------
        JPanel centerPanel = new JPanel();
        centerPanel.setLayout(new BoxLayout(centerPanel, BoxLayout.Y_AXIS));
        centerPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // --- USER MODE ---
        if (!"Admin".equalsIgnoreCase(currentUser.getRole())) {
            // FAQ button
            JButton faqButton = new JButton("FAQ");
            faqButton.setAlignmentX(Component.CENTER_ALIGNMENT);
            faqButton.setMaximumSize(new Dimension(250, 40));
            faqButton.addActionListener(e -> openFAQDialog());
            centerPanel.add(faqButton);
            centerPanel.add(Box.createRigidArea(new Dimension(0, 20)));

            // Feedback input block
            JLabel feedbackLabel = new JLabel("Feedback Block");
            feedbackLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
            feedbackLabel.setFont(new Font("Arial", Font.BOLD, 16));
            centerPanel.add(feedbackLabel);
            centerPanel.add(Box.createRigidArea(new Dimension(0, 10)));

            JTextArea feedbackArea = new JTextArea(6, 20);
            feedbackArea.setLineWrap(true);
            feedbackArea.setWrapStyleWord(true);
            JScrollPane scrollPane = new JScrollPane(feedbackArea);
            scrollPane.setMaximumSize(new Dimension(300, 150));
            centerPanel.add(scrollPane);
            centerPanel.add(Box.createRigidArea(new Dimension(0, 15)));

            // Submit feedback button
            JButton submitFeedbackButton = new JButton("Submit Feedback");
            submitFeedbackButton.setAlignmentX(Component.CENTER_ALIGNMENT);
            submitFeedbackButton.setMaximumSize(new Dimension(200, 40));
            submitFeedbackButton.addActionListener(e -> {
                String feedback = feedbackArea.getText().trim();
                if (feedback.isEmpty()) {
                    // Prevent empty submissions
                    JOptionPane.showMessageDialog(this,
                            "Please enter feedback before submitting.",
                            "Warning", JOptionPane.WARNING_MESSAGE);
                } else {
                    saveFeedbackToFile(currentUser.getUsername(), feedback);
                    JOptionPane.showMessageDialog(this,
                            "Thank you for your feedback!",
                            "Submitted", JOptionPane.INFORMATION_MESSAGE);
                    feedbackArea.setText(""); // Clear after submission
                }
            });
            centerPanel.add(submitFeedbackButton);

        } else {
            // --- ADMIN MODE (see all feedbacks) ---
            JLabel adminLabel = new JLabel("User Feedbacks:");
            adminLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
            adminLabel.setFont(new Font("Arial", Font.BOLD, 16));
            centerPanel.add(adminLabel);
            centerPanel.add(Box.createRigidArea(new Dimension(0, 10)));

            JTextArea feedbackDisplay = new JTextArea(20, 30);
            feedbackDisplay.setEditable(false);
            feedbackDisplay.setLineWrap(true);
            feedbackDisplay.setWrapStyleWord(true);
            feedbackDisplay.setFont(new Font("Monospaced", Font.PLAIN, 13));

            JScrollPane feedbackScroll = new JScrollPane(feedbackDisplay);
            feedbackScroll.setMaximumSize(new Dimension(350, 500));
            centerPanel.add(feedbackScroll);

            // Load feedbacks from file for display
            List<String> feedbacks = loadFeedbackFromFile();
            if (feedbacks.isEmpty()) {
                feedbackDisplay.setText("No feedback submitted yet.");
            } else {
                StringBuilder sb = new StringBuilder();
                for (String fb : feedbacks) {
                    sb.append(fb).append("\n\n");
                }
                feedbackDisplay.setText(sb.toString());
            }
        }

        add(centerPanel, BorderLayout.CENTER);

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
     * Save user feedback into "feedback.txt".
     * Each entry includes username, feedback text, and a separator line.
     *
     * @param username (String) - the user submitting feedback
     * @param feedback (String) - the feedback text
     */
    private void saveFeedbackToFile(String username, String feedback) {
        try (FileWriter writer = new FileWriter("feedback.txt", true)) {
            writer.write("User: " + username + "\n");
            writer.write("Feedback: " + feedback + "\n");
            writer.write("---------------------------\n");
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this,
                    "Error saving feedback: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Load all feedback entries from "feedback.txt".
     * Feedbacks are grouped by the separator line "---------------------------".
     *
     * @return (List<String>) - list of feedback entries as text blocks
     */
    private List<String> loadFeedbackFromFile() {
        List<String> feedbacks = new ArrayList<>();
        File file = new File("feedback.txt");
        if (!file.exists()) return feedbacks;

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.equals("---------------------------")) {
                    feedbacks.add(sb.toString().trim()); // Save completed block
                    sb.setLength(0); // Reset buffer
                } else {
                    sb.append(line).append("\n");
                }
            }
            // Add last feedback if file didn't end with separator
            if (sb.length() > 0) feedbacks.add(sb.toString().trim());
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this,
                    "Error reading feedback: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
        return feedbacks;
    }

    /**
     * Show FAQ popup dialog for users.
     * Provides predefined Q&A in a scrollable panel.
     */
    private void openFAQDialog() {
        JDialog faqDialog = new JDialog(this, "Frequently Asked Questions", true);
        faqDialog.setSize(350, 300);
        faqDialog.setLocationRelativeTo(this);

        JPanel faqPanel = new JPanel();
        faqPanel.setLayout(new BoxLayout(faqPanel, BoxLayout.Y_AXIS));
        faqPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // Predefined list of FAQ Q&A pairs
        String[][] faqList = {
                {"Q: How do I report an issue?", "A: Go to the Report tab, fill the form, and submit."},
                {"Q: Can I upload images?", "A: Yes, you can attach images when reporting an issue."},
                {"Q: Where can I see reported issues?", "A: Use the 'View Reports' tab to see all reports."},
                {"Q: How is my feedback used?", "A: Feedback helps improve city services and the app."}
        };

        // Add each Q&A block
        for (String[] qa : faqList) {
            JLabel question = new JLabel(qa[0]);
            question.setFont(new Font("Arial", Font.BOLD, 14));
            JLabel answer = new JLabel("<html><p style='width:280px'>" + qa[1] + "</p></html>");
            answer.setFont(new Font("Arial", Font.PLAIN, 13));

            faqPanel.add(question);
            faqPanel.add(answer);
            faqPanel.add(Box.createRigidArea(new Dimension(0, 15)));
        }

        JScrollPane scrollPane = new JScrollPane(faqPanel);
        faqDialog.add(scrollPane);

        faqDialog.setVisible(true);
    }
}


