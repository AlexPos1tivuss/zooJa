package com.petshop.servlets;

import com.google.gson.Gson;
import com.petshop.dao.UserDAO;
import com.petshop.models.User;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;

public class AuthServlet extends HttpServlet {
    private UserDAO userDAO = new UserDAO();
    private Gson gson = new Gson();
    
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        
        String pathInfo = request.getPathInfo();
        
        try {
            if ("/login".equals(pathInfo)) {
                handleLogin(request, response);
            } else if ("/register".equals(pathInfo)) {
                handleRegister(request, response);
            } else if ("/logout".equals(pathInfo)) {
                handleLogout(request, response);
            } else {
                sendError(response, 404, "Endpoint not found");
            }
        } catch (Exception e) {
            e.printStackTrace();
            sendError(response, 500, "Internal server error: " + e.getMessage());
        }
    }
    
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        
        String pathInfo = request.getPathInfo();
        
        if ("/check".equals(pathInfo)) {
            HttpSession session = request.getSession(false);
            if (session != null && session.getAttribute("user") != null) {
                User user = (User) session.getAttribute("user");
                Map<String, Object> result = new HashMap<>();
                result.put("authenticated", true);
                result.put("user", sanitizeUser(user));
                response.getWriter().write(gson.toJson(result));
            } else {
                Map<String, Object> result = new HashMap<>();
                result.put("authenticated", false);
                response.getWriter().write(gson.toJson(result));
            }
        } else {
            sendError(response, 404, "Endpoint not found");
        }
    }
    
    private void handleLogin(HttpServletRequest request, HttpServletResponse response) 
            throws IOException, SQLException {
        Map<String, String> credentials = gson.fromJson(request.getReader(), Map.class);
        String username = credentials.get("username");
        String password = credentials.get("password");
        
        User user = userDAO.authenticate(username, password);
        
        if (user != null) {
            HttpSession session = request.getSession(true);
            session.setAttribute("user", user);
            session.setAttribute("userId", user.getId());
            session.setAttribute("role", user.getRole());
            
            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("user", sanitizeUser(user));
            response.getWriter().write(gson.toJson(result));
        } else {
            sendError(response, 401, "Invalid username or password");
        }
    }
    
    private void handleRegister(HttpServletRequest request, HttpServletResponse response) 
            throws IOException, SQLException {
        User user = gson.fromJson(request.getReader(), User.class);
        user.setRole("user");
        
        if (userDAO.getUserByUsername(user.getUsername()) != null) {
            sendError(response, 400, "Username already exists");
            return;
        }
        
        if (userDAO.createUser(user)) {
            User createdUser = userDAO.getUserByUsername(user.getUsername());
            HttpSession session = request.getSession(true);
            session.setAttribute("user", createdUser);
            session.setAttribute("userId", createdUser.getId());
            session.setAttribute("role", createdUser.getRole());
            
            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("user", sanitizeUser(createdUser));
            response.getWriter().write(gson.toJson(result));
        } else {
            sendError(response, 500, "Failed to create user");
        }
    }
    
    private void handleLogout(HttpServletRequest request, HttpServletResponse response) 
            throws IOException {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
        
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        response.getWriter().write(gson.toJson(result));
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
