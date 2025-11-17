package com.petshop.utils;

import org.mindrot.jbcrypt.BCrypt;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseManager {
    private static final String DB_URL = "jdbc:sqlite:petshop.db";
    private static Connection connection = null;
    
    static {
        try {
            Class.forName("org.sqlite.JDBC");
        } catch (ClassNotFoundException e) {
            e.printStackTrace();
        }
    }
    
    public static Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            connection = DriverManager.getConnection(DB_URL);
        }
        return connection;
    }
    
    public static void initializeDatabase() {
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {
            
            stmt.execute("CREATE TABLE IF NOT EXISTS users (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "username TEXT UNIQUE NOT NULL, " +
                "password TEXT NOT NULL, " +
                "full_name TEXT NOT NULL, " +
                "email TEXT, " +
                "phone TEXT, " +
                "role TEXT NOT NULL CHECK(role IN ('user', 'admin')), " +
                "created_at DATETIME DEFAULT CURRENT_TIMESTAMP" +
            ")");
            
            stmt.execute("CREATE TABLE IF NOT EXISTS products (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "name TEXT NOT NULL, " +
                "description TEXT, " +
                "price REAL NOT NULL, " +
                "quantity INTEGER NOT NULL DEFAULT 0, " +
                "image_path TEXT, " +
                "category TEXT, " +
                "created_at DATETIME DEFAULT CURRENT_TIMESTAMP" +
            ")");
            
            stmt.execute("CREATE TABLE IF NOT EXISTS carts (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "user_id INTEGER NOT NULL, " +
                "product_id INTEGER NOT NULL, " +
                "quantity INTEGER NOT NULL DEFAULT 1, " +
                "FOREIGN KEY (user_id) REFERENCES users(id), " +
                "FOREIGN KEY (product_id) REFERENCES products(id), " +
                "UNIQUE(user_id, product_id)" +
            ")");
            
            stmt.execute("CREATE TABLE IF NOT EXISTS orders (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "user_id INTEGER NOT NULL, " +
                "total_price REAL NOT NULL, " +
                "status TEXT DEFAULT 'completed', " +
                "created_at DATETIME DEFAULT CURRENT_TIMESTAMP, " +
                "FOREIGN KEY (user_id) REFERENCES users(id)" +
            ")");
            
            stmt.execute("CREATE TABLE IF NOT EXISTS order_items (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "order_id INTEGER NOT NULL, " +
                "product_id INTEGER NOT NULL, " +
                "product_name TEXT NOT NULL, " +
                "quantity INTEGER NOT NULL, " +
                "price REAL NOT NULL, " +
                "FOREIGN KEY (order_id) REFERENCES orders(id), " +
                "FOREIGN KEY (product_id) REFERENCES products(id)" +
            ")");
            
            stmt.execute("CREATE TABLE IF NOT EXISTS restock_events (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "product_id INTEGER NOT NULL, " +
                "quantity INTEGER NOT NULL, " +
                "cost REAL NOT NULL, " +
                "created_at DATETIME DEFAULT CURRENT_TIMESTAMP, " +
                "FOREIGN KEY (product_id) REFERENCES products(id)" +
            ")");
            
            seedInitialData(conn);
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    private static void seedInitialData(Connection conn) throws SQLException {
        Statement stmt = conn.createStatement();
        
        String adminPasswordHash = BCrypt.hashpw("admin123", BCrypt.gensalt());
        String userPasswordHash = BCrypt.hashpw("user123", BCrypt.gensalt());
        
        stmt.execute("INSERT OR IGNORE INTO users (id, username, password, full_name, email, role) " +
            "VALUES (1, 'admin', '" + adminPasswordHash + "', 'Администратор', 'admin@petshop.com', 'admin')");
        
        stmt.execute("INSERT OR IGNORE INTO users (id, username, password, full_name, email, role) " +
            "VALUES (2, 'user', '" + userPasswordHash + "', 'Тестовый Пользователь', 'user@example.com', 'user')");
        
        stmt.execute("INSERT OR IGNORE INTO products (id, name, description, price, quantity, image_path, category) " +
            "VALUES (1, 'Клетка для хомяка', 'Просторная клетка с колесом и домиком', 2500.00, 10, 'images/hamster-cage.jpg', 'Жилье')");
        
        stmt.execute("INSERT OR IGNORE INTO products (id, name, description, price, quantity, image_path, category) " +
            "VALUES (2, 'Корм для кота', 'Премиум корм для кошек, 3 кг', 1200.00, 25, 'images/cat-food.jpg', 'Корм')");
        
        stmt.execute("INSERT OR IGNORE INTO products (id, name, description, price, quantity, image_path, category) " +
            "VALUES (3, 'Котик', 'Милый рыжий котенок, 3 месяца', 5000.00, 3, 'images/kitten.jpg', 'Животные')");
    }
    
    public static void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
