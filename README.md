# 🛒 E-Commerce Backend System (Java 21 & Spring Boot 3.2)

Welcome to the **E-Commerce Backend System**, a robust, production-grade, and role-based backend architecture designed using **Java 21** and **Spring Boot 3.2**. 

This system handles a multi-role E-Commerce ecosystem featuring **Super-admins**, **Admins**, and **Users (Customers)**, secured by stateless **JWT (JSON Web Token) Security**, mapped onto JPA entities, and backed by an in-memory **H2 Database** for rapid local execution and zero-config deployment.

---

## 🏗️ Architecture & Stack Details

- **Core Runtime**: Java 21 (LTS)
- **Framework**: Spring Boot 3.2.5
- **Security**: Spring Security 6 (Stateless JWT, BCrypt Password Encoder)
- **Database**: H2 Database (In-Memory, easily switchable to PostgreSQL/MySQL via `application.yml`)
- **ORM & Data Access**: Spring Data JPA (Hibernate)
- **Input Validation**: Spring Boot Validation (Hibernate Validator annotations)
- **Documentation**: SpringDoc OpenAPI 2 (Swagger UI enabled at `/swagger-ui.html`)
- **Boilerplate Reduction**: Project Lombok

---

## 🔑 Role-Based Access Hierarchy

The application enforces a rigorous, three-tier access control structure powered by Spring Security:

```
                  ┌──────────────────────┐
                  │     SUPER-ADMIN      │  ◄── Full System Access
                  └──────────┬───────────┘
                             │
                  ┌──────────▼───────────┐
                  │        ADMIN         │  ◄── Catalog & Order Management
                  └──────────┬───────────┘
                             │
                  ┌──────────▼───────────┐
                  │        USER          │  ◄── Customer Cart & Profile
                  └──────────────────────┘
```

### 👑 1. Super-admin (`ROLE_SUPER_ADMIN`)
Exposes administrative system controls via `/api/super-admin/**`:
*   **User Management**: Retrieve all accounts, fetch specific profiles, create administrative personnel, update roles, or deactivate/activate accounts (disabling user authentication immediately).
*   **System Settings**: Configure active payment gateway parameters (`PAYMENT_GATEWAY`) and shipping rule constants (`SHIPPING_RULE`).
*   **Analytics Reports**: Gathers and displays overall sales statistics, active product counts, pending orders count, and total non-cancelled revenue.

### 🛡️ 2. Admin (`ROLE_ADMIN`)
Exposes operational controls via `/api/admin/**`:
*   **Category Management**: Complete CRUD operations on product categories.
*   **Product Management**: Create, edit, and soft-delete/deactivate catalog items, update stock, prices, and upload details.
*   **Order Tracking**: View all system orders, examine checkout details, and update shipping/delivery states (`PENDING` ➔ `SHIPPED` ➔ `DELIVERED`).
*   **Review Moderation**: Moderate incoming reviews. Approve customer reviews (making them visible to the public) or reject/delete inappropriate entries.

### 👤 3. User / Customer (`ROLE_USER`)
Exposes shopping and profile workflows:
*   **Product Catalog Browsing**: (Publicly accessible under `/api/products/**` for GET requests) Browse active items, execute keyword searches, filter by category, and read approved customer reviews.
*   **Profile Management** (`/api/user/profile` & `/api/user/addresses` / `/api/user/payment-methods`): Maintain contact details, and save multiple billing/shipping addresses and payment cards/wallets under their account.
*   **Cart & Checkout** (`/api/user/checkout` & `/api/user/coupons/validate`): Perform transactions by selecting items. Apply coupon codes, check product stock levels, deduct inventory transactionally, and place orders.
*   **Order Tracking** (`/api/user/orders`): Track personal order status and history.
*   **Product Reviewing** (`/api/user/reviews`): Submit star ratings (1-5) and comment details. New reviews enter as `PENDING` until validated by an Admin.

---

## 💾 Seeded Accounts (Out-of-the-Box Demo Data)

To facilitate instant testing, a `DatabaseSeeder` runs automatically on startup to populate the H2 database. You can authenticate with these pre-configured credentials:

| Role | Username | Password | Email | Seeded Profile Assets |
| :--- | :--- | :--- | :--- | :--- |
| **Super-admin** | `superadmin` | `superadmin123` | `superadmin@ecommerce.com` | N/A |
| **Admin** | `admin` | `admin123` | `admin@ecommerce.com` | N/A |
| **User (Customer)** | `user` | `user123` | `user@ecommerce.com` | 1 Address, 1 Payment Card |

Seeded Coupons:
- **`SAVE10`**: 10% Discount (Active, Valid)
- **`WELCOME20`**: 20% Discount (Active, Valid)
- **`EXPIRED`**: 50% Discount (Active, Expired 5 days ago)

---

## 🔌 API Endpoints Summary

### 🔑 Authentication (`/api/auth`)
- `POST /api/auth/register` - Signup as a customer (Returns JWT).
- `POST /api/auth/login` - Login with credentials (Returns JWT).

### 🏷️ Public Catalog (`/api/products`)
- `GET /api/products` - Browse active items (supports optional query params `categoryId` & `keyword`).
- `GET /api/products/{id}` - Read detailed product properties.
- `GET /api/products/{id}/reviews` - List approved customer reviews.

