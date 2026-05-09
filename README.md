# 🌾 Local Harvest Connect
**AI-Powered Agricultural Marketplace**
Group 4 | Assessment 3 | Spring Boot 3.x · Java 25 · JPA · JSP · Deep Netts · Supabase

---

## 📁 Project Structure Overview

```
src/main/java/com/localharvestconnect/
├── Application.java              ← Main entry point (@SpringBootApplication)
├── ServletInitializer.java       ← WAR deployment on external Tomcat
├── config/
│   ├── SecurityConfig.java       ← Spring Security (roles, login, logout, BCrypt)
│   ├── DeepNettsConfig.java      ← AI model loader (Deep Netts bean)
│   └── DataInitializer.java      ← Seeds demo data into H2 on startup
├── controllers/
│   ├── AuthController.java       ← /login, /register, /dashboard
│   ├── FarmerController.java     ← /farmer/** (listings, orders, analytics)
│   ├── BuyerController.java      ← /marketplace, /orders/**
│   ├── AIPricingController.java  ← /api/ai/price (AJAX endpoint)
│   ├── AdminController.java      ← /admin/** (verify, reports)
│   └── ReportController.java     ← /reports/generate
├── ejbs/
│   ├── UserEJB.java              ← User transactions (register, verify, delete)
│   ├── ProduceEJB.java           ← Produce transactions (create, update, delete)
│   ├── OrderEJB.java             ← Order transactions (place, approve, reject)
│   ├── AIPricingEJB.java         ← AI pricing logic (Deep Netts forward pass)
│   └── ReportEJB.java            ← Report generation queries
├── models/
│   ├── User.java                 ← @Entity → users table
│   ├── Produce.java              ← @Entity → produce table
│   ├── Order.java                ← @Entity → orders table
│   ├── PriceHistory.java         ← @Entity → price_history table
│   └── Report.java               ← @Entity → reports table
├── repositories/
│   ├── UserRepository.java       ← JpaRepository<User,Long> + JPQL queries
│   ├── ProduceRepository.java    ← JpaRepository<Produce,Long> + JPQL queries
│   ├── OrderRepository.java      ← JpaRepository<Order,Long> + JPQL queries
│   ├── PriceHistoryRepository.java ← JPQL queries for AI model input
│   └── ReportRepository.java     ← JPQL queries for admin reports
├── services/
│   ├── UserService.java          ← Orchestrates UserEJB + implements UserDetailsService
│   ├── ProduceService.java       ← Orchestrates ProduceEJB + photo upload
│   ├── OrderService.java         ← Orchestrates OrderEJB
│   ├── AIPricingService.java     ← Orchestrates AIPricingEJB
│   └── ReportService.java        ← Orchestrates ReportEJB
└── ai/
    └── ModelTrainer.java         ← Offline Deep Netts training utility

src/main/resources/
├── application.properties        ← H2 (dev) / Supabase PostgreSQL (prod)
└── models/
    └── pricing_model.dnet        ← Trained Deep Netts model (placeholder)

src/main/webapp/
├── WEB-INF/views/
│   ├── login.jsp                 ← Sign In page
│   ├── register.jsp              ← Create Account page
│   ├── farmer_listings.jsp       ← Farmer: My Listings tab
│   ├── farmer_orders.jsp         ← Farmer: Incoming Orders tab
│   ├── farmer_analytics.jsp      ← Farmer: Analytics tab
│   ├── marketplace.jsp           ← Buyer: Browse produce
│   ├── order_request.jsp         ← Buyer: Cart / order placement
│   └── admin.jsp                 ← Admin: Verify Farmers + Reports
└── static/
    ├── css/style.css             ← All styles (extracted from HTML prototype)
    └── js/app.js                 ← All JS functions (extracted from HTML prototype)
```

---



*Local Harvest Connect | Group 4 | Spring Boot 3.x | Java 25 | Deep Netts AI | Supabase PostgreSQL*
