/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package patPackage;

/**
 *
 * @author malay
 */
public class User {
    private String username;
    private String name;
    private String surname;
    private String email;
    private String phone;
    private String role; // ✅ new field

    // Constructor
    public User(String username, String name, String surname, String email, String phone, String role) {
        this.username = username;
        this.name = name;
        this.surname = surname;
        this.email = email;
        this.phone = phone;
        this.role = role;
    }

    // Getters
    public String getUsername() { return username; }
    public String getName() { return name; }
    public String getSurname() { return surname; }
    public String getEmail() { return email; }
    public String getPhone() { return phone; }
    public String getRole() { return role; } // ✅ getter for role
    
    public void setName(String name) { this.name = name; }
public void setSurname(String surname) { this.surname = surname; }
public void setEmail(String email) { this.email = email; }
public void setPhone(String phone) { this.phone = phone; }


    @Override
    public String toString() {
        return name + " " + surname + " (" + username + ") - Role: " + role;
    }
}


