# ShareBite — Problem Statement, Requirements & System Design

> **Tagline:** *"Share a bite, share hope — No food wasted, no one hungry"*

---

## 1. Problem Statement
Every day, significant quantities of safe, edible surplus food are discarded by restaurants, hotels, caterers, function halls, event organizers, and households. Simultaneously, old age homes, orphanages (*anath ashrams*), NGOs, and community kitchens struggle with daily food shortages and rising procurement costs. The core gap is **real-time coordination and trust**: donors lack a fast, verified channel to list perishable surplus food with pickup windows, while receivers and volunteer delivery persons lack a structured, location-aware way to discover, claim, and transport food before it spoils.

---

## 2. Objectives
1. **Minimize Food Waste:** Enable donors to post surplus food in under a minute with quantity, dietary type (Veg/Non-Veg), preparation time, and best-before expiry.
2. **Ensure Food Safety & Trust:** Enforce a pre-posting food-safety checklist, admin verification of users, and automatic expiration of stale listings via a background scheduler.
3. **Optimize Last-Mile Logistics:** Match receivers and delivery volunteers with nearby donations using the **Haversine distance formula** and interactive **Leaflet/OpenStreetMap** pins.
4. **Support Regional Accessibility:** Provide runtime multi-language switching (English, Hindi, Kannada, Telugu, Tamil, Marathi) and an AI/offline-capable **Chatbot** assistant.
5. **Maintain Strict Engineering Standards:** Implement a clean, layered pure Java 17 + JavaFX + plain JDBC (MySQL) architecture suitable for a 4-student team.

---

## 3. Users & Stakeholders

| Stakeholder | Role in ShareBite | Primary Goals |
| :--- | :--- | :--- |
| **Donor** | Restaurants, hotels, caterers, function halls, event organizers, households | Post surplus food quickly, track claims/pickups, view impact history |
| **Receiver** | Old age homes, orphanages (*anath ashrams*), NGOs, community kitchens | Browse nearby safe food, filter by distance/diet/expiry, claim & confirm receipt |
| **Delivery Person** | Volunteer riders / middle persons | Toggle availability, accept nearest pickup tasks, update `PICKED_UP` → `DELIVERED` |
| **Admin** | Platform moderator / coordinator | Verify/approve registrations, monitor all donations, view impact analytics |
| **End Beneficiaries** | Residents of old age homes, orphans, daily-wage earners | Receive timely, hygienic meals (indirect beneficiaries) |

---

## 4. Functional & Non-Functional Requirements

### 4.1 Functional Requirements
- **FR1 (Authentication & RBAC):** Separate login/registration screens per role (`DONOR`, `RECEIVER`, `DELIVERY_PERSON`, `ADMIN`) with salted SHA-256 password hashing and `SessionManager` singleton.
- **FR2 (Donor Workflow):** Complete food-safety checklist; post food (name, veg/non-veg, servings, prepared time, best-before time, address, lat/lng, pickup window, notes); view/cancel own donations; view donation history in `TableView`.
- **FR3 (Receiver Workflow):** Browse `POSTED` donations (list + map), filter by distance, food type, minimum quantity, and expiry; claim donation atomically (JDBC transaction); confirm delivery receipt; submit rating/feedback.
- **FR4 (Delivery Workflow):** Toggle online/available status; view `CLAIMED` tasks sorted nearest-first; accept task (`ASSIGNED`); update status `PICKED_UP` → `DELIVERED`.
- **FR5 (Admin Workflow):** Approve or reject pending user registrations; inspect all donations; view aggregate statistics (meals saved, active donors, completed deliveries) and chart.
- **FR6 (Auto-Expiry & Notifications):** Background `ScheduledExecutorService` marks expired `POSTED` donations as `EXPIRED` and creates in-app notifications.
- **FR7 (i18n & Config):** Runtime language switching (`en`, `hi`, `kn`, `te`, `ta`, `mr`) persisted in `config.properties`.
- **FR8 (Maps & Chatbot):** Embedded `WebView` Leaflet map with Java ↔ JS bridge; floating AI Chatbot with `HttpClient` LLM integration + offline `HashMap` FAQ fallback.

