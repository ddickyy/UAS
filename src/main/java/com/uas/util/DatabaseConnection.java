package com.uas.util;

import java.sql.Connection;
import java.sql.DriverManager;

public class DatabaseConnection {
    
    // Informasi database - GANTI sesuai setting MySQL kamu
    private static final String URL = "jdbc:mysql://localhost:3306/todolist_db";
    private static final String USERNAME = "root";
    private static final String PASSWORD = ""; // Isi dengan password MySQL kamu
    
    public static Connection getConnection() {
        try {
            // Load driver MySQL
            Class.forName("com.mysql.cj.jdbc.Driver");
            
            // Buat koneksi ke database
            Connection conn = DriverManager.getConnection(URL, USERNAME, PASSWORD);
            System.out.println("✓ Koneksi database berhasil!");
            return conn;
            
        } catch (Exception e) {
            System.out.println("✗ Koneksi database gagal!");
            System.out.println("Error: " + e.getMessage());
            return null;
        }
    }
    
    public static void main(String[] args) {
        Connection conn = getConnection();
        if (conn != null) {
            System.out.println("Database siap digunakan!");
        }
    }
}
