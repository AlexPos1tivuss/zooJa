package com.petshop.utils;

import javax.servlet.ServletContextEvent;
import javax.servlet.ServletContextListener;

public class AppContextListener implements ServletContextListener {
    @Override
    public void contextInitialized(ServletContextEvent sce) {
        DatabaseManager.initializeDatabase();
        System.out.println("Database initialized successfully");
    }
    
    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        DatabaseManager.closeConnection();
        System.out.println("Database connection closed");
    }
}
