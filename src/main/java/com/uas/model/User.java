package com.uas.model;

public class User {
    
    // Atribut private - tidak bisa diakses langsung dari luar class
    private int userId;
    private String username;
    private String password;
    private String email;
    
    // Constructor 1: Kosong (untuk membuat object baru)
    public User() {
    }
    
    // Constructor 2: Dengan parameter (untuk set semua data sekaligus)
    public User(int userId, String username, String password, String email) {
        this.userId = userId;
        this.username = username;
        this.password = password;
        this.email = email;
    }
    
    // Getter dan Setter - untuk akses dan ubah data
    
    public int getUserId() {
        return userId;
    }
    
    public void setUserId(int userId) {
        this.userId = userId;
    }
    
    public String getUsername() {
        return username;
    }
    
    public void setUsername(String username) {
        this.username = username;
    }
    
    public String getPassword() {
        return password;
    }
    
    public void setPassword(String password) {
        this.password = password;
    }
    
    public String getEmail() {
        return email;
    }
    
    public void setEmail(String email) {
        this.email = email;
    }
    
    // Method toString untuk mencetak info user
    @Override
    public String toString() {
        return "User: " + username + " (ID: " + userId + ")";
    }
}
