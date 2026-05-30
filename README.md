# 🌿 Local Harvest Connect

> **AI-Powered Agricultural Marketplace** — Connecting South African Farmers and Buyers

[![Java](https://img.shields.io/badge/Java-21-007396?style=flat-square&logo=openjdk)](https://openjdk.org/projects/jdk/21/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.2.4-6DB33F?style=flat-square&logo=spring)](https://spring.io/projects/spring-boot)
[![PostgreSQL](https://img.shields.io/badge/PostgreSQL-Supabase-336791?style=flat-square&logo=postgresql)](https://supabase.com)
[![Docker](https://img.shields.io/badge/Docker-Ready-2496ED?style=flat-square&logo=docker)](https://www.docker.com/)
[![AI Powered](https://img.shields.io/badge/AI-Groq%20LLaMA%203.1-FF4B4B?style=flat-square)](https://groq.com)

---

## 📸 Landing Page

<!-- ============================================================ -->
<!-- PASTE YOUR LANDING PAGE SCREENSHOT BELOW THIS LINE           -->
<!-- ============================================================ -->
## 📌 Live Demo
<div align="center">
  <a href="https://local-harvest-connect.onrender.com">
    <img src="src/main/resources/static/img/landing_page.png" alt="Local Harvest Connect Landing Page" width="600"/>
  </a>
  <br/>

</div>

> 🚀 **Live and fully deployed on Render with Docker containerization!** > **Access the platform here:** [https://local-harvest-connect.onrender.com](https://local-harvest-connect.onrender.com)


![Local Harvest Connect Landing Page](./src/main/resources/static/img/landing_page.png )

<!-- ============================================================ -->
<!-- END OF SCREENSHOT SECTION                                     -->
<!-- ============================================================ -->

---

## 📋 Table of Contents

- [About the Project](#about-the-project)
- [Features](#features)
- [Technology Stack](#technology-stack)
- [Architecture Overview](#architecture-overview)
- [Getting Started](#getting-started)
  - [Prerequisites](#prerequisites)
  - [Environment Variables](#environment-variables)
  - [Running with Docker](#running-with-docker)
  - [Running Locally (Maven)](#running-locally-maven)
- [User Roles](#user-roles)
- [AI Features](#ai-features)
- [Reporting & Exports](#reporting--exports)
- [Project Structure](#project-structure)
- [Contributing](#contributing)

---

## About the Project

**Local Harvest Connect** is a full-stack web application that bridges the gap between South African farmers and buyers. Farmers can list produce, receive and manage orders, and leverage AI tools to price their crops competitively. Buyers can browse a live marketplace, filter by category, and submit orders. Admins oversee user verification, platform health, and management reporting.

The platform is built on **Spring Boot 3.2.4** with a **PostgreSQL** backend hosted on **Supabase**, containerised with **Docker**, and enriched with two distinct AI engines — a conversational assistant and a neural network pricing recommender.

---

## Features

### 👨‍🌾 Farmer
- Create, edit, and manage produce listings with image upload
- Receive AI-generated price suggestions powered by a DeepNetts neural network
- View and manage incoming buyer orders (approve / reject)
- Analytics dashboard with revenue, stock, and order trend charts
- HarvestBot AI chat with live market trend search for South African produce

### 🛒 Buyer
- Browse the full marketplace with category and price filters
- Keyword search across produce name, location, and category
- Shopping cart and order submission
- HarvestBot AI chat for buying guidance

### 🔧 Admin
- Farmer registration verification queue (approve / reject)
- Platform-wide order and farmer management
- Generate and export four management reports (Procurement, Supply, Farmer Performance, Summary)
- HarvestBot AI chat with live database context

---

## Technology Stack

### Backend
| Technology | Version | Purpose |
|---|---|---|
| Java | 21 LTS | Core runtime (Eclipse Temurin) |
| Spring Boot | 3.2.4 | Framework, auto-config, embedded Tomcat |
| Spring Security | 6.x | Auth, RBAC, CSRF, Remember-Me |
| Spring Data JPA | 3.2.4 | ORM, repository pattern |
| Hibernate | 6.x | JPA implementation |
| Lombok | Latest | Boilerplate reduction |
| Maven | 3.9.6 | Build and dependency management |

### AI & Machine Learning
| Technology | Version | Purpose |
|---|---|---|
| Groq API | LLaMA 3.1 8B Instant | HarvestBot AI chat assistant |
| DeepNetts | 1.13.4 | Neural network pricing engine |
| Jackson | 2.x | JSON serialisation for AI requests |

### Database & Cloud
| Technology | Version | Purpose |
|---|---|---|
| PostgreSQL | 15+ | Primary relational database |
| Supabase | Cloud (AWS eu-west-1) | Managed Postgres with SSL pooling |
| HikariCP | Built-in | JDBC connection pool |
| Cloudinary | 1.36.0 | Cloud CDN for produce images |

### Frontend
| Technology | Purpose |
|---|---|
| Thymeleaf 3 | Server-side HTML templating |
| HTML5 / CSS3 | Page layout and responsive design |
| Vanilla JavaScript (ES6+) | AJAX, dynamic UI, cart logic |
| Chart.js | Farmer analytics charts |

### DevOps
| Technology | Purpose |
|---|---|
| Docker | Multi-stage containerisation |
| Eclipse Temurin 21 JRE | Minimal production runtime image |

---

## Architecture Overview

```
Browser
   │
   ▼
Spring Security Filter Chain
   │
   ▼
DispatcherServlet (Spring MVC)
   │
   ├── Controllers (10 Spring MVC / REST controllers)
   │       │
   │       ├── Services (business logic, Cloudinary, AI context)
   │       │       │
   │       │       └── EJBs (reporting, pricing, user management)
   │       │               │
   │       │               └── Repositories (Spring Data JPA → PostgreSQL)
   │       │
   │       └── AI Integrations
   │               ├── Groq API (LLaMA 3.1) → HarvestBot Chat
   │               └── DeepNetts Neural Network → Price Suggestions
   │
   └── Thymeleaf View Resolver → HTML Response
```

---

## Getting Started

### Prerequisites

- [Docker](https://www.docker.com/get-started) installed and running
- OR: [JDK 21](https://adoptium.net/) and [Maven 3.9+](https://maven.apache.org/download.cgi)
- A Supabase project with a PostgreSQL connection string
- A [Groq API key](https://console.groq.com/)
- A [Cloudinary account](https://cloudinary.com/) with your API URL

---

### Environment Variables

The application requires three environment variables at runtime. **Never commit real credentials to source control.**

| Variable | Description | Example Format |
|---|---|---|
| `SUPABASE_URL` | Full JDBC PostgreSQL connection string | `jdbc:postgresql://...pooler.supabase.com:5432/postgres?user=...&password=...&sslmode=require` |
| `GROQ_API_KEY` | Groq API key for LLaMA chat completions | `gsk_...` |
| `CLOUDINARY_URL` | Cloudinary connection URL | `cloudinary://api_key:api_secret@cloud_name` |

Create a `.env` file (excluded from git) for local use:

```env
SUPABASE_URL=jdbc:postgresql://your-host.pooler.supabase.com:5432/postgres?user=postgres.yourref&password=yourpassword&sslmode=require
GROQ_API_KEY=gsk_your_groq_api_key_here
CLOUDINARY_URL=cloudinary://your_api_key:your_api_secret@your_cloud_name
```

---

### Running with Docker

**1. Build the image:**

```bash
docker build -t local-harvest-connect:latest .
```

**2. Run with an env file (recommended):**

```bash
docker run -p 8080:8080 --env-file .env local-harvest-connect:latest
```

**Or run with inline environment variables:**

```bash
docker run -p 8080:8080 \
  -e SUPABASE_URL="jdbc:postgresql://..." \
  -e GROQ_API_KEY="gsk_..." \
  -e CLOUDINARY_URL="cloudinary://..." \
  local-harvest-connect:latest
```

**3. Open the app:**

```
http://localhost:8080
```

---

### Running Locally (Maven)

**1. Set environment variables in your shell or in `src/main/resources/env.properties`:**

```properties
SUPABASE_URL=jdbc:postgresql://...
GROQ_API_KEY=gsk_...
CLOUDINARY_URL=cloudinary://...
```

**2. Build and run:**

```bash
mvn clean package -DskipTests
java -jar target/*.war
```

---

## User Roles

| Role | Registration | Access |
|---|---|---|
| **Admin** | Created via first-run setup wizard at `/setup` | Full platform management |
| **Farmer** | Self-register → Admin must approve | Listings, orders, analytics, AI chat |
| **Buyer** | Self-register → immediate access | Marketplace, cart, orders, AI chat |

> On first launch with an empty database, the app automatically redirects to `/setup` to create the initial admin account.

---

## AI Features

### 🤖 HarvestBot (Groq LLaMA 3.1)

HarvestBot is the platform's AI chat assistant, powered by **Groq's LLaMA 3.1 8B Instant** model.

- Personalized per user role (Admin / Farmer / Buyer)
- Injected with **live database context** on every request — never hallucinates counts, names, or statuses
- **Web search automatically activated** when farmers ask about market trends, popular produce, or what to grow in South Africa
- Detects 30+ trigger keywords to decide when to search

**API endpoint:** `POST /api/chat`

```json
// Request
{ "message": "What vegetables are in demand right now?", "page": "farmer" }

// Response
{ "reply": "HarvestBot's answer here..." }
```

---

### 💰 AI Price Suggestions (DeepNetts Neural Network)

A neural network model trained on historical produce pricing data suggests an optimal price per listing.

**Inputs:** crop name, grade (A/B/C), weight (kg), region  
**Output:** suggested price per kg (ZAR)

**API endpoint:** `POST /api/ai/price`

```
?cropName=Tomatoes&grade=A&weightKg=50&region=Limpopo
```

```json
{ "suggestedPrice": 23.50 }
```

---

## Reporting & Exports

Four management reports are available to Admins, all exportable to **CSV**:

| Report | Filter Options | Description |
|---|---|---|
| Procurement Log | Status, Date Range | All orders and their statuses |
| Market Supply | Category, Province | Active produce listings |
| Farmer Performance | Verified status, Province | Farmer registration and activity |
| Management Summary | Top N, Recent N | Platform-wide KPIs |

---

## Project Structure

```
src/
├── main/
│   ├── java/com/localharvestconnect/
│   │   ├── ai/                  # DeepNetts model trainer
│   │   ├── config/              # Security, exception handler, first-run filter
│   │   ├── controllers/         # Spring MVC & REST controllers (10 total)
│   │   ├── ejbs/                # EJB session beans (reporting, pricing, orders)
│   │   ├── models/              # JPA entities (User, Produce, Order, etc.)
│   │   ├── repositories/        # Spring Data JPA repositories
│   │   └── services/            # Business logic, AI context, Cloudinary
│   └── resources/
│       ├── application.properties
│       ├── env.properties        # Local dev only — DO NOT COMMIT
│       ├── models/
│       │   └── pricing_model.dnet  # Pre-trained DeepNetts model
│       ├── static/              # CSS, JS, images
│       └── templates/           # Thymeleaf HTML templates
Dockerfile
pom.xml
```

---

## Contributing

1. Fork the repository
2. Create a feature branch: `git checkout -b feature/your-feature`
3. Commit your changes: `git commit -m "Add your feature"`
4. Push to the branch: `git push origin feature/your-feature`
5. Open a Pull Request

> Please ensure no real credentials are committed. Always use environment variables or `env.properties` (gitignored) for secrets.

---

*Built with ☕ Java, 🌿 Spring Boot, and 🤖 AI — for the farmers and buyers of South Africa.*