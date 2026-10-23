# 🏙️ SmartCity Guide — Advanced Java Full-Stack Project

[![Java](https://img.shields.io/badge/Java-17%2B-orange.svg)](https://www.oracle.com/java/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.2.5-brightgreen.svg)](https://spring.io/projects/spring-boot)
[![Spring Security](https://img.shields.io/badge/Spring%20Security-6.x-blue.svg)](https://spring.io/projects/spring-security)
[![Thymeleaf](https://img.shields.io/badge/Thymeleaf-3.x-green.svg)](https://www.thymeleaf.org/)
[![Database](https://img.shields.io/badge/Database-MySQL%20%7C%20H2-blue.svg)](https://www.mysql.com/)

An enterprise-grade **Advanced Java Full-Stack Web Application** designed for smart urban exploration, landmark discovery, travel itinerary curation, and city facility navigation. Built with clean software architecture principles, production-level security, and a modern user interface.

---

## 📌 1. Project Overview & Objectives

**SmartCity Guide** bridges the gap between urban exploration and smart city digital services. Focusing primarily on **New Delhi** as the flagship demonstration city (with full extensibility for Mumbai, Jaipur, Bengaluru, etc.), the application allows citizens and tourists to:
1. **Discover Cities & Attractions:** Search, filter by category (Historical, Museums, Parks, Shopping, Dining), and view coordinates on interactive Leaflet OpenStreetMap.
2. **Interactive Trip Planner:** Schedule multi-day itineraries, assign visit sequence, and automatically monitor travel expenses against a defined budget.
3. **User Engagement & Community:** Star rating and review system with moderation, plus personal bookmarking (Favourites).
4. **Administrative Governance:** Dedicated Admin Portal with role guards to oversee cities, places, categories, reviews, and platform users.

---

## 🛠️ 2. Technology Stack

| Layer | Technology |
| :--- | :--- |
| **Language** | Java 17 LTS |
| **Framework** | Spring Boot 3.2.5 |
| **Security** | Spring Security 6 (BCrypt hashing, role-based authorization, CSRF protection) |
| **Persistence / ORM** | Spring Data JPA, Hibernate ORM |
| **Database** | MySQL 8.x (Production) & H2 (Zero-configuration demo mode) |
| **Template Engine** | Thymeleaf 3 with Spring Security 6 dialect |
| **Frontend Styling** | Custom CSS design system, Bootstrap 5.3, Bootstrap Icons |
| **Geospatial Maps** | Leaflet.js with OpenStreetMap tiles |
| **API Documentation** | SpringDoc OpenAPI 2.3 (Swagger UI) |
| **Testing** | JUnit 5 Jupiter, Mockito, Spring Boot Test |

---

## 🏗️ 3. Architecture & Design Patterns

The application strictly implements **Layered Architecture** adhering to separation of concerns:
```
com.smartcityguide
├── config/             # Spring Security, PasswordEncoder, DataSeeder, OpenAPI
├── controller/         # Web MVC Controllers (Public, User, Admin, Auth)
├── dto/                # Data Transfer Objects with Bean Validation (@Valid)
├── entity/             # JPA Entities with relations (@ManyToOne, @OneToMany)
├── exception/          # Custom exceptions & @ControllerAdvice GlobalExceptionHandler
├── repository/         # Spring Data JPA interfaces
└── service/            # Business logic interfaces & implementation classes
```

### Applied Design Patterns
- **Repository Pattern:** Abstracting data access layer via Spring Data JPA.
- **Service Layer Pattern:** Encapsulating transactions (`@Transactional`) and business rules.
- **DTO (Data Transfer Object) Pattern:** Decoupling web input from persistent database entities.
- **Builder Pattern (Lombok):** Clean, immutable object construction for entities and DTOs.
- **Global Exception Handler:** Centralized `@ControllerAdvice` managing HTTP 404, 403, and 500 error boundaries.

---

## 🔑 4. Demo Accounts & Credentials

The database automatically seeds default test accounts on first startup:

| Account Role | Username | Password | Access Capabilities |
| :--- | :--- | :--- | :--- |
| **Administrator** | `admin` | `Admin@2024` | Full access: Admin dashboard, city/place CRUD, category management, review moderation, user management. |
| **Regular User** | `demo` | `Demo@2024` | Trip planning, saving favorites, leaving reviews, editing profile. |

---

## 🚀 5. How to Run Locally

### Option A: Immediate Zero-Setup Run (Using Embedded H2)
No MySQL installation required! The app initializes an in-memory database with pre-loaded Delhi monuments:
```bash
mvn spring-boot:run -Dspring-boot.run.profiles=h2
```
Access the application:
- **Web App:** [http://localhost:8080](http://localhost:8080)
- **H2 Web Console:** [http://localhost:8080/h2-console](http://localhost:8080/h2-console) (JDBC URL: `jdbc:h2:mem:smartcity_guide`, User: `sa`, Password: empty)
- **Swagger API Docs:** [http://localhost:8080/swagger-ui](http://localhost:8080/swagger-ui)

### Option B: Using MySQL Database
1. Create database:
   ```sql
   CREATE DATABASE smartcity_guide CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
   CREATE USER 'smartcity'@'localhost' IDENTIFIED BY 'SmartCity@2024';
   GRANT ALL PRIVILEGES ON smartcity_guide.* TO 'smartcity'@'localhost';
   FLUSH PRIVILEGES;
   ```
2. Run standard Maven command:
   ```bash
   mvn spring-boot:run
   ```

---

## 🧪 6. Automated Testing

Run the automated JUnit 5 test suite:
```bash
mvn clean test
```
The test suite includes:
- `SmartCityGuideApplicationTests`: Verifies Spring Boot ApplicationContext and auto-configuration loading.
- `CityServiceTest`: Unit testing city search, retrieval, soft deletion, and exception handling.
- `TripServiceTest`: Unit testing itinerary scheduling, unauthorized access defense, and budget exceed calculations.

---

## 🎓 7. Academic Viva & Defense Questions

Here are the most frequently asked questions during an Advanced Java college evaluation:

1. **Q: How does Spring Security authenticate users in this project?**  
   *A:* Spring Security intercepts requests via `SecurityFilterChain`. The `UserDetailsService` fetches user credentials from `UserRepository`. Passwords are verified using `BCryptPasswordEncoder`. Session authentication tokens are managed in `SecurityContextHolder`.

2. **Q: How is the budget tracking logic implemented?**  
   *A:* In `Trip.java`, `@Transient` methods `getTotalEstimatedCost()` and `isBudgetExceeded()` aggregate `place.estimatedCost` across all scheduled `tripItems`. If the sum exceeds `trip.budget`, visual warning alerts trigger dynamically on the UI.

3. **Q: Why use `@Transactional(readOnly = true)` on service read methods?**  
   *A:* It optimizes Hibernate database performance by disabling dirty checking and read-write locks, ensuring faster query execution and lower memory overhead.

4. **Q: How are SQL injection and XSS vulnerabilities mitigated?**  
   *A:* SQL injection is prevented by Spring Data JPA parameterized queries. XSS is mitigated through Thymeleaf's automatic HTML entity escaping (`th:text`).

---

**SmartCity Guide** — Advanced Java Full-Stack Project  
Developed with Spring Boot 3, Thymeleaf & MySQL.
