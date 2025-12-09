package com.uas.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import com.uas.model.User;
import com.uas.util.DatabaseConnection;

public class UserDAO {
    
    public boolean register(String username, String password, String email) {
        // Query SQL untuk insert data
        String sql = "INSERT INTO users (username, password_hash, email) VALUES (?, ?, ?)";
        
        try {
            // Buka koneksi
            Connection conn = DatabaseConnection.getConnection();
            
            // Buat prepared statement (untuk keamanan dari SQL injection)
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, username);
            ps.setString(2, password);
            ps.setString(3, email);
            
            // Eksekusi query
            int result = ps.executeUpdate();
            
            // Tutup koneksi
            ps.close();
            conn.close();
            
            // Return true jika berhasil insert
            return result > 0;
            
        } catch (Exception e) {
            System.out.println("Error registrasi: " + e.getMessage());
            return false;
        }
    }
    
    public User login(String username, String password) {
        // Query SQL untuk select data
        String sql = "SELECT * FROM users WHERE username = ? AND password_hash = ?";
        
        try {
            Connection conn = DatabaseConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, username);
            ps.setString(2, password);
            
            // Eksekusi query dan ambil hasilnya
            ResultSet rs = ps.executeQuery();
            
            // Jika data ditemukan
            if (rs.next()) {
                // Buat object User dari hasil query
                User user = new User();
                user.setUserId(rs.getInt("user_id"));
                user.setUsername(rs.getString("username"));
                user.setPassword(rs.getString("password_hash"));
                user.setEmail(rs.getString("email"));
                
                // Tutup koneksi
                rs.close();
                ps.close();
                conn.close();
                
                return user;
            }
            
            // Tutup koneksi jika data tidak ditemukan
            rs.close();
            ps.close();
            conn.close();
            
        } catch (Exception e) {
            System.out.println("Error login: " + e.getMessage());
        }
        
        return null; // Login gagal
    }
    
    public boolean isUsernameExist(String username) {
        String sql = "SELECT COUNT(*) FROM users WHERE username = ?";
        
        try {
            Connection conn = DatabaseConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, username);
            
            ResultSet rs = ps.executeQuery();
            
            if (rs.next()) {
                int count = rs.getInt(1);
                
                rs.close();
                ps.close();
                conn.close();
                
                return count > 0; // True jika username sudah ada
            }
            
            rs.close();
            ps.close();
            conn.close();
            
        } catch (Exception e) {
            System.out.println("Error cek username: " + e.getMessage());
        }
        
        return false;
    }
}