### 4.2 Non-Functional Requirements
- **NFR1 (Performance):** UI must remain responsive; all DB/HTTP/expiry tasks run off the JavaFX Application Thread (`Task` / `ScheduledExecutorService` + `Platform.runLater`).
- **NFR2 (Security):** No plain-text passwords; all SQL uses `PreparedStatement` (zero string concatenation); API keys read from environment variables.
- **NFR3 (Reliability):** Atomic JDBC transactions (`commit`/`rollback`) prevent double-claiming of the same donation; offline fallbacks for Maps and Chatbot.
- **NFR4 (Usability):** Accessible green/orange palette, dark theme option, inline validation, loading indicators, toast notifications, and Indian-script font support (Noto Sans).
- **NFR5 (Maintainability):** Strict 4-layer architecture (`UI → Service → DAO → Database`) with clean module ownership for 4 developers.

---

## 5. Constraints & Assumptions
- **Constraints:** Pure Java 17+, JavaFX (FXML + CSS), plain JDBC with MySQL (`sharebite_db`), Maven build. No Spring, Hibernate/JPA, or web frameworks.
- **Assumptions:** MySQL 8.0+ is running locally or on a reachable host; internet is optional (required only for live OpenStreetMap tiles and online LLM API; core app, Haversine sorting, and FAQ chatbot work offline).

---

## 6. System Architecture & Team Module Split

```
+-------------------------------------------------------------------+
|                        UI LAYER (JavaFX)                          |
|  FXML + CSS + Controllers + SceneNavigator + AnimationHelper      |
+-------------------------------------------------------------------+
                                  |
                                  v
+-------------------------------------------------------------------+
|                         SERVICE LAYER                             |
|  AuthService | DonationService | DeliveryService | AdminService   |
|  NotificationService | ChatbotService | ExpirySchedulerService    |
+-------------------------------------------------------------------+
                                  |
                                  v
+-------------------------------------------------------------------+
|                           DAO LAYER                               |
|  CrudDao<T, ID> | DBConnection (Singleton)                        |
|  UserDao | DonationDao | TaskDao | NotificationDao | FeedbackDao  |
+-------------------------------------------------------------------+
                                  |
                                  v
+-------------------------------------------------------------------+
|                      DATABASE LAYER (MySQL)                       |
|  sharebite_db (8 normalized tables + constraints + transactions)  |
+-------------------------------------------------------------------+
```

### 4-Member Team Module Division
1. **Member 1 — Core Models, Exceptions & Auth:** `model.*`, `exception.*`, `util.PasswordUtil`, `util.SessionManager`, `util.ValidationUtil`, `dao.UserDao`, `service.AuthService`, Splash/Role/Login/Register UI.
2. **Member 2 — Donor & Donation Lifecycle:** `dao.DonationDao`, `service.DonationService`, `service.ExpirySchedulerService`, `util.CsvUtil`, Donor Dashboard UI & Food-Safety Checklist.
3. **Member 3 — Receiver, Maps & Delivery:** `util.DistanceUtil`, `dao.TaskDao`, `service.DeliveryService`, `map.html` + `MapViewController`, Receiver & Delivery Dashboards.
4. **Member 4 — Admin, i18n, Chatbot & Notifications:** `dao.NotificationDao`, `dao.FeedbackDao`, `service.AdminService`, `service.ChatbotService`, `i18n.I18nManager`, `ui.animation.*`, Admin Dashboard & Chatbot Drawer.

---

## 7. Design Diagrams (Mermaid)

### 7.1 Use-Case Diagram
```mermaid
flowchart LR
    Donor((Donor))
    Receiver((Receiver))
    Delivery((Delivery Person))
    Admin((Admin))

    subgraph ShareBite System
        UC1([Register & Login])
        UC2([Post Surplus Food])
        UC3([Cancel / View History])
        UC4([Browse & Filter Food])
        UC5([Claim Food Donation])
        UC6([Confirm Receipt & Rate])
        UC7([Toggle Availability])
        UC8([Accept & Deliver Task])
        UC9([Approve / Reject Users])
        UC10([View Analytics & Reports])
        UC11([Use AI Chatbot & Map])
    end

    Donor --> UC1
    Donor --> UC2
    Donor --> UC3
    Donor --> UC11

    Receiver --> UC1
    Receiver --> UC4
    Receiver --> UC5
    Receiver --> UC6
    Receiver --> UC11

    Delivery --> UC1
    Delivery --> UC7
    Delivery --> UC8
    Delivery --> UC11

    Admin --> UC1
    Admin --> UC9
    Admin --> UC10
```

