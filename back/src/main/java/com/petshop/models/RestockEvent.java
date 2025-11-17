package com.petshop.models;

import java.util.Date;

public class RestockEvent {
    private int id;
    private int productId;
    private int quantity;
    private double cost;
    private Date createdAt;
    
    public RestockEvent() {}
    
    public RestockEvent(int id, int productId, int quantity, double cost, Date createdAt) {
        this.id = id;
        this.productId = productId;
        this.quantity = quantity;
        this.cost = cost;
        this.createdAt = createdAt;
    }
    
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    
    public int getProductId() { return productId; }
    public void setProductId(int productId) { this.productId = productId; }
    
    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
    
    public double getCost() { return cost; }
    public void setCost(double cost) { this.cost = cost; }
    
    public Date getCreatedAt() { return createdAt; }
    public void setCreatedAt(Date createdAt) { this.createdAt = createdAt; }
}
