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

public class ManagePage extends JFrame {

    private User currentUser; // ✅ keep logged-in admin

    public ManagePage(User user) {
        this.currentUser = user;

        // Frame setup
        setTitle("InfraConnect - Manage Admins");
        setSize(420, 550); // slightly bigger
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // ---------- Header ----------
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(50, 150, 250));
        headerPanel.setPreferredSize(new Dimension(420, 70));

        // App Title
        JLabel titleLabel = new JLabel("Manage Admins", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 22));
        titleLabel.setForeground(Color.WHITE);
        headerPanel.add(titleLabel, BorderLayout.CENTER);

        // ✅ Profile Circle with Emoji
        JPanel circlePanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                g.setColor(Color.WHITE); // circle background
                g.fillOval(0, 0, getWidth(), getHeight());
            }
        };
        circlePanel.setPreferredSize(new Dimension(50, 50));
        circlePanel.setLayout(new BorderLayout());

        // Emoji Label
        JLabel profileLabel = new JLabel("👤", SwingConstants.CENTER);
        profileLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 22));
        profileLabel.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        circlePanel.add(profileLabel, BorderLayout.CENTER);

        // Click event
        circlePanel.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                dispose();
                new ProfilePage(currentUser).setVisible(true);
            }
        });

        headerPanel.add(circlePanel, BorderLayout.EAST);
        add(headerPanel, BorderLayout.NORTH);

        // ---------- Center panel ----------
        JPanel centerPanel = new JPanel();
        centerPanel.setLayout(new BoxLayout(centerPanel, BoxLayout.Y_AXIS));
        centerPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel instructionLabel = new JLabel("Add New Admin");
        instructionLabel.setFont(new Font("Arial", Font.BOLD, 16));
        instructionLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        centerPanel.add(instructionLabel);
        centerPanel.add(Box.createRigidArea(new Dimension(0, 15)));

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

        JButton addAdminButton = new JButton("Add Admin");
        addAdminButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        addAdminButton.setMaximumSize(new Dimension(200, 40));

        addAdminButton.addActionListener(e -> {
            String username = usernameField.getText().trim();
            String password = new String(passwordField.getPassword()).trim();
            String name = nameField.getText().trim();
            String surname = surnameField.getText().trim();
            String email = emailField.getText().trim();
            String phone = phoneField.getText().trim();

            if (username.isEmpty() || password.isEmpty() || name.isEmpty() ||
                surname.isEmpty() || email.isEmpty() || phone.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please fill all fields.", "Warning", JOptionPane.WARNING_MESSAGE);
                return;
            }

            // ✅ Save new admin
            if (saveAdminToFile(username, password, name, surname, email, phone)) {
                JOptionPane.showMessageDialog(this, "New Admin added successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);

                // Clear fields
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

    // ✅ Save new admin to users.txt with duplicate check
    private boolean saveAdminToFile(String username, String password, String name,
                                 String surname, String email, String phone) {
        File file = new File("users.txt");

        try {
            // First check if username already exists
            if (file.exists()) {
                BufferedReader reader = new BufferedReader(new FileReader(file));
                String line;
                while ((line = reader.readLine()) != null) {
                    String[] parts = line.split(",");
                    if (parts.length > 0 && parts[0].equalsIgnoreCase(username)) {
                        JOptionPane.showMessageDialog(this, "Username already exists. Choose another.", "Error", JOptionPane.ERROR_MESSAGE);
                        reader.close();
                        return false;
                    }
                }
                reader.close();
            }

            // Append new admin
            try (FileWriter writer = new FileWriter(file, true)) {
                writer.write(username + "," + password + "," + name + "," + surname + "," + email + "," + phone + ",Admin\n");
            }

            return true;
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Error saving admin: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }
}






