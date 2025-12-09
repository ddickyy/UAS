package com.uas;

import com.uas.dao.UserDAO;
import com.uas.model.User;
import com.uas.view.MainWindow;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class LoginWindow extends JFrame {

    // Komponen GUI
    private JTextField txtUsername;
    private JPasswordField txtPassword;
    private JTextField txtEmail;
    private JButton btnLogin;
    private JButton btnRegister;
    private JButton btnSwitch;

    // Database
    private UserDAO userDAO;

    // Mode: true = login, false = register
    private boolean isLoginMode = true;

    public LoginWindow() {
        // Inisialisasi database
        userDAO = new UserDAO();

        // Setup window
        setTitle("To-Do List - Login");
        setSize(400, 300);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null); // Tampil di tengah layar

        // Buat komponen GUI
        createComponents();

        // Tampilkan window
        setVisible(true);
    }

    private void createComponents() {
        // Panel utama
        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 40, 20, 40));

        // Judul
        JLabel lblTitle = new JLabel("TO-DO LIST APP");
        lblTitle.setFont(new Font("Arial", Font.BOLD, 24));
        lblTitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        mainPanel.add(lblTitle);
        mainPanel.add(Box.createRigidArea(new Dimension(0, 20)));

        // Username
        JPanel panelUsername = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panelUsername.add(new JLabel("Username:"));
        txtUsername = new JTextField(20);
        panelUsername.add(txtUsername);
        mainPanel.add(panelUsername);

        // Password
        JPanel panelPassword = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panelPassword.add(new JLabel("Password:  "));
        txtPassword = new JPasswordField(20);
        panelPassword.add(txtPassword);
        mainPanel.add(panelPassword);

        // Email (untuk register)
        JPanel panelEmail = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panelEmail.add(new JLabel("Email:        "));
        txtEmail = new JTextField(20);
        panelEmail.add(txtEmail);
        panelEmail.setVisible(false); // Sembunyikan dulu
        mainPanel.add(panelEmail);

        mainPanel.add(Box.createRigidArea(new Dimension(0, 20)));

        // Tombol Login
        btnLogin = new JButton("LOGIN");
        btnLogin.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnLogin.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                handleLogin();
            }
        });
        mainPanel.add(btnLogin);

        // Tombol Register
        btnRegister = new JButton("REGISTER");
        btnRegister.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnRegister.setVisible(false);
        btnRegister.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                handleRegister();
            }
        });
        mainPanel.add(btnRegister);

        mainPanel.add(Box.createRigidArea(new Dimension(0, 10)));

        // Tombol Switch Mode
        btnSwitch = new JButton("Belum punya akun? Daftar di sini");
        btnSwitch.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnSwitch.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                switchMode(panelEmail);
            }
        });
        mainPanel.add(btnSwitch);

        // Tambahkan panel ke window
        add(mainPanel);
    }

    private void switchMode(JPanel panelEmail) {
        isLoginMode = !isLoginMode;

        if (isLoginMode) {
            // Mode Login
            setTitle("To-Do List - Login");
            panelEmail.setVisible(false);
            btnLogin.setVisible(true);
            btnRegister.setVisible(false);
            btnSwitch.setText("Belum punya akun? Daftar di sini");
        } else {
            // Mode Register
            setTitle("To-Do List - Register");
            panelEmail.setVisible(true);
            btnLogin.setVisible(false);
            btnRegister.setVisible(true);
            btnSwitch.setText("Sudah punya akun? Login di sini");
        }

        // Clear semua field
        txtUsername.setText("");
        txtPassword.setText("");
        txtEmail.setText("");
    }

    private void handleLogin() {
        String username = txtUsername.getText();
        String password = new String(txtPassword.getPassword());

        // Validasi input kosong
        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Username dan Password tidak boleh kosong!",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Coba login
        User user = userDAO.login(username, password);

        if (user != null) {
            // Login berhasil
            JOptionPane.showMessageDialog(this,
                    "Login berhasil! Selamat datang " + user.getUsername(),
                    "Sukses",
                    JOptionPane.INFORMATION_MESSAGE);

            // Tutup window login
            dispose();

            // Buka window utama
            new MainWindow(user);

        } else {
            // Login gagal
            JOptionPane.showMessageDialog(this,
                    "Username atau Password salah!",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleRegister() {
        String username = txtUsername.getText();
        String password = new String(txtPassword.getPassword());
        String email = txtEmail.getText();

        // Validasi input kosong
        if (username.isEmpty() || password.isEmpty() || email.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Semua field harus diisi!",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Validasi panjang password
        if (password.length() < 6) {
            JOptionPane.showMessageDialog(this,
                    "Password minimal 6 karakter!",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Cek apakah username sudah ada
        if (userDAO.isUsernameExist(username)) {
            JOptionPane.showMessageDialog(this,
                    "Username sudah digunakan!",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Coba register
        boolean success = userDAO.register(username, password, email);

        if (success) {
            // Register berhasil
            JOptionPane.showMessageDialog(this,
                    "Registrasi berhasil! Silakan login.",
                    "Sukses",
                    JOptionPane.INFORMATION_MESSAGE);

            // Kembali ke mode login
            JPanel panelEmail = (JPanel) txtEmail.getParent();
            switchMode(panelEmail);

        } else {
            // Register gagal
            JOptionPane.showMessageDialog(this,
                    "Registrasi gagal!",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        // Jalankan GUI di thread yang benar
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                new LoginWindow();
            }
        });
    }
}
