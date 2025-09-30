/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package patPackage;

/**
 *
 * @author malay
 */
/**
 * User
 * -----------------------
 * Represents a user in the InfraConnect system.
 * Stores personal details (username, name, surname, email, phone) 
 * along with the role (e.g., "User" or "Admin").
 */
public class User {
    private String username; // Unique identifier for the user (login name)
    private String name;     // First name
    private String surname;  // Last name
    private String email;    // Contact email
    private String phone;    // Contact phone number
    private String role;     // Role of the user ("User" or "Admin")

    /**
     * Constructor for User.
     *
     * @param username Unique username (used for login).
     * @param name     First name of the user.
     * @param surname  Last name of the user.
     * @param email    Email address of the user.
     * @param phone    Phone number of the user.
     * @param role     Role of the user (e.g., "User" or "Admin").
     */
    public User(String username, String name, String surname, String email, String phone, String role) {
        this.username = username;
        this.name = name;
        this.surname = surname;
        this.email = email;
        this.phone = phone;
        this.role = role;
    }

    // ---------- Getters ----------

    /**
     * @return the username of the user.
     */
    public String getUsername() { return username; }

    /**
     * @return the first name of the user.
     */
    public String getName() { return name; }

    /**
     * @return the last name (surname) of the user.
     */
    public String getSurname() { return surname; }

    /**
     * @return the email address of the user.
     */
    public String getEmail() { return email; }

    /**
     * @return the phone number of the user.
     */
    public String getPhone() { return phone; }

    /**
     * @return the role of the user (e.g., "User" or "Admin").
     */
    public String getRole() { return role; }

    // ---------- Setters (only for editable fields) ----------

    /**
     * Updates the user's first name.
     * @param name new first name
     */
    public void setName(String name) { this.name = name; }

    /**
     * Updates the user's last name (surname).
     * @param surname new last name
     */
    public void setSurname(String surname) { this.surname = surname; }

    /**
     * Updates the user's email.
     * @param email new email address
     */
    public void setEmail(String email) { this.email = email; }

    /**
     * Updates the user's phone number.
     * @param phone new phone number
     */
    public void setPhone(String phone) { this.phone = phone; }

    // ---------- Utility ----------

    /**
     * Returns a formatted string with the user's full name, username, and role.
     * @return a string representing the user in the format:
     *         "FirstName LastName (username) - Role: role"
     */
    @Override
    public String toString() {
        return name + " " + surname + " (" + username + ") - Role: " + role;
    }
}



