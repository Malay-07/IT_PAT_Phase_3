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
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * ReportPage class - Allows a logged-in user to report infrastructure issues.
 * Users can choose an issue type, upload an image, provide a location,
 * and submit a report. Reports are saved to a text file ("reports.txt").
 */
public class ReportPage extends JFrame {

    private File selectedFile;        // Stores the uploaded image file
    private JTextField otherField;    // Input for "Other" issue type
    private JTextField locationField; // Input for location/address
    private JLabel uploadedLabel;     // Displays uploaded image name
    private User currentUser;         // Stores the logged-in user object

    /**
     * Constructor for ReportPage.
     * Builds the UI for reporting an infrastructure issue.
     *
     * @param user The logged-in user submitting the report.
     */
    public ReportPage(User user) {
        this.currentUser = user;

        // Frame setup
        setTitle("InfraConnect - Report Issue");
        setSize(400, 700);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null); // Center on screen

        // ---------- Main container ----------
        JPanel mainPanel = new JPanel(new BorderLayout());

        // ---------- Header with title + profile circle ----------
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(50, 150, 250));
        headerPanel.setPreferredSize(new Dimension(400, 60));

        JLabel titleLabel = new JLabel("InfraConnect", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 22));
        titleLabel.setForeground(Color.WHITE);

        // Profile Circle (emoji-based placeholder)
        JPanel circlePanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                g.setColor(Color.WHITE);
                g.fillOval(0, 0, getWidth(), getHeight()); // Draw circle
            }
        };
        circlePanel.setPreferredSize(new Dimension(45, 45));
        circlePanel.setLayout(new BorderLayout());

        JLabel profileLabel = new JLabel("👤", SwingConstants.CENTER);
        profileLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 20));
        profileLabel.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        circlePanel.add(profileLabel, BorderLayout.CENTER);

        // Click profile icon - go to ProfilePage
        circlePanel.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                dispose();
                new ProfilePage(currentUser).setVisible(true);
            }
        });

        headerPanel.add(titleLabel, BorderLayout.CENTER);
        headerPanel.add(circlePanel, BorderLayout.EAST);
        mainPanel.add(headerPanel, BorderLayout.NORTH);

        // ---------- Subtitle ----------
        JLabel subtitleLabel = new JLabel("Report Issue", SwingConstants.CENTER);
        subtitleLabel.setFont(new Font("Arial", Font.BOLD, 18));
        mainPanel.add(subtitleLabel, BorderLayout.AFTER_LAST_LINE);

        // ---------- Form panel ----------
        JPanel formPanel = new JPanel();
        formPanel.setLayout(new BoxLayout(formPanel, BoxLayout.Y_AXIS));
        formPanel.setBorder(BorderFactory.createEmptyBorder(30, 40, 30, 40));

        // Dropdown for type of damage
        String[] damages = {"Select type", "Pothole", "Water Leak", "Electric Fault", "Broken Streetlight", "Other"};
        JComboBox<String> damageBox = new JComboBox<>(damages);
        damageBox.setMaximumSize(new Dimension(300, 40));
        formPanel.add(damageBox);
        formPanel.add(Box.createRigidArea(new Dimension(0, 20)));

        // Text field for "Other" (hidden until chosen)
        otherField = new JTextField();
        otherField.setMaximumSize(new Dimension(300, 50));
        otherField.setBorder(BorderFactory.createTitledBorder("Describe the problem"));
        otherField.setVisible(false);
        formPanel.add(otherField);
        formPanel.add(Box.createRigidArea(new Dimension(0, 20)));

        // Show "Other" field only if selected
        damageBox.addActionListener(e -> {
            otherField.setVisible("Other".equals(damageBox.getSelectedItem()));
            formPanel.revalidate();
            formPanel.repaint();
        });

        // ---------- Image upload ----------
        JButton uploadButton = new JButton("Upload Image ⬆");
        uploadButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        uploadButton.setMaximumSize(new Dimension(200, 40));
        formPanel.add(uploadButton);
        formPanel.add(Box.createRigidArea(new Dimension(0, 10)));

        uploadedLabel = new JLabel("No image uploaded");
        uploadedLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        formPanel.add(uploadedLabel);
        formPanel.add(Box.createRigidArea(new Dimension(0, 20)));

        // Open file chooser for image selection
        uploadButton.addActionListener(e -> {
            JFileChooser chooser = new JFileChooser();
            chooser.setFileFilter(new FileNameExtensionFilter("Image files", "jpg", "jpeg", "png", "gif"));
            chooser.setAcceptAllFileFilterUsed(false);

            int result = chooser.showOpenDialog(this);
            if (result == JFileChooser.APPROVE_OPTION) {
                selectedFile = chooser.getSelectedFile();
                uploadedLabel.setText("Uploaded: " + selectedFile.getName());
            }
        });

        // ---------- Location field ----------
        locationField = new JTextField();
        locationField.setMaximumSize(new Dimension(300, 50));
        locationField.setBorder(BorderFactory.createTitledBorder("Enter the address/location"));
        formPanel.add(locationField);
        formPanel.add(Box.createRigidArea(new Dimension(0, 20)));

        // ---------- Report button ----------
        JButton reportButton = new JButton("Report");
        reportButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        reportButton.setMaximumSize(new Dimension(150, 45));

        // Save report details when clicked
        reportButton.addActionListener(e -> {
            String damage = (String) damageBox.getSelectedItem();

            // Handle "Other" type input
            if ("Other".equals(damage)) {
                damage = otherField.getText().trim().isEmpty() ? "Other (not specified)" : otherField.getText().trim();
            }

            // Capture uploaded file name or placeholder
            String imageName = (selectedFile != null) ? selectedFile.getName() : "No image uploaded";

            // Capture location or placeholder
            String location = locationField.getText().trim().isEmpty() ? "No address provided" : locationField.getText().trim();

            // Save to file
            saveReportToFile(damage, imageName, location);

            // Confirmation popup
            JOptionPane.showMessageDialog(this,
                    "Report Submitted!\nType: " + damage + "\nImage: " + imageName + "\nLocation: " + location);

            // Reset form
            damageBox.setSelectedIndex(0);
            otherField.setText("");
            locationField.setText("");
            selectedFile = null;
            uploadedLabel.setText("No image uploaded");
        });

        formPanel.add(reportButton);
        formPanel.add(Box.createRigidArea(new Dimension(0, 20)));

        // ---------- Back button ----------
        JButton backButton = new JButton("← Back to Home");
        backButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        backButton.setMaximumSize(new Dimension(180, 45));
        backButton.addActionListener(e -> {
            dispose();
            new HomePage(currentUser).setVisible(true);
        });
        formPanel.add(backButton);

        mainPanel.add(formPanel, BorderLayout.CENTER);
        add(mainPanel);
    }

    /**
     * Saves a report entry into "reports.txt".
     *
     * @param damage   Type of damage reported (string description).
     * @param imageName Name of uploaded image file (or "No image uploaded").
     * @param location  Address/location description entered by user.
     */
    private void saveReportToFile(String damage, String imageName, String location) {
        try (FileWriter writer = new FileWriter("reports.txt", true)) {
            // Capture current timestamp
            LocalDateTime now = LocalDateTime.now();
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
            String dateTime = now.format(formatter);

            // Write report details to file
            writer.write("Date: " + dateTime + "\n");
            writer.write("Issue: " + damage + "\n");
            writer.write("Image: " + imageName + "\n");
            writer.write("Location: " + location + "\n");
            writer.write("Status: Submitted\n");
            writer.write("---------------------------\n");
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this,
                    "Error saving report: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}








