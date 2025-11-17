package com.petshop.servlets;

import com.google.gson.Gson;
import com.petshop.dao.CartDAO;
import com.petshop.dao.OrderDAO;
import com.petshop.dao.ProductDAO;
import com.petshop.models.CartItem;
import com.petshop.models.Order;
import com.petshop.models.OrderItem;
import com.petshop.models.Product;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.sql.SQLException;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class OrderServlet extends HttpServlet {
    private OrderDAO orderDAO = new OrderDAO();
    private CartDAO cartDAO = new CartDAO();
    private ProductDAO productDAO = new ProductDAO();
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
            List<Order> orders = orderDAO.getOrdersByUserId(userId);
            response.getWriter().write(gson.toJson(orders));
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
            List<CartItem> cartItems = cartDAO.getCartItems(userId);
            
            if (cartItems.isEmpty()) {
                sendError(response, 400, "Cart is empty");
                return;
            }
            
            double totalPrice = 0;
            for (CartItem item : cartItems) {
                totalPrice += item.getTotalPrice();
                
                Product product = productDAO.getProductById(item.getProductId());
                if (product.getQuantity() < item.getQuantity()) {
                    sendError(response, 400, "Insufficient stock for " + product.getName());
                    return;
                }
            }
            
            Order order = new Order();
            order.setUserId(userId);
            order.setTotalPrice(totalPrice);
            order.setStatus("completed");
            order.setCreatedAt(new Date());
            
            int orderId = orderDAO.createOrder(order);
            
            if (orderId > 0) {
                for (CartItem cartItem : cartItems) {
                    Product product = cartItem.getProduct();
                    OrderItem orderItem = new OrderItem();
                    orderItem.setOrderId(orderId);
                    orderItem.setProductId(product.getId());
                    orderItem.setProductName(product.getName());
                    orderItem.setQuantity(cartItem.getQuantity());
                    orderItem.setPrice(product.getPrice());
                    
                    orderDAO.createOrderItem(orderItem);
                    
                    int newQuantity = product.getQuantity() - cartItem.getQuantity();
                    productDAO.updateQuantity(product.getId(), newQuantity);
                }
                
                cartDAO.clearCart(userId);
                
                Map<String, Object> result = new HashMap<>();
                result.put("success", true);
                result.put("orderId", orderId);
                result.put("message", "Order placed successfully");
                response.getWriter().write(gson.toJson(result));
            } else {
                sendError(response, 500, "Failed to create order");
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
