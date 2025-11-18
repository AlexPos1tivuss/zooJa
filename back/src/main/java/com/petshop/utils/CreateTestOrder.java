package com.petshop.utils;

import com.petshop.dao.*;
import com.petshop.models.*;
import java.sql.SQLException;
import java.util.List;

public class CreateTestOrder {
    public static void main(String[] args) {
        try {
            DatabaseManager.initializeDatabase();
            
            CartDAO cartDAO = new CartDAO();
            OrderDAO orderDAO = new OrderDAO();
            ProductDAO productDAO = new ProductDAO();
            
            int userId = 2;
            
            cartDAO.clearCart(userId);
            
            List<Product> products = productDAO.getAllProducts();
            if (products.size() > 0) {
                cartDAO.addToCart(userId, products.get(0).getId(), 2);
                if (products.size() > 1) {
                    cartDAO.addToCart(userId, products.get(1).getId(), 1);
                }
            }
            
            List<CartItem> cartItems = cartDAO.getCartItems(userId);
            
            if (cartItems.isEmpty()) {
                System.out.println("Cart is empty, cannot create order");
                return;
            }
            
            double totalPrice = 0;
            for (CartItem item : cartItems) {
                totalPrice += item.getProduct().getPrice() * item.getQuantity();
            }
            
            Order order = new Order();
            order.setUserId(userId);
            order.setTotalPrice(totalPrice);
            order.setStatus("completed");
            
            int orderId = orderDAO.createOrder(order);
            
            if (orderId > 0) {
                for (CartItem cartItem : cartItems) {
                    OrderItem orderItem = new OrderItem();
                    orderItem.setOrderId(orderId);
                    orderItem.setProductId(cartItem.getProductId());
                    orderItem.setProductName(cartItem.getProduct().getName());
                    orderItem.setQuantity(cartItem.getQuantity());
                    orderItem.setPrice(cartItem.getProduct().getPrice());
                    
                    orderDAO.createOrderItem(orderItem);
                    
                    Product product = cartItem.getProduct();
                    product.setQuantity(product.getQuantity() - cartItem.getQuantity());
                    productDAO.updateProduct(product);
                }
                
                cartDAO.clearCart(userId);
                
                System.out.println("Test order created successfully!");
                System.out.println("Order ID: " + orderId);
                System.out.println("Total price: " + totalPrice + " BYN");
                System.out.println("Items in order: " + cartItems.size());
            } else {
                System.out.println("Failed to create order");
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
