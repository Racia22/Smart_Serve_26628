# SmartServe - Artisan Services Marketplace 🛠️🚀

SmartServe is a robust Spring Boot application designed to connect professional artisans (providers) with clients. This platform manages a complex service ecosystem including hierarchical location management, service bookings, and provider reviews.

---

## 🏗️ System Architecture

![Entity Relationship Diagram](ERD.png)

SmartServe is built on a relational database model with **8 core tables**, ensuring data integrity and comprehensive management:

1.  **UserAccount**: Central user entity with roles (CLIENT, PROVIDER, ADMIN).
2.  **UserDetail**: A **One-to-One (1:1)** relationship table storing sensitive profile data (National ID, emergency contacts).
3.  **Location**: A **Hierarchical (5-level)** geographical system (Province -> District -> Sector -> Cell -> Village).
4.  **Category**: Large groups for grouping similar services (e.g., Plumbing, Electricity).
5.  **Skill**: Professional certifications and capabilities linked to providers.
6.  **Service**: Specific offerings by providers within a category.
7.  **Booking**: The transaction record for a scheduled service.
8.  **Review**: Feedback and rating system for evaluation and quality control.

---

## 🌟 Key Technical Features

### 1. Hierarchical Deep-Search
We implemented a recursive/deep-join search logic. You can search for users at any level:
-   **Village Search**: Find users in a specific village.
-   **Province Search**: Automatically aggregates all users across all sub-districts, sectors, cells, and villages within that province.

### 2. Set-Null Deletion Policy (Soft Disassociation)
To ensure data preservation:
-   When a **Location** (e.g., Village) is deleted, the **Users** associated with it are **NOT deleted**.
-   Instead, their `location_id` is automatically set to `NULL`, allowing them to remain in the system (Soft Disassociation).

### 3. Comprehensive CRUD
Every single one of the 8 tables supports full Create, Read, Update (PUT/PATCH), and Delete operations via dedicated REST controllers.

---

## 🚀 Getting Started

### Prerequisites
-   **Java 17+**
-   **Maven 3.8+**
-   **MySQL Server** (Running on port 3306)

### Installation
1.  **Clone the project**:
    ```bash
    git clone [repository-url]
    cd Smart_Serve_26628 
    ```
2.  **Configure Database**:
    Update `src/main/resources/application.properties` with your MySQL credentials:
    ```properties
    spring.datasource.url=jdbc:mysql://localhost:3306/smartserve_db
    spring.datasource.username=your_username
    spring.datasource.password=your_password
    ```
3.  **Build and Run**:
    ```bash
    mvn clean spring-boot:run
    ```

---

## 🧪 Testing with Postman

We have provided an **Exhaustive Testing Suite** to verify all requirements:

1.  **Import**: `SmartServe_Full_CRUD.json` into Postman.
2.  **Real API URLs**: Every endpoint is pre-configured with `http://localhost:8082`.
3.  **Automatic ID Tracking**: The collection uses scripts to pass IDs between requests automatically. 
4.  **Sequential Test**: Follow folders 1 through 8 to setup a complete working environment in 2 minutes.

---

## 📖 Evaluation Guides
-   [Viva Preparation Guide](viva_guide.md)
-   [ERD Design Logic](erd_guide.md)
-   [API URL Checklist](Postman_Test_Data.md)

---
Developed as part of the Advanced Java Assessment. 🌻
