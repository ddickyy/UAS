package com.uas.view;

import com.uas.dao.TaskDAO;
import com.uas.dao.CategoryDAO;
import com.uas.model.User;
import com.uas.model.Task;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.sql.Date;
import java.util.ArrayList;

public class MainWindow extends JFrame {

    // Data user yang login
    private User currentUser;

    // Database
    private TaskDAO taskDAO;
    private CategoryDAO categoryDAO;

    // Komponen GUI
    private JTable taskTable;
    private DefaultTableModel tableModel;
    private JComboBox<String> cmbFilter;
    private JButton btnAdd, btnEdit, btnDelete, btnRefresh;

    public MainWindow(User user) {
        this.currentUser = user;
        this.taskDAO = new TaskDAO();
        this.categoryDAO = new CategoryDAO();

        // Setup window
        setTitle("To-Do List - " + user.getUsername());
        setSize(900, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // Buat komponen
        createComponents();

        // Load data
        loadTasks();

        // Tampilkan window
        setVisible(true);
    }

    private void createComponents() {
        // Panel utama
        setLayout(new BorderLayout(10, 10));

        // === PANEL ATAS (Header + Filter) ===
        JPanel topPanel = new JPanel(new BorderLayout());

        // Header
        JLabel lblTitle = new JLabel("DAFTAR TUGAS SAYA");
        lblTitle.setFont(new Font("Arial", Font.BOLD, 20));
        lblTitle.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        topPanel.add(lblTitle, BorderLayout.NORTH);

        // Filter
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        filterPanel.add(new JLabel("Filter Status:"));

        String[] filterOptions = { "Semua", "Pending", "In Progress", "Completed" };
        cmbFilter = new JComboBox<>(filterOptions);
        cmbFilter.addActionListener(e -> filterTasks());
        filterPanel.add(cmbFilter);

        topPanel.add(filterPanel, BorderLayout.CENTER);
        add(topPanel, BorderLayout.NORTH);

        // === PANEL TENGAH (Tabel) ===
        String[] columnNames = { "ID", "Judul", "Deskripsi", "Tanggal", "Status", "Prioritas" };
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Tidak bisa edit langsung di tabel
            }
        };

        taskTable = new JTable(tableModel);
        taskTable.setRowHeight(25);
        taskTable.getColumnModel().getColumn(0).setPreferredWidth(50);
        taskTable.getColumnModel().getColumn(1).setPreferredWidth(150);
        taskTable.getColumnModel().getColumn(2).setPreferredWidth(200);

        JScrollPane scrollPane = new JScrollPane(taskTable);
        add(scrollPane, BorderLayout.CENTER);

