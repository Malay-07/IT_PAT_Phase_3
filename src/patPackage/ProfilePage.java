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

public class ProfilePage extends JFrame {
    private User currentUser; // ✅ store the logged-in user

    public ProfilePage(User user) {
        this.currentUser = user;

        // Frame setup
        setTitle("InfraConnect - Profile");
        setSize(400, 700); // Phone-friendly size
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null); // Center on screen

        // Main container
        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BorderLayout());

        // Header
        JLabel titleLabel = new JLabel("My Profile", JLabel.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 22));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(15, 0, 15, 0));
        mainPanel.add(titleLabel, BorderLayout.NORTH);

        // Center panel content
        JPanel centerPanel = new JPanel();
        centerPanel.setLayout(new BoxLayout(centerPanel, BoxLayout.Y_AXIS));
        centerPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // User Info
        JLabel nameLabel = new JLabel("👤 Name: " + currentUser.getName() + " " + currentUser.getSurname());
        nameLabel.setFont(new Font("Arial", Font.PLAIN, 16));
        nameLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel emailLabel = new JLabel("📧 Email: " + currentUser.getEmail());
        emailLabel.setFont(new Font("Arial", Font.PLAIN, 16));
        emailLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel phoneLabel = new JLabel("📱 Phone: " + currentUser.getPhone());
        phoneLabel.setFont(new Font("Arial", Font.PLAIN, 16));
        phoneLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        centerPanel.add(nameLabel);
        centerPanel.add(Box.createRigidArea(new Dimension(0, 15)));
        centerPanel.add(emailLabel);
        centerPanel.add(Box.createRigidArea(new Dimension(0, 15)));
        centerPanel.add(phoneLabel);
        centerPanel.add(Box.createRigidArea(new Dimension(0, 30)));

        // Edit Profile Button
        JButton editButton = new JButton("Edit Profile");
        editButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        editButton.setMaximumSize(new Dimension(200, 40));
        editButton.addActionListener(e -> openEditProfileDialog(nameLabel, emailLabel, phoneLabel));
        centerPanel.add(editButton);

        mainPanel.add(centerPanel, BorderLayout.CENTER);

        // Back Button
        JButton backButton = new JButton("← Back to Home");
        backButton.setFont(new Font("Arial", Font.PLAIN, 16));
        backButton.addActionListener(e -> {
            new HomePage(currentUser).setVisible(true); // ✅ go back with same user
            dispose();
        });
        mainPanel.add(backButton, BorderLayout.SOUTH);

        add(mainPanel);
    }

    // ✅ Dialog to edit profile
    private void openEditProfileDialog(JLabel nameLabel, JLabel emailLabel, JLabel phoneLabel) {
        JTextField nameField = new JTextField(currentUser.getName());
        JTextField surnameField = new JTextField(currentUser.getSurname());
        JTextField emailField = new JTextField(currentUser.getEmail());
        JTextField phoneField = new JTextField(currentUser.getPhone());

        JPanel panel = new JPanel(new GridLayout(4, 2, 10, 10));
        panel.add(new JLabel("First Name:"));
        panel.add(nameField);
        panel.add(new JLabel("Surname:"));
        panel.add(surnameField);
        panel.add(new JLabel("Email:"));
        panel.add(emailField);
        panel.add(new JLabel("Phone:"));
        panel.add(phoneField);

        int result = JOptionPane.showConfirmDialog(this, panel, "Edit Profile",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (result == JOptionPane.OK_OPTION) {
            String newName = nameField.getText().trim();
            String newSurname = surnameField.getText().trim();
            String newEmail = emailField.getText().trim();
            String newPhone = phoneField.getText().trim();

            if (newName.isEmpty() || newSurname.isEmpty() || newEmail.isEmpty() || newPhone.isEmpty()) {
                JOptionPane.showMessageDialog(this, "All fields are required!", "Warning", JOptionPane.WARNING_MESSAGE);
                return;
            }

            // ✅ Update user object
            currentUser.setName(newName);
            currentUser.setSurname(newSurname);
            currentUser.setEmail(newEmail);
            currentUser.setPhone(newPhone);

            // ✅ Update labels on profile page
            nameLabel.setText("👤 Name: " + newName + " " + newSurname);
            emailLabel.setText("📧 Email: " + newEmail);
            phoneLabel.setText("📱 Phone: " + newPhone);

            // ✅ Update users.txt safely
            updateUserInFile(currentUser.getUsername(), newName, newSurname, newEmail, newPhone);

            JOptionPane.showMessageDialog(this, "Profile updated successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    // ✅ Safely update user in users.txt
    private void updateUserInFile(String username, String newName, String newSurname, String newEmail, String newPhone) {
        File inputFile = new File("users.txt");
        File tempFile = new File("users_temp.txt");

        try (BufferedReader reader = new BufferedReader(new FileReader(inputFile));
             PrintWriter writer = new PrintWriter(new FileWriter(tempFile))) {

            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");

                if (parts[0].equals(username)) {
                    // Ensure role exists
                    String password = (parts.length > 1) ? parts[1] : "";
                    String role = (parts.length > 6) ? parts[6] : "User";

                    // overwrite line with updated details
                    writer.println(username + "," + password + "," +
                            newName + "," + newSurname + "," +
                            newEmail + "," + newPhone + "," + role);
                } else {
                    writer.println(line);
                }
            }
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Error updating user: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }

        // Replace old file with updated one
        if (!inputFile.delete() || !tempFile.renameTo(inputFile)) {
            JOptionPane.showMessageDialog(this, "Error finalizing user update.",
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}





