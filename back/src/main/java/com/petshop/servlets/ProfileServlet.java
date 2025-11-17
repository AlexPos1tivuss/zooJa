package com.petshop.servlets;

import com.google.gson.Gson;
import com.petshop.dao.OrderDAO;
import com.petshop.dao.UserDAO;
import com.petshop.models.Order;
import com.petshop.models.User;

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

public class ProfileServlet extends HttpServlet {
    private UserDAO userDAO = new UserDAO();
    private OrderDAO orderDAO = new OrderDAO();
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
            User user = userDAO.getUserById(userId);
            List<Order> orders = orderDAO.getOrdersByUserId(userId);
            
            Map<String, Object> profile = new HashMap<>();
            profile.put("user", sanitizeUser(user));
            profile.put("orders", orders);
            
            response.getWriter().write(gson.toJson(profile));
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
            User updatedUser = gson.fromJson(request.getReader(), User.class);
            updatedUser.setId(userId);
            
            if (userDAO.updateUser(updatedUser)) {
                User user = userDAO.getUserById(userId);
                session.setAttribute("user", user);
                
                Map<String, Object> result = new HashMap<>();
                result.put("success", true);
                result.put("user", sanitizeUser(user));
                response.getWriter().write(gson.toJson(result));
            } else {
                sendError(response, 500, "Failed to update profile");
            }
        } catch (SQLException e) {
            e.printStackTrace();
            sendError(response, 500, "Database error: " + e.getMessage());
        }
    }
    
    private Map<String, Object> sanitizeUser(User user) {
        Map<String, Object> sanitized = new HashMap<>();
        sanitized.put("id", user.getId());
        sanitized.put("username", user.getUsername());
        sanitized.put("fullName", user.getFullName());
        sanitized.put("email", user.getEmail());
        sanitized.put("phone", user.getPhone());
        sanitized.put("role", user.getRole());
        return sanitized;
    }
    
    private void sendError(HttpServletResponse response, int status, String message) throws IOException {
        response.setStatus(status);
        Map<String, Object> error = new HashMap<>();
        error.put("success", false);
        error.put("error", message);
        response.getWriter().write(gson.toJson(error));
    }
}
