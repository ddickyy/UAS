package com.uas.dao;

import com.uas.model.Category;
import com.uas.model.Task;
import com.uas.util.DatabaseConnection;
import java.sql.*;
import java.util.ArrayList;

public class CategoryDAO {

    public boolean addCategory(String categoryName, int userId) {
        String sql = "INSERT INTO categories (name, user_id) VALUES (?, ?)";

        try {
            Connection conn = DatabaseConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, categoryName);
            ps.setInt(2, userId);

            int result = ps.executeUpdate();

            ps.close();
            conn.close();

            return result > 0;

        } catch (Exception e) {
            System.out.println("Error tambah kategori: " + e.getMessage());
            return false;
        }
    }

    public ArrayList<Category> getAllCategoriesByUser(int userId) {
        ArrayList<Category> categoryList = new ArrayList<>();
        String sql = "SELECT * FROM categories WHERE user_id = ? ORDER BY name";

        try {
            Connection conn = DatabaseConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, userId);

            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                Category category = new Category();
                category.setCategoryId(rs.getInt("category_id"));
                category.setName(rs.getString("name"));
                category.setUserId(rs.getInt("user_id"));

                categoryList.add(category);
            }

            rs.close();
            ps.close();
            conn.close();

        } catch (Exception e) {
            System.out.println("Error ambil kategori: " + e.getMessage());
        }

        return categoryList;
    }

    public boolean deleteCategory(int categoryId) {
        String sql = "DELETE FROM categories WHERE category_id = ?";

        try {
            Connection conn = DatabaseConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, categoryId);

            int result = ps.executeUpdate();

            ps.close();
            conn.close();

            return result > 0;

        } catch (Exception e) {
            System.out.println("Error hapus kategori: " + e.getMessage());
            return false;
        }
    }

    public boolean linkTaskToCategory(int taskId, int categoryId) {
        String sql = "INSERT INTO task_categories (task_id, category_id) VALUES (?, ?)";

        try {
            Connection conn = DatabaseConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, taskId);
            ps.setInt(2, categoryId);

            int result = ps.executeUpdate();

            ps.close();
            conn.close();

            return result > 0;

        } catch (Exception e) {
            System.out.println("Error link task-kategori: " + e.getMessage());
            return false;
        }
    }

    public ArrayList<Category> getCategoriesByTask(int taskId) {
        ArrayList<Category> categoryList = new ArrayList<>();
        String sql = "SELECT c.* FROM categories c " +
                "JOIN task_categories tc ON c.category_id = tc.category_id " +
                "WHERE tc.task_id = ?";

        try {
            Connection conn = DatabaseConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, taskId);

            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                Category category = new Category();
                category.setCategoryId(rs.getInt("category_id"));
                category.setName(rs.getString("name"));
                category.setUserId(rs.getInt("user_id"));

                categoryList.add(category);
            }

            rs.close();
            ps.close();
            conn.close();

        } catch (Exception e) {
            System.out.println("Error ambil kategori task: " + e.getMessage());
        }

        return categoryList;
    }

    public ArrayList<Task> getTasksByCategory(int categoryId) {
        ArrayList<Task> taskList = new ArrayList<>();
        String sql = "SELECT t.* FROM tasks t " +
                "JOIN task_categories tc ON t.task_id = tc.task_id " +
                "WHERE tc.category_id = ?";

        try {
            Connection conn = DatabaseConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, categoryId);

            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                Task task = new Task();
                task.setTaskId(rs.getInt("task_id"));
                task.setUserId(rs.getInt("user_id"));
                task.setTitle(rs.getString("title"));
                task.setDescription(rs.getString("description"));
                task.setDueDate(rs.getDate("due_date"));
                task.setStatus(rs.getString("status"));
                task.setPriority(rs.getString("priority"));

                taskList.add(task);
            }

            rs.close();
            ps.close();
            conn.close();

        } catch (Exception e) {
            System.out.println("Error ambil task kategori: " + e.getMessage());
        }

        return taskList;
    }
}
