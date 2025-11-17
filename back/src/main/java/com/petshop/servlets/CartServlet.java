package com.petshop.servlets;

import com.google.gson.Gson;
import com.petshop.dao.CartDAO;
import com.petshop.models.CartItem;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class CartServlet extends HttpServlet {
    private CartDAO cartDAO = new CartDAO();
    private Gson gson = new Gson();
    
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("userId") == null) {
            sendError(response, 401, "Not authenticated");
            return;
        }
        
        int userId = (Integer) session.getAttribute("userId");
        
        try {
            List<CartItem> items = cartDAO.getCartItems(userId);
            response.getWriter().write(gson.toJson(items));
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
        if (session == null || session.getAttribute("userId") == null) {
            sendError(response, 401, "Not authenticated");
            return;
        }
        
        int userId = (Integer) session.getAttribute("userId");
        
        try {
            Map<String, Object> data = gson.fromJson(request.getReader(), Map.class);
            int productId = ((Double) data.get("productId")).intValue();
            int quantity = data.containsKey("quantity") ? ((Double) data.get("quantity")).intValue() : 1;
            
            if (cartDAO.addToCart(userId, productId, quantity)) {
                Map<String, Object> result = new HashMap<>();
                result.put("success", true);
                result.put("message", "Added to cart");
                response.getWriter().write(gson.toJson(result));
            } else {
                sendError(response, 500, "Failed to add to cart");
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
        if (session == null || session.getAttribute("userId") == null) {
            sendError(response, 401, "Not authenticated");
            return;
        }
        
        int userId = (Integer) session.getAttribute("userId");
        
        try {
            Map<String, Object> data = gson.fromJson(request.getReader(), Map.class);
            int productId = ((Double) data.get("productId")).intValue();
            int quantity = ((Double) data.get("quantity")).intValue();
            
            if (cartDAO.updateCartItemQuantity(userId, productId, quantity)) {
                Map<String, Object> result = new HashMap<>();
                result.put("success", true);
                result.put("message", "Cart updated");
                response.getWriter().write(gson.toJson(result));
            } else {
                sendError(response, 500, "Failed to update cart");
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
        if (session == null || session.getAttribute("userId") == null) {
            sendError(response, 401, "Not authenticated");
            return;
        }
        
        int userId = (Integer) session.getAttribute("userId");
        String pathInfo = request.getPathInfo();
        
        try {
            if ("/clear".equals(pathInfo)) {
                if (cartDAO.clearCart(userId)) {
                    Map<String, Object> result = new HashMap<>();
                    result.put("success", true);
                    result.put("message", "Cart cleared");
                    response.getWriter().write(gson.toJson(result));
                } else {
                    sendError(response, 500, "Failed to clear cart");
                }
            } else if (pathInfo != null) {
                String[] parts = pathInfo.split("/");
                if (parts.length >= 2) {
                    int productId = Integer.parseInt(parts[1]);
                    if (cartDAO.removeFromCart(userId, productId)) {
                        Map<String, Object> result = new HashMap<>();
                        result.put("success", true);
                        result.put("message", "Item removed");
                        response.getWriter().write(gson.toJson(result));
                    } else {
                        sendError(response, 500, "Failed to remove item");
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            sendError(response, 500, "Database error: " + e.getMessage());
        }
    }
    
    private void sendError(HttpServletResponse response, int status, String message) throws IOException {
        response.setStatus(status);
        Map<String, Object> error = new HashMap<>();
        error.put("success", false);
        error.put("error", message);
        response.getWriter().write(gson.toJson(error));
    }
}
