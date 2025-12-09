package com.uas.model;

public class Category {
    
    // Atribut private
    private int categoryId;
    private String name;
    private int userId;
    
    // Constructor kosong
    public Category() {
    }
    
    // Constructor dengan parameter
    public Category(int categoryId, String name, int userId) {
        this.categoryId = categoryId;
        this.name = name;
        this.userId = userId;
    }
    
    // Getter dan Setter
    
    public int getCategoryId() {
        return categoryId;
    }
    
    public void setCategoryId(int categoryId) {
        this.categoryId = categoryId;
    }
    
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
    
    public int getUserId() {
        return userId;
    }
    
    public void setUserId(int userId) {
        this.userId = userId;
    }
    
    @Override
    public String toString() {
        return name; // Untuk ditampilkan di ComboBox
    }
}