### 👤 Customer Profile & Cart (`/api/user`) [Requires Authenticated User JWT]
- `GET /api/user/profile` - Read personal profile, saved addresses, and payment methods.
- `PUT /api/user/profile` - Update profile contact properties.
- `GET /api/user/addresses` - Read saved shipping addresses.
- `POST /api/user/addresses` - Save a new shipping address.
- `DELETE /api/user/addresses/{id}` - Remove a shipping address.
- `GET /api/user/payment-methods` - View saved payment options.
- `POST /api/user/payment-methods` - Save a new payment card/wallet.
- `DELETE /api/user/payment-methods/{id}` - Remove a payment card/wallet.
- `GET /api/user/coupons/validate` - Query and validate discount coupon details.
- `POST /api/user/checkout` - Verify stock, deduct inventory, apply coupon, and place order.
- `GET /api/user/orders` - List personal checkout history.
- `GET /api/user/orders/{id}` - Details and tracking of a personal order.
- `POST /api/user/reviews` - Submit feedback on a product (adds under `PENDING` status).

### 🛡️ Admin Operations (`/api/admin`) [Requires Admin JWT]
- `GET /api/admin/products` - View active & inactive catalog items.
- `POST /api/admin/products` - Add a new product.
- `PUT /api/admin/products/{id}` - Update product properties.
- `DELETE /api/admin/products/{id}` - Deactivate / soft-delete a product.
- `POST /api/admin/categories` - Create a product category.
- `PUT /api/admin/categories/{id}` - Modify a category.
- `DELETE /api/admin/categories/{id}` - Delete a category.
- `GET /api/admin/orders` - View all customer orders.
- `GET /api/admin/orders/{id}` - Details of any order.
- `PATCH /api/admin/orders/{id}/status` - Shift shipping status (e.g. `SHIPPED`, `DELIVERED`).
- `GET /api/admin/reviews/pending` - List reviews requiring moderation.
- `PATCH /api/admin/reviews/{id}/approve` - Approve review to make it public.
- `PATCH /api/admin/reviews/{id}/reject` - Reject and hide review.
- `DELETE /api/admin/reviews/{id}` - Hard delete review from system database.

### 👑 Super-Admin Operations (`/api/super-admin`) [Requires Super-admin JWT]
- `GET /api/super-admin/users` - List all system accounts.
- `GET /api/super-admin/users/{id}` - Read user profile.
- `POST /api/super-admin/users` - Create user or administrator.
- `PUT /api/super-admin/users/{id}` - Modify profile, update role, or activate/deactivate account.
- `PATCH /api/super-admin/users/{id}/toggle-status` - Deactivate/activate switch.
- `GET /api/super-admin/settings` - Read active payment gateway or shipping rules.
- `POST /api/super-admin/settings` - Update payment gateway (`PAYMENT_GATEWAY`) or shipping cost constants (`SHIPPING_RULE`).
- `GET /api/super-admin/reports/dashboard` - Sales dashboard (order count, total revenue, pending orders, user counts).

---

## 🛠️ How to Build & Run

### Prerequisites
- **Java JDK 21** or higher.
- **Maven** (optional, you can use standard maven package commands if maven is available globally).

### Step-by-Step Run Instructions

1.  **Navigate to Project Directory**:
    ```bash
    cd d:\JS_learning_with_react\E-CommerceBackend
    ```

2.  **Clean & Compile App**:
    If Maven is installed globally:
    ```bash
    mvn clean package -DskipTests
    ```
    *(If maven is not on your path, you can run compiling directly from your favorite Java IDE like IntelliJ IDEA or Eclipse).*

3.  **Run Application**:
    ```bash
    mvn spring-boot:run
    ```
    The application will bootstrap and run on **port 8080** (`http://localhost:8080`).

---

## 🌐 Testing Interfaces

Once the application is running, open your web browser and navigate to these endpoints:

1.  **Swagger UI (Interactive API Catalog)**:
    - URL: [http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html)
    - Description: Interactive documentation of all REST controllers. You can log in via `/api/auth/login`, extract the `token` value, click **Authorize** at the top right of Swagger, paste the token, and call all secured Super-admin, Admin, and User APIs directly from the browser!

2.  **H2 Database Console**:
    - URL: [http://localhost:8080/h2-console](http://localhost:8080/h2-console)
    - **JDBC URL**: `jdbc:h2:mem:ecomdb`
    - **Username**: `sa`
    - **Password**: `password`
    - Description: Directly inspect and query H2 relational tables (e.g. `USERS`, `PRODUCTS`, `ORDERS`, etc.) in real-time.

---

## 📂 Codebase Directory Layout

```
E-CommerceBackend/
├── pom.xml                                   # Dependency configurations
├── README.md                                 # Developer Manual
└── src/
    └── main/
        ├── java/
        │   └── com/
        │       └── ecommerce/
        │           └── backend/
        │               ├── BackendApplication.java       # Bootstrapping Entry Point
        │               ├── config/                       # Security, JWT, Swagger UI Configs
        │               │   ├── JwtAuthenticationFilter.java
        │               │   ├── JwtService.java
        │               │   ├── OpenApiConfig.java
        │               │   └── SecurityConfig.java
        │               ├── controller/                   # REST Web controllers
        │               │   ├── AuthController.java
        │               │   ├── ProductController.java
        │               │   ├── UserController.java
        │               │   ├── AdminController.java
        │               │   └── SuperAdminController.java
        │               ├── dto/                          # Request/Response Data Transfer Objects
        │               ├── entity/                       # JPA Relational Entities
        │               ├── exception/                    # Custom exceptions & global handlers
        │               │   ├── ResourceNotFoundException.java
        │               │   ├── BadRequestException.java
        │               │   └── GlobalExceptionHandler.java
        │               ├── repository/                   # Spring Data JPA Repository Interfaces
        │               ├── seeder/                       # DatabaseSeeder populated on startup
        │               └── service/                      # Core transactional Service layers
        └── resources/
            └── application.yml                           # Spring settings, H2, JWT key definition
```