        // === PANEL BAWAH (Tombol) ===
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));

        // Tombol Tambah
        btnAdd = new JButton("Tambah Task");
        btnAdd.setBackground(new Color(46, 204, 113));
        btnAdd.setForeground(Color.WHITE);
        btnAdd.addActionListener(e -> showAddTaskDialog());
        buttonPanel.add(btnAdd);

        // Tombol Edit
        btnEdit = new JButton("Edit Task");
        btnEdit.setBackground(new Color(52, 152, 219));
        btnEdit.setForeground(Color.WHITE);
        btnEdit.addActionListener(e -> showEditTaskDialog());
        buttonPanel.add(btnEdit);

        // Tombol Delete
        btnDelete = new JButton("Hapus Task");
        btnDelete.setBackground(new Color(231, 76, 60));
        btnDelete.setForeground(Color.WHITE);
        btnDelete.addActionListener(e -> deleteTask());
        buttonPanel.add(btnDelete);

        // Tombol Refresh
        btnRefresh = new JButton("Refresh");
        btnRefresh.addActionListener(e -> loadTasks());
        buttonPanel.add(btnRefresh);

        add(buttonPanel, BorderLayout.SOUTH);
    }

    private void loadTasks() {
        // Clear tabel
        tableModel.setRowCount(0);

        // Ambil data dari database
        ArrayList<Task> tasks = taskDAO.getAllTasksByUser(currentUser.getUserId());

        // Masukkan ke tabel
        for (Task task : tasks) {
            Object[] row = {
                    task.getTaskId(),
                    task.getTitle(),
                    task.getDescription(),
                    task.getDueDate(),
                    task.getStatus(),
                    task.getPriority()
            };
            tableModel.addRow(row);
        }
    }

    private void filterTasks() {
        tableModel.setRowCount(0);

        String selectedFilter = (String) cmbFilter.getSelectedItem();
        ArrayList<Task> tasks;

        if (selectedFilter.equals("Semua")) {
            tasks = taskDAO.getAllTasksByUser(currentUser.getUserId());
        } else {
            tasks = taskDAO.getTasksByStatus(currentUser.getUserId(), selectedFilter);
        }

        for (Task task : tasks) {
            Object[] row = {
                    task.getTaskId(),
                    task.getTitle(),
                    task.getDescription(),
                    task.getDueDate(),
                    task.getStatus(),
                    task.getPriority()
            };
            tableModel.addRow(row);
        }
    }

    private void showAddTaskDialog() {
        // Buat dialog
        JDialog dialog = new JDialog(this, "Tambah Task Baru", true);
        dialog.setSize(400, 400);
        dialog.setLocationRelativeTo(this);

        // Panel form
        JPanel formPanel = new JPanel(new GridLayout(7, 2, 5, 10));
        formPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Field Judul
        formPanel.add(new JLabel("Judul:"));
        JTextField txtTitle = new JTextField();
        formPanel.add(txtTitle);

        // Field Deskripsi
        formPanel.add(new JLabel("Deskripsi:"));
        JTextArea txtDesc = new JTextArea(3, 20);
        JScrollPane scrollDesc = new JScrollPane(txtDesc);
        formPanel.add(scrollDesc);

        // Field Tanggal
        formPanel.add(new JLabel("Tanggal (YYYY-MM-DD):"));
        JTextField txtDate = new JTextField();
        formPanel.add(txtDate);

        // ComboBox Status
        formPanel.add(new JLabel("Status:"));
        JComboBox<String> cmbStatus = new JComboBox<>(new String[] { "Pending", "In Progress", "Completed" });
        formPanel.add(cmbStatus);

        // ComboBox Priority
        formPanel.add(new JLabel("Prioritas:"));
        JComboBox<String> cmbPriority = new JComboBox<>(new String[] { "High", "Medium", "Low" });
        formPanel.add(cmbPriority);

        // Tombol Simpan
        JButton btnSave = new JButton("Simpan");
        btnSave.addActionListener(e -> {
            String title = txtTitle.getText();
            String desc = txtDesc.getText();
            String dateStr = txtDate.getText();
            String status = (String) cmbStatus.getSelectedItem();
            String priority = (String) cmbPriority.getSelectedItem();

            // Validasi
            if (title.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "Judul tidak boleh kosong!");
                return;
            }

            // Parse tanggal
            Date date = null;
            if (!dateStr.isEmpty()) {
                try {
                    date = Date.valueOf(dateStr);
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(dialog, "Format tanggal salah! Gunakan YYYY-MM-DD");
                    return;
                }
            }

            // Buat object task
            Task newTask = new Task();
            newTask.setUserId(currentUser.getUserId());
            newTask.setTitle(title);
            newTask.setDescription(desc);
            newTask.setDueDate(date);
            newTask.setStatus(status);
            newTask.setPriority(priority);

            // Simpan ke database
            if (taskDAO.addTask(newTask)) {
                JOptionPane.showMessageDialog(dialog, "Task berhasil ditambahkan!");
                dialog.dispose();
                loadTasks();
            } else {
                JOptionPane.showMessageDialog(dialog, "Gagal menambahkan task!");
            }
        });
        formPanel.add(btnSave);

        // Tombol Batal
        JButton btnCancel = new JButton("Batal");
        btnCancel.addActionListener(e -> dialog.dispose());
        formPanel.add(btnCancel);

        dialog.add(formPanel);
        dialog.setVisible(true);
    }

    private void showEditTaskDialog() {
        // Cek apakah ada baris yang dipilih
        int selectedRow = taskTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Pilih task yang ingin diedit!");
            return;
        }

        // Ambil ID task
        int taskId = (int) tableModel.getValueAt(selectedRow, 0);
        Task task = taskDAO.getTaskById(taskId);

        // Buat dialog (mirip dengan add task)
        JDialog dialog = new JDialog(this, "Edit Task", true);
        dialog.setSize(400, 400);
        dialog.setLocationRelativeTo(this);

        JPanel formPanel = new JPanel(new GridLayout(7, 2, 5, 10));
        formPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Field dengan data existing
        formPanel.add(new JLabel("Judul:"));
        JTextField txtTitle = new JTextField(task.getTitle());
        formPanel.add(txtTitle);

        formPanel.add(new JLabel("Deskripsi:"));
        JTextArea txtDesc = new JTextArea(task.getDescription(), 3, 20);
        JScrollPane scrollDesc = new JScrollPane(txtDesc);
        formPanel.add(scrollDesc);

        formPanel.add(new JLabel("Tanggal (YYYY-MM-DD):"));
        JTextField txtDate = new JTextField(task.getDueDate() != null ? task.getDueDate().toString() : "");
        formPanel.add(txtDate);

        formPanel.add(new JLabel("Status:"));
        JComboBox<String> cmbStatus = new JComboBox<>(new String[] { "Pending", "In Progress", "Completed" });
        cmbStatus.setSelectedItem(task.getStatus());
        formPanel.add(cmbStatus);

        formPanel.add(new JLabel("Prioritas:"));
        JComboBox<String> cmbPriority = new JComboBox<>(new String[] { "High", "Medium", "Low" });
        cmbPriority.setSelectedItem(task.getPriority());
        formPanel.add(cmbPriority);

        // Tombol Update
        JButton btnUpdate = new JButton("Update");
        btnUpdate.addActionListener(e -> {
            String title = txtTitle.getText();
            String desc = txtDesc.getText();
            String dateStr = txtDate.getText();
            String status = (String) cmbStatus.getSelectedItem();
            String priority = (String) cmbPriority.getSelectedItem();

            if (title.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "Judul tidak boleh kosong!");
                return;
            }

            Date date = null;
            if (!dateStr.isEmpty()) {
                try {
                    date = Date.valueOf(dateStr);
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(dialog, "Format tanggal salah!");
                    return;
                }
            }

            // Update task
            task.setTitle(title);
            task.setDescription(desc);
            task.setDueDate(date);
            task.setStatus(status);
            task.setPriority(priority);

            if (taskDAO.updateTask(task)) {
                JOptionPane.showMessageDialog(dialog, "Task berhasil diupdate!");
                dialog.dispose();
                loadTasks();
            } else {
                JOptionPane.showMessageDialog(dialog, "Gagal update task!");
            }
        });
        formPanel.add(btnUpdate);

        JButton btnCancel = new JButton("Batal");
        btnCancel.addActionListener(e -> dialog.dispose());
        formPanel.add(btnCancel);

        dialog.add(formPanel);
        dialog.setVisible(true);
    }

    private void deleteTask() {
        int selectedRow = taskTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Pilih task yang ingin dihapus!");
            return;
        }

        int taskId = (int) tableModel.getValueAt(selectedRow, 0);
        String taskTitle = (String) tableModel.getValueAt(selectedRow, 1);

        // Konfirmasi
        int confirm = JOptionPane.showConfirmDialog(this,
                "Hapus task '" + taskTitle + "'?",
                "Konfirmasi",
                JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            if (taskDAO.deleteTask(taskId)) {
                JOptionPane.showMessageDialog(this, "Task berhasil dihapus!");
                loadTasks();
            } else {
                JOptionPane.showMessageDialog(this, "Gagal menghapus task!");
            }
        }
    }
}
