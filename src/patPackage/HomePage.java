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

/**
 * HomePage class - The main dashboard for InfraConnect.
 * Displays different options depending on whether the logged-in user
 * is a "User" or "Admin".
 */
public class HomePage extends JFrame {
    private User currentUser; // ✅ Stores the logged-in user object

    /**
     * Constructor for HomePage.
     * Builds the dashboard UI and loads user-specific options.
     *
     * @param user The logged-in user whose role determines the UI (User/Admin).
     */
    public HomePage(User user) {
        this.currentUser = user;

        // Frame setup
        setTitle("InfraConnect - Home (" + currentUser.getRole() + ")");
        setSize(400, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null); // Center window on screen

        // ---------- Main container ----------
        JPanel mainPanel = new JPanel(new BorderLayout());

        // ---------- Header ----------
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(50, 150, 250));
        headerPanel.setPreferredSize(new Dimension(400, 60));

        // Menu button (future use for navigation drawer)
        JButton menuButton = new JButton("≡");
        menuButton.setFocusPainted(false);
        menuButton.setBorderPainted(false);
        menuButton.setContentAreaFilled(false);
        menuButton.setFont(new Font("Arial", Font.BOLD, 20));
        menuButton.setForeground(Color.WHITE);
        headerPanel.add(menuButton, BorderLayout.WEST);

        // App title
        JLabel titleLabel = new JLabel("InfraConnect", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 22));
        titleLabel.setForeground(Color.WHITE);
        headerPanel.add(titleLabel, BorderLayout.CENTER);

        //  Profile icon inside a circle (emoji placeholder)
        JPanel circlePanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                g.setColor(Color.WHITE); // Circle background
                g.fillOval(0, 0, getWidth(), getHeight());
            }
        };
        circlePanel.setPreferredSize(new Dimension(45, 45));
        circlePanel.setLayout(new BorderLayout());

        JLabel profileLabel = new JLabel("👤", SwingConstants.CENTER);
        profileLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 20));
        profileLabel.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        circlePanel.add(profileLabel, BorderLayout.CENTER);

        // Open ProfilePage on click
        circlePanel.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                new ProfilePage(currentUser).setVisible(true);
                dispose();
            }
        });

        headerPanel.add(circlePanel, BorderLayout.EAST);
        mainPanel.add(headerPanel, BorderLayout.NORTH);

        // ---------- Center area ----------
        JPanel centerPanel = new JPanel(new BorderLayout());

        // Subtitle displaying user role
        JLabel subtitleLabel = new JLabel("Home - " + currentUser.getRole(), SwingConstants.CENTER);
        subtitleLabel.setFont(new Font("Arial", Font.BOLD, 18));
        centerPanel.add(subtitleLabel, BorderLayout.NORTH);

        // Grid layout for navigation buttons
        JPanel gridPanel = new JPanel(new GridLayout(2, 2, 30, 30));
        gridPanel.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));

        // ✅ Show different buttons based on role
        if (currentUser.getRole().equalsIgnoreCase("User")) {
            // ---------- Normal User Buttons ----------
            JButton reportButton = createCircleButton("Report", UIManager.getIcon("OptionPane.informationIcon"));
            JButton trackButton = createCircleButton("Track", UIManager.getIcon("OptionPane.questionIcon"));
            JButton viewButton = createCircleButton("View", UIManager.getIcon("OptionPane.warningIcon"));
            JButton helpButton = createCircleButton("Help", UIManager.getIcon("OptionPane.errorIcon"));

            // Navigation actions for User
            reportButton.addActionListener(e -> {
                new ReportPage(currentUser).setVisible(true);
                dispose();
            });
            trackButton.addActionListener(e -> {
                new TrackReportPage(currentUser).setVisible(true);
                dispose();
            });
            viewButton.addActionListener(e -> {
                new ViewReportPage(currentUser).setVisible(true);
                dispose();
            });
            helpButton.addActionListener(e -> {
                new HelpPage(currentUser).setVisible(true);
                dispose();
            });

            // Add buttons to grid
            gridPanel.add(reportButton);
            gridPanel.add(trackButton);
            gridPanel.add(viewButton);
            gridPanel.add(helpButton);

        } else if (currentUser.getRole().equalsIgnoreCase("Admin")) {
            // ---------- Admin Buttons ----------
            JButton manageButton = createCircleButton("Manage", UIManager.getIcon("OptionPane.informationIcon"));
            JButton trackButton = createCircleButton("Track", UIManager.getIcon("OptionPane.questionIcon"));
            JButton viewButton = createCircleButton("View", UIManager.getIcon("OptionPane.warningIcon"));
            JButton helpButton = createCircleButton("Help", UIManager.getIcon("OptionPane.errorIcon"));

            // Navigation actions for Admin
            manageButton.addActionListener(e -> {
                new ManagePage(currentUser).setVisible(true);
                dispose();
            });
            trackButton.addActionListener(e -> {
                new TrackReportPage(currentUser).setVisible(true);
                dispose();
            });
            viewButton.addActionListener(e -> {
                new ViewReportPage(currentUser).setVisible(true);
                dispose();
            });
            helpButton.addActionListener(e -> {
                new HelpPage(currentUser).setVisible(true);
                dispose();
            });

            // Add buttons to grid
            gridPanel.add(manageButton);
            gridPanel.add(trackButton);
            gridPanel.add(viewButton);
            gridPanel.add(helpButton);
        }

        centerPanel.add(gridPanel, BorderLayout.CENTER);
        mainPanel.add(centerPanel, BorderLayout.CENTER);

        // ---------- Footer ----------
        JPanel footerPanel = new JPanel();
        footerPanel.setPreferredSize(new Dimension(400, 50));

        // Logout button redirects to LoginPage
        JButton logoutButton = new JButton("Logout");
        logoutButton.setFont(new Font("Arial", Font.BOLD, 14));
        logoutButton.addActionListener(e -> {
            new LoginPage().setVisible(true);
            dispose();
        });

        footerPanel.add(logoutButton);
        mainPanel.add(footerPanel, BorderLayout.SOUTH);

        // Add everything to frame
        add(mainPanel);
    }

    /**
     * Utility method to create circle-style navigation buttons.
     *
     * @param text Button label text.
     * @param icon Button icon (from UIManager or custom).
     * @return JButton styled with text and icon centered.
     */
    private JButton createCircleButton(String text, Icon icon) {
        JButton button = new JButton("<html><center>" + text + "</center></html>", icon);
        button.setHorizontalTextPosition(SwingConstants.CENTER);
        button.setVerticalTextPosition(SwingConstants.BOTTOM);
        button.setPreferredSize(new Dimension(120, 120));
        button.setFocusPainted(false);
        return button;
    }
}






