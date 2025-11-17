package com.petshop.servlets;

import com.google.gson.Gson;
import com.petshop.dao.OrderDAO;
import com.petshop.dao.ProductDAO;
import com.petshop.models.Order;
import com.petshop.models.Product;
import com.petshop.models.User;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import com.petshop.utils.DatabaseManager;

public class AdminServlet extends HttpServlet {
    private OrderDAO orderDAO = new OrderDAO();
    private ProductDAO productDAO = new ProductDAO();
    private Gson gson = new Gson();
    
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        
        HttpSession session = request.getSession(false);
        if (!isAdmin(session)) {
            sendError(response, 403, "Access denied");
            return;
        }
        
        String pathInfo = request.getPathInfo();
        
        try {
            if ("/orders".equals(pathInfo)) {
                List<Order> orders = orderDAO.getAllOrders();
                response.getWriter().write(gson.toJson(orders));
            } else if ("/statistics".equals(pathInfo)) {
                Map<String, Object> stats = getStatistics();
                response.getWriter().write(gson.toJson(stats));
            } else if ("/products".equals(pathInfo)) {
                List<Product> products = productDAO.getAllProducts();
                response.getWriter().write(gson.toJson(products));
            } else {
                sendError(response, 404, "Endpoint not found");
            }
        } catch (SQLException e) {
            e.printStackTrace();
            sendError(response, 500, "Database error: " + e.getMessage());
        }
    }
    
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        
        HttpSession session = request.getSession(false);
        if (!isAdmin(session)) {
            sendError(response, 403, "Access denied");
            return;
        }
        
        String pathInfo = request.getPathInfo();
        
        try {
            if ("/products".equals(pathInfo)) {
                Product product = gson.fromJson(request.getReader(), Product.class);
                if (productDAO.createProduct(product)) {
                    Map<String, Object> result = new HashMap<>();
                    result.put("success", true);
                    result.put("product", product);
                    response.getWriter().write(gson.toJson(result));
                } else {
                    sendError(response, 500, "Failed to create product");
                }
            } else if ("/restock".equals(pathInfo)) {
                Map<String, Object> data = gson.fromJson(request.getReader(), Map.class);
                int productId = ((Double) data.get("productId")).intValue();
                int quantity = ((Double) data.get("quantity")).intValue();
                double cost = (Double) data.get("cost");
                
                Product product = productDAO.getProductById(productId);
                if (product != null) {
                    int newQuantity = product.getQuantity() + quantity;
                    productDAO.updateQuantity(productId, newQuantity);
                    productDAO.addRestock(productId, quantity, cost);
                    
                    Map<String, Object> result = new HashMap<>();
                    result.put("success", true);
                    result.put("message", "Product restocked");
                    response.getWriter().write(gson.toJson(result));
                } else {
                    sendError(response, 404, "Product not found");
                }
            } else {
                sendError(response, 404, "Endpoint not found");
            }
        } catch (SQLException e) {
            e.printStackTrace();
            sendError(response, 500, "Database error: " + e.getMessage());
        }
    }
    
    @Override
    protected void doPut(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        
        HttpSession session = request.getSession(false);
        if (!isAdmin(session)) {
            sendError(response, 403, "Access denied");
            return;
        }
        
        String pathInfo = request.getPathInfo();
        
        try {
            if (pathInfo != null && pathInfo.startsWith("/products/")) {
                String[] parts = pathInfo.split("/");
                if (parts.length >= 3) {
                    int productId = Integer.parseInt(parts[2]);
                    Product product = gson.fromJson(request.getReader(), Product.class);
                    product.setId(productId);
                    
                    if (productDAO.updateProduct(product)) {
                        Map<String, Object> result = new HashMap<>();
                        result.put("success", true);
                        result.put("product", product);
                        response.getWriter().write(gson.toJson(result));
                    } else {
                        sendError(response, 500, "Failed to update product");
                    }
                }
            } else {
                sendError(response, 404, "Endpoint not found");
            }
        } catch (SQLException e) {
            e.printStackTrace();
            sendError(response, 500, "Database error: " + e.getMessage());
        }
    }
    
    @Override
    protected void doDelete(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        
        HttpSession session = request.getSession(false);
        if (!isAdmin(session)) {
            sendError(response, 403, "Access denied");
            return;
        }
        
        String pathInfo = request.getPathInfo();
        
        try {
            if (pathInfo != null && pathInfo.startsWith("/products/")) {
                String[] parts = pathInfo.split("/");
                if (parts.length >= 3) {
                    int productId = Integer.parseInt(parts[2]);
                    if (productDAO.deleteProduct(productId)) {
                        Map<String, Object> result = new HashMap<>();
                        result.put("success", true);
                        result.put("message", "Product deleted");
                        response.getWriter().write(gson.toJson(result));
                    } else {
                        sendError(response, 500, "Failed to delete product");
                    }
                }
            } else {
                sendError(response, 404, "Endpoint not found");
            }
        } catch (SQLException e) {
            e.printStackTrace();
            sendError(response, 500, "Database error: " + e.getMessage());
        }
    }
    
    private Map<String, Object> getStatistics() throws SQLException {
        Map<String, Object> stats = new HashMap<>();
        
        try (Connection conn = DatabaseManager.getConnection();
             Statement stmt = conn.createStatement()) {
            
            ResultSet rs = stmt.executeQuery(
                "SELECT SUM(total_price) as total_revenue FROM orders"
            );
            if (rs.next()) {
                stats.put("totalRevenue", rs.getDouble("total_revenue"));
            }
            
            rs = stmt.executeQuery(
                "SELECT COUNT(*) as total_orders FROM orders"
            );
            if (rs.next()) {
                stats.put("totalOrders", rs.getInt("total_orders"));
            }
            
            rs = stmt.executeQuery(
                "SELECT SUM(cost) as total_costs FROM restock_events"
            );
            if (rs.next()) {
                stats.put("totalCosts", rs.getDouble("total_costs"));
            }
            
            double revenue = (Double) stats.getOrDefault("totalRevenue", 0.0);
            double costs = (Double) stats.getOrDefault("totalCosts", 0.0);
            stats.put("profit", revenue - costs);
            
            rs = stmt.executeQuery(
                "SELECT p.name, SUM(oi.quantity) as total_sold " +
                "FROM order_items oi " +
                "JOIN products p ON oi.product_id = p.id " +
                "GROUP BY p.id, p.name " +
                "ORDER BY total_sold DESC"
            );
            
            List<Map<String, Object>> topProducts = new ArrayList<>();
            while (rs.next()) {
                Map<String, Object> product = new HashMap<>();
                product.put("name", rs.getString("name"));
                product.put("totalSold", rs.getInt("total_sold"));
                topProducts.add(product);
            }
            stats.put("topProducts", topProducts);
        }
        
        return stats;
    }
    
    private boolean isAdmin(HttpSession session) {
        if (session == null || session.getAttribute("role") == null) {
            return false;
        }
        return "admin".equals(session.getAttribute("role"));
    }
    
    private void sendError(HttpServletResponse response, int status, String message) throws IOException {
        response.setStatus(status);
        Map<String, Object> error = new HashMap<>();
        error.put("success", false);
        error.put("error", message);
        response.getWriter().write(gson.toJson(error));
    }
}
