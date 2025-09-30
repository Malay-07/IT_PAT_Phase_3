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

/**
 * ManagePage
 * -----------------------
 * This page is accessible only to Admin users.
 * It allows the current admin to create and save new admin accounts.
 * New admins are stored in `users.txt` with role "Admin".
 */
public class ManagePage extends JFrame {

    private User currentUser; // The currently logged-in admin

    /**
     * Constructor for ManagePage.
     *
     * @param user The currently logged-in admin user (passed from HomePage).
     */
    public ManagePage(User user) {
        this.currentUser = user;

        // ---------- Frame setup ----------
        setTitle("InfraConnect - Manage Admins");
        setSize(420, 550); // Phone-friendly window size
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null); // Center on screen
        setLayout(new BorderLayout());

        // ---------- Header (Title + Profile Icon) ----------
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(50, 150, 250));
        headerPanel.setPreferredSize(new Dimension(420, 70));

        // Title label
        JLabel titleLabel = new JLabel("Manage Admins", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 22));
        titleLabel.setForeground(Color.WHITE);
        headerPanel.add(titleLabel, BorderLayout.CENTER);

        // Profile icon (circle with emoji)
        JPanel circlePanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                g.setColor(Color.WHITE);
                g.fillOval(0, 0, getWidth(), getHeight()); // Draw white circle
            }
        };
        circlePanel.setPreferredSize(new Dimension(50, 50));
        circlePanel.setLayout(new BorderLayout());

        JLabel profileLabel = new JLabel("👤", SwingConstants.CENTER);
        profileLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 22));
        profileLabel.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        circlePanel.add(profileLabel, BorderLayout.CENTER);

        // Clicking the circle → open ProfilePage
        circlePanel.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                dispose();
                new ProfilePage(currentUser).setVisible(true);
            }
        });

        headerPanel.add(circlePanel, BorderLayout.EAST);
        add(headerPanel, BorderLayout.NORTH);

        // ---------- Center panel (Admin creation form) ----------
        JPanel centerPanel = new JPanel();
        centerPanel.setLayout(new BoxLayout(centerPanel, BoxLayout.Y_AXIS));
        centerPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Instruction label
        JLabel instructionLabel = new JLabel("Add New Admin");
        instructionLabel.setFont(new Font("Arial", Font.BOLD, 16));
        instructionLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        centerPanel.add(instructionLabel);
        centerPanel.add(Box.createRigidArea(new Dimension(0, 15)));

        // Input fields for admin details
        JTextField usernameField = new JTextField();
        usernameField.setMaximumSize(new Dimension(250, 35));
        usernameField.setBorder(BorderFactory.createTitledBorder("Username"));
        centerPanel.add(usernameField);
        centerPanel.add(Box.createRigidArea(new Dimension(0, 10)));

        JPasswordField passwordField = new JPasswordField();
        passwordField.setMaximumSize(new Dimension(250, 35));
        passwordField.setBorder(BorderFactory.createTitledBorder("Password"));
        centerPanel.add(passwordField);
        centerPanel.add(Box.createRigidArea(new Dimension(0, 10)));

        JTextField nameField = new JTextField();
        nameField.setMaximumSize(new Dimension(250, 35));
        nameField.setBorder(BorderFactory.createTitledBorder("First Name"));
        centerPanel.add(nameField);
        centerPanel.add(Box.createRigidArea(new Dimension(0, 10)));

        JTextField surnameField = new JTextField();
        surnameField.setMaximumSize(new Dimension(250, 35));
        surnameField.setBorder(BorderFactory.createTitledBorder("Surname"));
        centerPanel.add(surnameField);
        centerPanel.add(Box.createRigidArea(new Dimension(0, 10)));

        JTextField emailField = new JTextField();
        emailField.setMaximumSize(new Dimension(250, 35));
        emailField.setBorder(BorderFactory.createTitledBorder("Email"));
        centerPanel.add(emailField);
        centerPanel.add(Box.createRigidArea(new Dimension(0, 10)));

        JTextField phoneField = new JTextField();
        phoneField.setMaximumSize(new Dimension(250, 35));
        phoneField.setBorder(BorderFactory.createTitledBorder("Phone"));
        centerPanel.add(phoneField);
        centerPanel.add(Box.createRigidArea(new Dimension(0, 15)));

        // Add Admin button
        JButton addAdminButton = new JButton("Add Admin");
        addAdminButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        addAdminButton.setMaximumSize(new Dimension(200, 40));

        // When clicked → validate inputs, then save new admin
        addAdminButton.addActionListener(e -> {
            String username = usernameField.getText().trim();
            String password = new String(passwordField.getPassword()).trim();
            String name = nameField.getText().trim();
            String surname = surnameField.getText().trim();
            String email = emailField.getText().trim();
            String phone = phoneField.getText().trim();

            // Check if all fields are filled
            if (username.isEmpty() || password.isEmpty() || name.isEmpty() ||
                surname.isEmpty() || email.isEmpty() || phone.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please fill all fields.",
                        "Warning", JOptionPane.WARNING_MESSAGE);
                return;
            }

            // Save admin to file
            if (saveAdminToFile(username, password, name, surname, email, phone)) {
                JOptionPane.showMessageDialog(this, "New Admin added successfully!",
                        "Success", JOptionPane.INFORMATION_MESSAGE);

                // Clear fields after success
                usernameField.setText("");
                passwordField.setText("");
                nameField.setText("");
                surnameField.setText("");
                emailField.setText("");
                phoneField.setText("");
            }
        });

        centerPanel.add(addAdminButton);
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
     * Saves a new admin into `users.txt`.
     * Checks for duplicate usernames before saving.
     *
     * @param username The new admin's username
     * @param password The new admin's password
     * @param name     First name
     * @param surname  Last name
     * @param email    Email
     * @param phone    Phone number
     * @return true if the admin was successfully added, false otherwise
     */
    private boolean saveAdminToFile(String username, String password, String name,
                                 String surname, String email, String phone) {
        File file = new File("users.txt");

        try {
            // ---------- Step 1: Check if username already exists ----------
            if (file.exists()) {
                BufferedReader reader = new BufferedReader(new FileReader(file));
                String line;
                while ((line = reader.readLine()) != null) {
                    String[] parts = line.split(",");
                    if (parts.length > 0 && parts[0].equalsIgnoreCase(username)) {
                        JOptionPane.showMessageDialog(this,
                                "Username already exists. Choose another.",
                                "Error", JOptionPane.ERROR_MESSAGE);
                        reader.close();
                        return false;
                    }
                }
                reader.close();
            }

            // ---------- Step 2: Append new admin entry ----------
            try (FileWriter writer = new FileWriter(file, true)) {
                writer.write(username + "," + password + "," + name + "," +
                        surname + "," + email + "," + phone + ",Admin\n");
            }

            return true;
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this,
                    "Error saving admin: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }
}





