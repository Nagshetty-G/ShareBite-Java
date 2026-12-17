# ShareBite — Final Project Report

## 1. Abstract
ShareBite is a desktop food-redistribution platform built in pure Java 17, JavaFX, and plain JDBC (MySQL). It bridges the last-mile gap between surplus food generators (hotels, caterers, function halls, households) and food-insecure communities (old age homes, *anath ashrams*, NGOs, community kitchens) through verified role-based workflows, Haversine distance matching, interactive OpenStreetMap pins, multi-language support (6 Indian/English locales), and an AI/offline-capable helper chatbot.

## 2. Problem Statement & Objectives
*(See detailed breakdown in `docs/01_problem_statement_and_design.md`.)*
- Reduce daily edible food waste at events and hospitality hubs.
- Enforce food-safety verification and time-bound expiry (`best_before_time`).
- Prevent race conditions when multiple receivers claim the same listing.

## 3. Requirements & System Architecture
- **4-Layer Architecture:** `UI (FXML/CSS/Controllers)` → `Service (Business Logic & Threads)` → `DAO (CrudDao + PreparedStatement)` → `Database (MySQL sharebite_db)`.
- **Design Diagrams:** Use-Case, Donation Lifecycle State/Activity, ER Diagram (8 tables), and OOP Class Diagram are included in `docs/01_problem_statement_and_design.md`.

## 4. Module Description
1. **Auth & RBAC Module:** Role-adaptive Login/Register screens, `PasswordUtil` (salted SHA-256), `SessionManager` singleton.
2. **Donor Module:** Food-safety checklist, surplus posting, `TableView` history, cancellation, CSV export (`CsvUtil`).
3. **Receiver & Map Module:** Distance/diet/quantity filters, `PriorityQueue` nearest-first sorting, Leaflet `WebView` map with `JSObject` bridge, atomic claiming, receipt confirmation & feedback.
4. **Delivery Module:** Availability toggle, distance-sorted open tasks, `ASSIGNED → PICKED_UP → DELIVERED` workflow.
5. **Admin, i18n & AI Module:** User approval/rejection, `Timeline` animated impact counters, `BarChart`, 6-language `ResourceBundle`, `ExpirySchedulerService`, and `ChatbotService`.

## 5. Database Design
`sharebite_db` consists of 8 normalized `InnoDB` tables (`users`, `donor_profiles`, `receiver_profiles`, `delivery_profiles`, `food_donations`, `delivery_tasks`, `notifications`, `feedback`) with foreign keys, `CHECK` constraints, and indexes.

## 6. Key Algorithms
### 6.1 Haversine Distance Formula (`DistanceUtil`)
Computes great-circle distance $d$ between $(lat_1, lng_1)$ and $(lat_2, lng_2)$ using Earth radius $R = 6371.0\text{ km}$:
$$a = \sin^2(\Delta\phi/2) + \cos\phi_1 \cos\phi_2 \sin^2(\Delta\lambda/2), \quad d = 2R \cdot \operatorname{atan2}(\sqrt{a}, \sqrt{1-a})$$
Donations are ordered nearest-first using a `PriorityQueue<FoodDonation>`.

### 6.2 Donation Lifecycle State Machine (`DonationStatus`)
`POSTED → CLAIMED → ASSIGNED → PICKED_UP → DELIVERED`, with terminal states `EXPIRED` (via `ScheduledExecutorService`) and `CANCELLED`. Double-claiming is prevented via `SELECT ... FOR UPDATE` inside a JDBC transaction (`commit`/`rollback`).

## 7. Implementation Details & Testing
- All UI-blocking operations (login, AI chatbot HTTP calls, expiry checks) execute on background threads (`Task`, `ScheduledExecutorService`) and update JavaFX via `Platform.runLater`.
- 22 documented test cases (`docs/03_test_cases.md`) and 5 JUnit 5 test classes (`src/test/java/com/sharebite/`).

## 8. Results, Conclusion & Future Scope
- **Results:** Complete end-to-end desktop application with zero external web frameworks, offline-resilient Map & Chatbot, and runtime switching across 6 languages.
- **Future Scope:** Mobile companion app (Android), live GPS tracking via WebSockets, and automated cold-chain IoT temperature alerts.
