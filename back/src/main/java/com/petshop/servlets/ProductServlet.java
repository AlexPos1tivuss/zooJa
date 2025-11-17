package com.petshop.servlets;

import com.google.gson.Gson;
import com.petshop.dao.ProductDAO;
import com.petshop.models.Product;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ProductServlet extends HttpServlet {
    private ProductDAO productDAO = new ProductDAO();
    private Gson gson = new Gson();
    
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        
        try {
            String pathInfo = request.getPathInfo();
            
            if (pathInfo == null || "/".equals(pathInfo)) {
                List<Product> products = productDAO.getAllProducts();
                response.getWriter().write(gson.toJson(products));
            } else {
                String[] parts = pathInfo.split("/");
                if (parts.length >= 2) {
                    int productId = Integer.parseInt(parts[1]);
                    Product product = productDAO.getProductById(productId);
                    if (product != null) {
                        response.getWriter().write(gson.toJson(product));
                    } else {
                        sendError(response, 404, "Product not found");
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