### 7.2 Activity Diagram (Donation Lifecycle)
```mermaid
stateDiagram-v2
    [*] --> POSTED : Donor completes safety checklist & posts
    POSTED --> CLAIMED : Receiver claims (DB Transaction)
    POSTED --> CANCELLED : Donor cancels before claim
    POSTED --> EXPIRED : ExpirySchedulerService detects best_before passed
    CLAIMED --> ASSIGNED : Delivery Person accepts task
    CLAIMED --> CANCELLED : Donor/Admin cancels before pickup
    ASSIGNED --> PICKED_UP : Delivery Person collects food
    PICKED_UP --> DELIVERED : Delivery Person hands over & Receiver confirms
    DELIVERED --> [*] : Receiver submits rating & feedback
    CANCELLED --> [*]
    EXPIRED --> [*]
```

### 7.3 Entity-Relationship (ER) Diagram
```mermaid
erDiagram
    USERS ||--o| DONOR_PROFILES : has
    USERS ||--o| RECEIVER_PROFILES : has
    USERS ||--o| DELIVERY_PROFILES : has
    USERS ||--o{ FOOD_DONATIONS : posts
    USERS ||--o{ FOOD_DONATIONS : claims
    FOOD_DONATIONS ||--o| DELIVERY_TASKS : generates
    USERS ||--o{ DELIVERY_TASKS : assigned_to
    USERS ||--o{ NOTIFICATIONS : receives
    FOOD_DONATIONS ||--o{ FEEDBACK : receives
    USERS ||--o{ FEEDBACK : writes

    USERS {
        int id PK
        string name
        string email UK
        string password_hash
        string phone
        string role
        string status
        timestamp created_at
    }
    DONOR_PROFILES {
        int user_id PK,FK
        string organization_name
        string donor_type
        string address
        double latitude
        double longitude
    }
    RECEIVER_PROFILES {
        int user_id PK,FK
        string organization_name
        string receiver_type
        int capacity_servings
        string address
        double latitude
        double longitude
    }
    DELIVERY_PROFILES {
        int user_id PK,FK
        string vehicle_type
        boolean is_available
        double current_lat
        double current_lng
    }
    FOOD_DONATIONS {
        int id PK
        int donor_id FK
        int claimed_by_receiver_id FK
        string food_name
        string food_type
        int quantity_servings
        datetime prepared_time
        datetime best_before_time
        string pickup_window
        string pickup_address
        double latitude
        double longitude
        string notes
        string status
        timestamp created_at
    }
    DELIVERY_TASKS {
        int id PK
        int donation_id UK,FK
        int delivery_person_id FK
        string status
        timestamp assigned_at
        timestamp picked_up_at
        timestamp delivered_at
    }
    NOTIFICATIONS {
        int id PK
        int user_id FK
        string title
        string message
        boolean is_read
        timestamp created_at
    }
    FEEDBACK {
        int id PK
        int donation_id FK
        int from_user_id FK
        int rating
        string comment
        timestamp created_at
    }
```

### 7.4 Class Diagram (Core OOP Hierarchy & Layers)
```mermaid
classDiagram
    class User {
        <<abstract>>
        -int id
        -String name
        -String email
        -String passwordHash
        -Role role
        +getDashboardTitle()* String
        +toString() String
    }
    class Donor {
        -String organizationName
        -String donorType
        +getDashboardTitle() String
        +exportSummary() String
    }
    class Receiver {
        -String organizationName
        -int capacityServings
        +getDashboardTitle() String
        +notify(String msg) void
    }
    class DeliveryPerson {
        -String vehicleType
        -boolean available
        +getDashboardTitle() String
        +notify(String msg) void
    }
    class Admin {
        -String department
        +getDashboardTitle() String
    }
    class Notifiable {
        <<interface>>
        +notify(String message) void
    }
    class Exportable {
        <<interface>>
        +exportSummary() String
    }
    class CrudDao~T, ID~ {
        <<interface>>
        +save(T entity) T
        +findById(ID id) Optional~T~
        +findAll() List~T~
        +update(T entity) boolean
        +delete(ID id) boolean
    }
    class FoodDonation {
        -int id
        -String foodName
        -FoodType foodType
        -int quantityServings
        -DonationStatus status
        -GeoLocation location
    }

    User <|-- Donor
    User <|-- Receiver
    User <|-- DeliveryPerson
    User <|-- Admin
    Exportable <|.. Donor
    Notifiable <|.. Receiver
    Notifiable <|.. DeliveryPerson
    Donor "1" --> "*" FoodDonation : posts
```
