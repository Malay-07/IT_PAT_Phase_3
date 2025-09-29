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
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;

public class LoginPage extends JFrame {

    private JComboBox<String> roleDropdown; // role selector

    public LoginPage() {
        // Frame settings
        setTitle("InfraConnect - Log-in");
        setSize(400, 550);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // ---------- Top panel (App Title + Log-in text) ----------
        JPanel topPanel = new JPanel(new GridLayout(2, 1));
        JLabel appTitle = new JLabel("InfraConnect", SwingConstants.CENTER);
        appTitle.setFont(new Font("Arial", Font.BOLD, 24));

        JLabel loginLabel = new JLabel("Log-in", SwingConstants.CENTER);
        loginLabel.setFont(new Font("Arial", Font.PLAIN, 18));

        topPanel.add(appTitle);
        topPanel.add(loginLabel);

        // ---------- Center panel (login form) ----------
        JPanel centerPanel = new JPanel();
        centerPanel.setLayout(new BoxLayout(centerPanel, BoxLayout.Y_AXIS));
        centerPanel.setBorder(BorderFactory.createEmptyBorder(30, 50, 30, 50));

        // Role dropdown
        roleDropdown = new JComboBox<>(new String[]{"User", "Admin"});
        roleDropdown.setMaximumSize(new Dimension(250, 35));
        roleDropdown.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Username input
        JTextField usernameField = new JTextField();
        usernameField.setMaximumSize(new Dimension(250, 35));
        usernameField.setAlignmentX(Component.CENTER_ALIGNMENT);
        usernameField.setBorder(BorderFactory.createTitledBorder("Username"));

        // Password input
        JPasswordField passwordField = new JPasswordField();
        passwordField.setMaximumSize(new Dimension(250, 35));
        passwordField.setAlignmentX(Component.CENTER_ALIGNMENT);
        passwordField.setBorder(BorderFactory.createTitledBorder("Password"));

        // Login button
        JButton loginButton = new JButton("Log In");
        loginButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        loginButton.setPreferredSize(new Dimension(100, 40));

        loginButton.addActionListener(e -> {
            String role = (String) roleDropdown.getSelectedItem();
            String username = usernameField.getText().trim();
            String password = String.valueOf(passwordField.getPassword()).trim();

            User loggedInUser = authenticateUser(username, password, role);

            if (loggedInUser != null) {
                JOptionPane.showMessageDialog(null, "Login Successful as " + loggedInUser.getRole() + "!");
                dispose(); // close login page
                new HomePage(loggedInUser).setVisible(true); // pass User to HomePage
            } else {
                JOptionPane.showMessageDialog(null, "Invalid credentials or role!");
            }
        });

        // Add components to center panel
        centerPanel.add(roleDropdown);
        centerPanel.add(Box.createRigidArea(new Dimension(0, 15)));
        centerPanel.add(usernameField);
        centerPanel.add(Box.createRigidArea(new Dimension(0, 15)));
        centerPanel.add(passwordField);
        centerPanel.add(Box.createRigidArea(new Dimension(0, 20)));
        centerPanel.add(loginButton);

        // ---------- Bottom panel (Sign Up link) ----------
        JPanel bottomPanel = new JPanel();
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 15, 0));

        JButton signUpRedirectButton = new JButton("Don’t have an account? Sign Up");
        signUpRedirectButton.setFont(new Font("Arial", Font.PLAIN, 13));
        signUpRedirectButton.setBorderPainted(false);
        signUpRedirectButton.setContentAreaFilled(false);
        signUpRedirectButton.setForeground(new Color(50, 100, 200));
        signUpRedirectButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        signUpRedirectButton.addActionListener(e -> {
            new SignUpPage().setVisible(true); // Open SignUpPage
            dispose(); // Close LoginPage
        });

        bottomPanel.add(signUpRedirectButton);

        // ---------- Add panels to frame ----------
        add(topPanel, BorderLayout.NORTH);
        add(centerPanel, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);
    }

    /**
     * Authenticate and return User object if valid, else null.
     */
    private User authenticateUser(String username, String password, String selectedRole) {
        try (BufferedReader reader = new BufferedReader(new FileReader("users.txt"))) {
            String line;
            while ((line = reader.readLine()) != null) {
                // Format: username,password,name,surname,email,phone,(optional role)
                String[] parts = line.split(",");
                if (parts.length >= 6) {
                    String storedUsername = parts[0];
                    String storedPassword = parts[1];
                    String name = parts[2];
                    String surname = parts[3];
                    String email = parts[4];
                    String phone = parts[5];
                    String role = (parts.length == 7) ? parts[6] : "User"; // ✅ auto-assign User if missing

                    if (storedUsername.equals(username) &&
                        storedPassword.equals(password) &&
                        role.equalsIgnoreCase(selectedRole)) {

                        return new User(storedUsername, name, surname, email, phone, role);
                    }
                }
            }
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Error reading user data file!");
            e.printStackTrace();
        }
        return null;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new LoginPage().setVisible(true);
        });
    }
}


