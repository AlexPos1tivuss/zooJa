package com.petshop.dao;

import com.petshop.models.Order;
import com.petshop.models.OrderItem;
import com.petshop.utils.DatabaseManager;
import java.sql.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class OrderDAO {
    
    public int createOrder(Order order) throws SQLException {
        String query = "INSERT INTO orders (user_id, total_price, status) VALUES (?, ?, ?)";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setInt(1, order.getUserId());
            stmt.setDouble(2, order.getTotalPrice());
            stmt.setString(3, order.getStatus());
            int affected = stmt.executeUpdate();
            if (affected > 0) {
                ResultSet rs = stmt.getGeneratedKeys();
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        return -1;
    }
    
    public boolean createOrderItem(OrderItem item) throws SQLException {
        String query = "INSERT INTO order_items (order_id, product_id, product_name, quantity, price) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, item.getOrderId());
            stmt.setInt(2, item.getProductId());
            stmt.setString(3, item.getProductName());
            stmt.setInt(4, item.getQuantity());
            stmt.setDouble(5, item.getPrice());
            return stmt.executeUpdate() > 0;
        }
    }
    
    public List<Order> getOrdersByUserId(int userId) throws SQLException {
        List<Order> orders = new ArrayList<>();
        String query = "SELECT * FROM orders WHERE user_id = ? ORDER BY created_at DESC";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, userId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Order order = extractOrder(rs);
                    orders.add(order);
                }
            }
        }
        
        for (Order order : orders) {
            order.setItems(getOrderItems(order.getId()));
        }
        
        return orders;
    }
    
    public List<Order> getAllOrders() throws SQLException {
        List<Order> orders = new ArrayList<>();
        String query = "SELECT * FROM orders ORDER BY created_at DESC";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                Order order = extractOrder(rs);
                orders.add(order);
            }
        }
        
        for (Order order : orders) {
            order.setItems(getOrderItems(order.getId()));
        }
        
        return orders;
    }
    
    public Order getOrderById(int id) throws SQLException {
        String query = "SELECT * FROM orders WHERE id = ?";
        Order order = null;
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    order = extractOrder(rs);
                }
            }
        }
        
        if (order != null) {
            order.setItems(getOrderItems(order.getId()));
        }
        
        return order;
    }
    
    public List<OrderItem> getOrderItems(int orderId) throws SQLException {
        List<OrderItem> items = new ArrayList<>();
        String query = "SELECT * FROM order_items WHERE order_id = ?";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, orderId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    items.add(extractOrderItem(rs));
                }
            }
        }
        return items;
    }
    
    private Order extractOrder(ResultSet rs) throws SQLException {
        Order order = new Order();
        order.setId(rs.getInt("id"));
        order.setUserId(rs.getInt("user_id"));
        order.setTotalPrice(rs.getDouble("total_price"));
        order.setStatus(rs.getString("status"));
        order.setCreatedAt(rs.getTimestamp("created_at"));
        return order;
    }
    
    private OrderItem extractOrderItem(ResultSet rs) throws SQLException {
        OrderItem item = new OrderItem();
        item.setId(rs.getInt("id"));
        item.setOrderId(rs.getInt("order_id"));
        item.setProductId(rs.getInt("product_id"));
        item.setProductName(rs.getString("product_name"));
        item.setQuantity(rs.getInt("quantity"));
        item.setPrice(rs.getDouble("price"));
        return item;
    }
    
    public Map<String, Object> getStatistics() throws SQLException {
        Map<String, Object> stats = new HashMap<>();
        
        try (Connection conn = DatabaseManager.getConnection()) {
            
            String query = "SELECT SUM(total_price) as total_revenue FROM orders";
            try (PreparedStatement stmt = conn.prepareStatement(query);
                 ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    stats.put("totalRevenue", rs.getDouble("total_revenue"));
                }
            }
            
            query = "SELECT COUNT(*) as total_orders FROM orders";
            try (PreparedStatement stmt = conn.prepareStatement(query);
                 ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    stats.put("totalOrders", rs.getInt("total_orders"));
                }
            }
            
            query = "SELECT SUM(cost) as total_costs FROM restock_events";
            try (PreparedStatement stmt = conn.prepareStatement(query);
                 ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    stats.put("totalCosts", rs.getDouble("total_costs"));
                }
            }
            
            double revenue = (Double) stats.getOrDefault("totalRevenue", 0.0);
            double costs = (Double) stats.getOrDefault("totalCosts", 0.0);
            stats.put("profit", revenue - costs);
            
            query = "SELECT p.name, SUM(oi.quantity) as total_sold " +
                    "FROM order_items oi " +
                    "JOIN products p ON oi.product_id = p.id " +
                    "GROUP BY p.id, p.name " +
                    "ORDER BY total_sold DESC";
            try (PreparedStatement stmt = conn.prepareStatement(query);
                 ResultSet rs = stmt.executeQuery()) {
                List<Map<String, Object>> topProducts = new ArrayList<>();
                while (rs.next()) {
                    Map<String, Object> product = new HashMap<>();
                    product.put("name", rs.getString("name"));
                    product.put("totalSold", rs.getInt("total_sold"));
                    topProducts.add(product);
                }
                stats.put("topProducts", topProducts);
            }
        }
        
        return stats;
    }
}
