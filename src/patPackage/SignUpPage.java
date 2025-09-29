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
import java.io.FileWriter;
import java.io.IOException;

public class SignUpPage extends JFrame {

    public SignUpPage() {
        // Frame setup
        setTitle("InfraConnect - Sign Up");
        setSize(400, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null); // Center on screen

        // Main container
        JPanel mainPanel = new JPanel(new BorderLayout());

        // ---------- Title ----------
        JLabel titleLabel = new JLabel("InfraConnect", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 28));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));
        mainPanel.add(titleLabel, BorderLayout.NORTH);

        // ---------- Center Form ----------
        JPanel formPanel = new JPanel();
        formPanel.setLayout(new BoxLayout(formPanel, BoxLayout.Y_AXIS));
        formPanel.setBorder(BorderFactory.createEmptyBorder(10, 50, 10, 50));

        // Subtitle
        JLabel subtitleLabel = new JLabel("Sign Up", SwingConstants.CENTER);
        subtitleLabel.setFont(new Font("Arial", Font.BOLD, 18));
        subtitleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        formPanel.add(subtitleLabel);
        formPanel.add(Box.createRigidArea(new Dimension(0, 20)));

        // Profile Icon
        JLabel profileIcon = new JLabel(UIManager.getIcon("OptionPane.informationIcon"));
        profileIcon.setAlignmentX(Component.CENTER_ALIGNMENT);
        formPanel.add(profileIcon);
        formPanel.add(Box.createRigidArea(new Dimension(0, 20)));

        // Input fields
        JTextField nameField = createField("Name");
        JTextField surnameField = createField("Surname");
        JTextField emailField = createField("Email");
        JTextField phoneField = createField("Phone Number");
        JTextField usernameField = createField("Username");
        JPasswordField passwordField = new JPasswordField();
        passwordField.setMaximumSize(new Dimension(250, 30));
        passwordField.setBorder(BorderFactory.createTitledBorder("Password"));

        formPanel.add(nameField);
        formPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        formPanel.add(surnameField);
        formPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        formPanel.add(emailField);
        formPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        formPanel.add(phoneField);
        formPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        formPanel.add(usernameField);
        formPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        formPanel.add(passwordField);
        formPanel.add(Box.createRigidArea(new Dimension(0, 20)));

        // ---------- Buttons ----------
        JButton signUpButton = new JButton("Sign Up");
        signUpButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        signUpButton.setPreferredSize(new Dimension(150, 40));
        signUpButton.setMaximumSize(new Dimension(200, 40));
        signUpButton.setFont(new Font("Arial", Font.BOLD, 14));

        signUpButton.addActionListener(e -> {
            String name = nameField.getText().trim();
            String surname = surnameField.getText().trim();
            String email = emailField.getText().trim();
            String phone = phoneField.getText().trim();
            String username = usernameField.getText().trim();
            String password = new String(passwordField.getPassword());

            if (username.isEmpty() || password.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Username and password are required!");
                return;
            }

            // ✅ Save user details to a file
            try (FileWriter writer = new FileWriter("users.txt", true)) {
                writer.write(username + "," + password + "," + name + "," + surname + "," + email + "," + phone + "\n");
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this, "Error saving user data!");
                ex.printStackTrace();
                return;
            }

            JOptionPane.showMessageDialog(this, "Sign Up Successful! You can log in now.");
            new LoginPage().setVisible(true);
            dispose();
        });

        formPanel.add(signUpButton);

        // ✅ Always visible Login Redirect
        JButton loginRedirectButton = new JButton("Already have an account? Log In");
        loginRedirectButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        loginRedirectButton.setFont(new Font("Arial", Font.PLAIN, 13));
        loginRedirectButton.setBorderPainted(false);
        loginRedirectButton.setContentAreaFilled(false);
        loginRedirectButton.setForeground(new Color(50, 100, 200));
        loginRedirectButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        loginRedirectButton.addActionListener(e -> {
            new LoginPage().setVisible(true);
            dispose();
        });

        formPanel.add(Box.createRigidArea(new Dimension(0, 15)));
        formPanel.add(loginRedirectButton);

        mainPanel.add(formPanel, BorderLayout.CENTER);

        // Add to frame
        add(mainPanel);
    }

    // Helper method for input fields with titles
    private JTextField createField(String title) {
        JTextField field = new JTextField();
        field.setMaximumSize(new Dimension(250, 30));
        field.setBorder(BorderFactory.createTitledBorder(title));
        return field;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new SignUpPage().setVisible(true);
        });
    }
}





    

