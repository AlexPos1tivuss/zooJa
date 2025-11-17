package com.petshop.dao;

import com.petshop.models.CartItem;
import com.petshop.utils.DatabaseManager;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CartDAO {
    private ProductDAO productDAO = new ProductDAO();
    
    public List<CartItem> getCartItems(int userId) throws SQLException {
        List<CartItem> items = new ArrayList<>();
        String query = "SELECT * FROM carts WHERE user_id = ?";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, userId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    CartItem item = extractCartItem(rs);
                    items.add(item);
                }
            }
        }
        
        for (CartItem item : items) {
            item.setProduct(productDAO.getProductById(item.getProductId()));
        }
        
        return items;
    }
    
    public boolean addToCart(int userId, int productId, int quantity) throws SQLException {
        String checkQuery = "SELECT * FROM carts WHERE user_id = ? AND product_id = ?";
        String insertQuery = "INSERT INTO carts (user_id, product_id, quantity) VALUES (?, ?, ?)";
        String updateQuery = "UPDATE carts SET quantity = quantity + ? WHERE user_id = ? AND product_id = ?";
        
        try (Connection conn = DatabaseManager.getConnection()) {
            try (PreparedStatement checkStmt = conn.prepareStatement(checkQuery)) {
                checkStmt.setInt(1, userId);
                checkStmt.setInt(2, productId);
                try (ResultSet rs = checkStmt.executeQuery()) {
                    if (rs.next()) {
                        try (PreparedStatement updateStmt = conn.prepareStatement(updateQuery)) {
                            updateStmt.setInt(1, quantity);
                            updateStmt.setInt(2, userId);
                            updateStmt.setInt(3, productId);
                            return updateStmt.executeUpdate() > 0;
                        }
                    } else {
                        try (PreparedStatement insertStmt = conn.prepareStatement(insertQuery)) {
                            insertStmt.setInt(1, userId);
                            insertStmt.setInt(2, productId);
                            insertStmt.setInt(3, quantity);
                            return insertStmt.executeUpdate() > 0;
                        }
                    }
                }
            }
        }
    }
    
    public boolean updateCartItemQuantity(int userId, int productId, int quantity) throws SQLException {
        if (quantity <= 0) {
            return removeFromCart(userId, productId);
        }
        String query = "UPDATE carts SET quantity = ? WHERE user_id = ? AND product_id = ?";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, quantity);
            stmt.setInt(2, userId);
            stmt.setInt(3, productId);
            return stmt.executeUpdate() > 0;
        }
    }
    
    public boolean removeFromCart(int userId, int productId) throws SQLException {
        String query = "DELETE FROM carts WHERE user_id = ? AND product_id = ?";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, userId);
            stmt.setInt(2, productId);
            return stmt.executeUpdate() > 0;
        }
    }
    
    public boolean clearCart(int userId) throws SQLException {
        String query = "DELETE FROM carts WHERE user_id = ?";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, userId);
            return stmt.executeUpdate() >= 0;
        }
    }
    
    private CartItem extractCartItem(ResultSet rs) throws SQLException {
        CartItem item = new CartItem();
        item.setId(rs.getInt("id"));
        item.setUserId(rs.getInt("user_id"));
        item.setProductId(rs.getInt("product_id"));
        item.setQuantity(rs.getInt("quantity"));
        return item;
    }
}
