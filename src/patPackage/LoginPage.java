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

/**
 * LoginPage
 * -----------------------
 * Provides a login interface for InfraConnect.
 * - Users can log in as "User" or "Admin".
 * - Credentials are validated against stored records in "users.txt".
 * - On success: user is redirected to HomePage.
 * - On failure: error message is shown.
 */
public class LoginPage extends JFrame {

    private JComboBox<String> roleDropdown; // Role selector (User/Admin)

    /**
     * Constructor for LoginPage.
     * Builds the full login interface with username, password, role, and navigation options.
     */
    public LoginPage() {
        // Frame settings
        setTitle("InfraConnect - Log-in");
        setSize(400, 550);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null); // Center window on screen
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

        // Role dropdown (User / Admin)
        roleDropdown = new JComboBox<>(new String[]{"User", "Admin"});
        roleDropdown.setMaximumSize(new Dimension(250, 35));
        roleDropdown.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Username input field
        JTextField usernameField = new JTextField();
        usernameField.setMaximumSize(new Dimension(250, 35));
        usernameField.setAlignmentX(Component.CENTER_ALIGNMENT);
        usernameField.setBorder(BorderFactory.createTitledBorder("Username"));

        // Password input field
        JPasswordField passwordField = new JPasswordField();
        passwordField.setMaximumSize(new Dimension(250, 35));
        passwordField.setAlignmentX(Component.CENTER_ALIGNMENT);
        passwordField.setBorder(BorderFactory.createTitledBorder("Password"));

        // Login button
        JButton loginButton = new JButton("Log In");
        loginButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        loginButton.setPreferredSize(new Dimension(100, 40));

        //  Event: Handle login click
        loginButton.addActionListener(e -> {
            String role = (String) roleDropdown.getSelectedItem(); // Selected role
            String username = usernameField.getText().trim();      // Entered username
            String password = String.valueOf(passwordField.getPassword()).trim(); // Entered password

            // Authenticate against users.txt
            User loggedInUser = authenticateUser(username, password, role);

            if (loggedInUser != null) {
                JOptionPane.showMessageDialog(null,
                        "Login Successful as " + loggedInUser.getRole() + "!");
                dispose(); // Close login page
                new HomePage(loggedInUser).setVisible(true); // Redirect to home with user data
            } else {
                JOptionPane.showMessageDialog(null,
                        "Invalid credentials or role!");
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

        // Redirect button to SignUpPage
        JButton signUpRedirectButton = new JButton("Don’t have an account? Sign Up");
        signUpRedirectButton.setFont(new Font("Arial", Font.PLAIN, 13));
        signUpRedirectButton.setBorderPainted(false);
        signUpRedirectButton.setContentAreaFilled(false);
        signUpRedirectButton.setForeground(new Color(50, 100, 200));
        signUpRedirectButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        // On click -> open SignUpPage
        signUpRedirectButton.addActionListener(e -> {
            new SignUpPage().setVisible(true);
            dispose();
        });

        bottomPanel.add(signUpRedirectButton);

        // ---------- Add panels to frame ----------
        add(topPanel, BorderLayout.NORTH);
        add(centerPanel, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);
    }

    /**
     * Authenticate user credentials by checking against "users.txt".
     * 
     * File Format: username,password,name,surname,email,phone,(optional role)
     *
     * @param username entered username
     * @param password entered password
     * @param selectedRole "User" or "Admin"
     * @return User object if credentials & role match, else null
     */
    private User authenticateUser(String username, String password, String selectedRole) {
        try (BufferedReader reader = new BufferedReader(new FileReader("users.txt"))) {
            String line;
            while ((line = reader.readLine()) != null) {
                // Split stored record
                String[] parts = line.split(",");
                if (parts.length >= 6) {
                    String storedUsername = parts[0];
                    String storedPassword = parts[1];
                    String name = parts[2];
                    String surname = parts[3];
                    String email = parts[4];
                    String phone = parts[5];
                    String role = (parts.length == 7) ? parts[6] : "User"; // Default to User

                    // Check match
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

    /**
     * Main method - Launch LoginPage UI.
     */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new LoginPage().setVisible(true);
        });
    }
}



