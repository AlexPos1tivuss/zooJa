# Pet Shop E-Commerce Application

## Overview

This is a Russian-language e-commerce web application for a pet shop ("Зоомагазин"). The application features a customer-facing storefront for browsing products and managing orders, along with an administrative dashboard for managing inventory, viewing statistics, and processing orders. The system implements role-based access control with separate interfaces for regular users and administrators.

## Recent Changes (November 18, 2025)

**Bug Fixes**:
- Fixed "stmt pointer is closed" error in CartDAO.getCartItems() - separated ResultSet iteration from nested DAO calls
- Fixed same issue in OrderDAO methods (getOrdersByUserId, getAllOrders, getOrderById, getOrderItems)
- SQLite now properly handles multiple database operations without conflicts

**Features**:
- Removed alert popup when adding items to cart (now silent with auto-updating counter)
- Product prices reduced by 15x to more realistic BYN values:
  - Клетка для хомяка: 166.67 BYN
  - Корм для кота: 80.00 BYN
  - Котик: 333.33 BYN
- Test order created in database for demonstration purposes (Order #3)

**Technical Improvements**:
- All ResultSet operations now use try-with-resources for proper cleanup
- Database connection lifecycle properly managed to prevent "stmt pointer" errors

## User Preferences

Preferred communication style: Simple, everyday language.

## System Architecture

### Frontend Architecture

**Technology Stack**: Vanilla JavaScript with HTML5 and CSS3
- **Pattern**: Multi-page application (MPA) with client-side routing
- **Rationale**: Simple architecture without framework overhead, suitable for a straightforward e-commerce flow
- **Key Pages**:
  - Landing page (index.html) - entry point with authentication redirect
  - Authentication (login.html) - unified login/registration
  - Shop (shop.html) - product catalog for customers
  - Cart (cart.html) - shopping cart management
  - Profile (profile.html) - user information and order history
  - Admin (admin.html) - administrative dashboard with tabs for statistics, products, and orders

**State Management**: 
- Session-based authentication with server-side validation
- Client-side cart count tracking
- No complex state management library required

**Styling Approach**:
- CSS custom properties (variables) for theming
- Responsive design with flexbox/grid layouts
- Consistent color scheme defined in :root variables

### Backend Architecture

**API Structure**: RESTful API with the following namespaces:
- `/api/auth/*` - Authentication endpoints (login, register, logout, checkAuth)
- `/api/products/*` - Product management
- `/api/cart/*` - Shopping cart operations
- `/api/profile/*` - User profile and order history
- `/api/admin/*` - Administrative functions (statistics, order management)

**Authentication Mechanism**:
- Session-based authentication (implied by checkAuth pattern)
- Role-based access control (admin vs. regular user)
- Protected routes redirect unauthenticated users to login
- Admin routes verify both authentication and admin role

**API Design Pattern**:
- Centralized API client (api.js) with common request handling
- Promise-based async/await pattern throughout
- Consistent error handling with try-catch blocks
- JSON request/response format

### Data Storage Solutions

**Database Schema** (Inferred from usage):

**Users Table**:
- id (primary key)
- username (unique)
- password (hashed)
- fullName
- email (optional)
- phone (optional)
- role (admin/user)

**Products Table**:
- id (primary key)
- name
- description
- price (decimal)
- quantity (stock level)
- imagePath

**Cart Items Table**:
- userId (foreign key)
- productId (foreign key)
- quantity
- Composite key or unique constraint on (userId, productId)

**Orders Table**:
- id (primary key)
- userId (foreign key)
- orderDate
- status
- totalAmount

**Order Items Table**:
- orderId (foreign key)
- productId (foreign key)
- quantity
- priceAtOrder

**Design Decisions**:
- Normalized relational structure for data integrity
- Cart persists on server (not localStorage) for cross-device consistency
- Price stored in order items to preserve historical pricing

### Authentication and Authorization

**Authentication Flow**:
1. User submits credentials via login form
2. Server validates and creates session
3. Client stores session (likely cookie-based)
4. Each protected page checks authentication status via `/api/auth/checkAuth`
5. Logout clears server session

**Authorization Levels**:
- **Public**: Landing page, login page
- **Authenticated User**: Shop, cart, profile
- **Admin Only**: Admin dashboard with statistics, product management, order management

**Security Considerations**:
- Server-side session validation on every protected request
- Role verification for admin operations
- Client-side redirects complement server-side authorization

## External Dependencies

### Third-Party Services

**None explicitly integrated** - The application appears to be self-contained without external API integrations for:
- Payment processing (checkout is simplified)
- Email notifications
- Cloud storage (images stored locally)
- Analytics services

### Database

**Type**: SQLite (petshop.db)
- **Implementation**: JDBC with PreparedStatements throughout DAO layer
- **Connection Management**: Singleton pattern via DatabaseManager
- **Rationale**: Lightweight, embedded database perfect for this application size
- **Key Features**:
  - Auto-initialization on first connection
  - Seeded with admin (admin/admin123) and user (user/user123) accounts
  - BCrypt password hashing for security
  - Foreign key constraints enabled
  - Default product prices in BYN (Belarusian Rubles)

### Static Assets

**Image Storage**: 
- Local filesystem storage implied by `imagePath` references
- Images served from server's file system
- No CDN or cloud storage integration visible

### Future Integration Points

The architecture would easily support:
- Payment gateway integration (Stripe, PayPal) in checkout flow
- Email service (SendGrid, Mailgun) for order confirmations
- Cloud storage (S3, Cloudinary) for product images
- Analytics (Google Analytics, Mixpanel) for user behavior tracking