# 🏙️ Smart-City-Guide — Advanced Java Full-Stack Web Application.

[![Java](https://img.shields.io/badge/Java-17%2B-orange.svg)](https://www.oracle.com/java/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.2.5-brightgreen.svg)](https://spring.io/projects/spring-boot)
[![Spring Security](https://img.shields.io/badge/Spring%20Security-6.x-blue.svg)](https://spring.io/projects/spring-security)
[![Thymeleaf](https://img.shields.io/badge/Thymeleaf-3.x-green.svg)](https://www.thymeleaf.org/)
[![Database](https://img.shields.io/badge/Database-MySQL%20%7C%20H2-blue.svg)](https://www.mysql.com/)

> **Smart-City-Guide**: An enterprise-grade Advanced Java Full-Stack Web Application for smart city exploration, urban tourism, and travel itinerary planning.

---

## 📌 1. Project Overview & Objectives

**SmartCity Guide** bridges the gap between urban exploration and modern smart tourism services. Focusing on **New Delhi** as the flagship demonstration city (with an extensible architecture supporting Mumbai, Jaipur, Bengaluru, and more), the platform enables citizens and tourists to:

1. **Discover Cities & Sights:** Search, filter by category (*Historical Sites, Museums, Parks & Gardens, Shopping, Restaurants, Entertainment, Religious Sites*), and view coordinates on interactive Leaflet OpenStreetMap.
2. **Interactive Trip Planner:** Schedule multi-day itineraries, organize daily visit sequences, and monitor travel expenses against a user-defined budget.
3. **Budget Health Indicators:** Automated real-time calculations comparing total estimated costs to the allocated budget, providing instant visual indicators if a budget is exceeded.
4. **Community Reviews & Ratings:** 5-star rating system with verified visitor reviews and administrative content moderation.
5. **Personal Bookmarks (Favourites):** Quick one-click bookmarking of attractions accessible from user profiles.
6. **Administrative Governance:** Dedicated Admin Portal with role guards (`hasRole('ADMIN')`) to manage cities, attractions, categories, reviews, and platform users.

---

## 🛠️ 2. Technology Stack

| Layer | Technology | Details |
| :--- | :--- | :--- |
| **Language** | Java 17 LTS | Modern LTS Java syntax, records, and streams |
| **Framework** | Spring Boot 3.2.5 | Spring MVC, Spring Validation, Spring Actuator |
| **Security** | Spring Security 6 | BCrypt password hashing, role-based authorization, CSRF protection |
| **Persistence / ORM** | Spring Data JPA / Hibernate | Declarative repositories, entity relationships, paging and sorting |
| **Database** | MySQL 8.x / Embedded H2 | MySQL for production; embedded H2 for zero-config viva demonstrations |
| **Template Engine** | Thymeleaf 3 | Server-side rendering with Spring Security 6 dialect |
| **Frontend Styling** | Vanilla CSS + Bootstrap 5.3 | Custom travel-tech design system, responsive grids, Bootstrap Icons |
| **Geospatial Maps** | Leaflet.js | OpenStreetMap tiles, interactive markers, and popup tooltips |
| **API Documentation** | SpringDoc OpenAPI 2.3 | Swagger UI interactive documentation at `/swagger-ui` |
| **Testing** | JUnit 5 Jupiter & Mockito | Unit tests for service layers, entity rules, and context loading |

---

## 🏗️ 3. Architecture & Design Patterns

The project follows a clean **Layered Architecture** adhering to separation of concerns:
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
- **Repository Pattern:** Abstracts data storage operations using Spring Data JPA.
- **Service Layer Pattern:** Encapsulates business logic, validation, and transaction boundaries (`@Transactional`).
- **DTO (Data Transfer Object) Pattern:** Prevents over-posting and separates HTTP payload representations from database models.
- **Builder Pattern (Lombok):** Immutable, readable instantiation of domain entities.
- **Centralized Exception Handling:** `@ControllerAdvice` managing custom error boundaries (`404.html`, `403.html`, `500.html`).

---

## 🔑 4. Demo Accounts & Pre-Seeded Credentials

The database automatically seeds test accounts and attractions on initial startup via `DataSeeder`:

| Role | Username | Password | Capabilities |
| :--- | :--- | :--- | :--- |
| **Administrator** | `admin` | `Admin@2024` | System control center, CRUD for cities & places, category editor, user management, review moderation |
| **Regular User** | `demo` | `Demo@2024` | Trip planner, day-by-day scheduling, bookmarking favorites, writing reviews, updating profile |

---

## 🚀 5. How to Run Locally

### Option A: Zero-Setup Demonstration (Embedded H2)
Run immediately without installing or configuring MySQL:
```bash
mvn spring-boot:run "-Dspring-boot.run.profiles=h2"
```
* **Application URL:** [http://localhost:8080](http://localhost:8080)
* **Interactive Map:** [http://localhost:8080/map](http://localhost:8080/map)
* **Swagger API Documentation:** [http://localhost:8080/swagger-ui](http://localhost:8080/swagger-ui)
* **H2 Database Console:** [http://localhost:8080/h2-console](http://localhost:8080/h2-console)  
  *(JDBC URL: `jdbc:h2:mem:smartcity_guide`, User: `sa`, Password: empty)*

### Option B: Production MySQL Setup
1. Create the database:
   ```sql
   CREATE DATABASE smartcity_guide CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
   CREATE USER 'smartcity'@'localhost' IDENTIFIED BY 'SmartCity@2024';
   GRANT ALL PRIVILEGES ON smartcity_guide.* TO 'smartcity'@'localhost';
   FLUSH PRIVILEGES;
   ```
2. Run standard Spring Boot command:
   ```bash
   mvn spring-boot:run
   ```

---

## 🧪 6. Automated Testing

Execute the JUnit 5 test suite:
```bash
mvn clean test
```
The test suite validates:
- `SmartCityGuideApplicationTests`: ApplicationContext startup, beans wiring, and H2 database integration.
- `CityServiceTest`: Active city retrieval, search queries, soft deletion, and error handling.
- `TripServiceTest`: Itinerary scheduling, chronological date validation, user authorization guards, and budget calculations.

---

## 🎓 7. Academic Viva & Defense Questions

1. **Q: How does Spring Security authenticate users in this project?**  
   *A:* Spring Security intercepts incoming HTTP requests via `SecurityFilterChain`. The `CustomUserDetailsService` queries `UserRepository` for user credentials. The entered password is encrypted and compared with `BCryptPasswordEncoder`. Authentication state is preserved within `SecurityContextHolder`.

2. **Q: How does the budget-tracking feature calculate and warn users?**  
   *A:* Within `Trip.java`, `@Transient` methods `getTotalEstimatedCost()` and `isBudgetExceeded()` aggregate `place.estimatedCost` across all scheduled `TripItem` records. If the total exceeds the trip's allocated budget, the UI renders dynamic warning alerts on the itinerary screen.

3. **Q: Why use `@Transactional(readOnly = true)` on service read operations?**  
   *A:* It optimizes Hibernate performance by disabling snapshot creation and dirty checking for managed entities, speeding up query execution and reducing memory overhead.

4. **Q: How are SQL injection and XSS vulnerabilities mitigated?**  
   *A:* SQL injection is prevented by Spring Data JPA parameterized queries (JPQL/HQL). XSS is mitigated through Thymeleaf's automatic HTML entity escaping (`th:text`).

---

**Smart-City-Guide** — Advanced Java Full-Stack Project  
Developed with Spring Boot 3, Thymeleaf & MySQL.
