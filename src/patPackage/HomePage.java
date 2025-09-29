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

public class HomePage extends JFrame {
    private User currentUser; // ✅ store logged-in user

    // Constructor takes the logged-in User
    public HomePage(User user) {
        this.currentUser = user;

        // Frame setup
        setTitle("InfraConnect - Home (" + currentUser.getRole() + ")");
        setSize(400, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null); // Center on screen

        // Main container
        JPanel mainPanel = new JPanel(new BorderLayout());

        // ---------- Header ----------
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(50, 150, 250));
        headerPanel.setPreferredSize(new Dimension(400, 60));

        JButton menuButton = new JButton("≡");
        menuButton.setFocusPainted(false);
        menuButton.setBorderPainted(false);
        menuButton.setContentAreaFilled(false);
        menuButton.setFont(new Font("Arial", Font.BOLD, 20));
        menuButton.setForeground(Color.WHITE);
        headerPanel.add(menuButton, BorderLayout.WEST);

        JLabel titleLabel = new JLabel("InfraConnect", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 22));
        titleLabel.setForeground(Color.WHITE);
        headerPanel.add(titleLabel, BorderLayout.CENTER);

        // ✅ Profile Circle with Emoji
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

        // Subtitle placed above the grid
        JLabel subtitleLabel = new JLabel("Home - " + currentUser.getRole(), SwingConstants.CENTER);
        subtitleLabel.setFont(new Font("Arial", Font.BOLD, 18));
        centerPanel.add(subtitleLabel, BorderLayout.NORTH);

        // Grid buttons
        JPanel gridPanel = new JPanel(new GridLayout(2, 2, 30, 30));
        gridPanel.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));

        if (currentUser.getRole().equalsIgnoreCase("User")) {
            // ---------- Normal User Buttons ----------
            JButton reportButton = createCircleButton("Report", UIManager.getIcon("OptionPane.informationIcon"));
            JButton trackButton = createCircleButton("Track", UIManager.getIcon("OptionPane.questionIcon"));
            JButton viewButton = createCircleButton("View", UIManager.getIcon("OptionPane.warningIcon"));
            JButton helpButton = createCircleButton("Help", UIManager.getIcon("OptionPane.errorIcon"));

            // Navigation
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

            // ✅ Open ManagePage instead of dialog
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

        JButton logoutButton = new JButton("Logout");
        logoutButton.setFont(new Font("Arial", Font.BOLD, 14));
        logoutButton.addActionListener(e -> {
            new LoginPage().setVisible(true);
            dispose();
        });

        footerPanel.add(logoutButton);
        mainPanel.add(footerPanel, BorderLayout.SOUTH);

        add(mainPanel);
    }

    // Utility method for circle buttons
    private JButton createCircleButton(String text, Icon icon) {
        JButton button = new JButton("<html><center>" + text + "</center></html>", icon);
        button.setHorizontalTextPosition(SwingConstants.CENTER);
        button.setVerticalTextPosition(SwingConstants.BOTTOM);
        button.setPreferredSize(new Dimension(120, 120));
        button.setFocusPainted(false);
        return button;
    }
}





