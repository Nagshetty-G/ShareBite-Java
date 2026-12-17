# ShareBite — Viva Concepts Mapping, Teamwork & Q&A

## 1. Java Concepts Used (Quick Viva Reference)

| Concept | Where Implemented (Class / File) |
| :--- | :--- |
| **Classes, Objects, Constructors (Default, Param, Copy)** | `User.java`, `Donor.java`, `Receiver.java`, `FoodDonation.java`, `GeoLocation.java` |
| **Encapsulation & Setter Validation** | Private fields + validated setters in `User.java`, `GeoLocation.java`, `FoodDonation.java`, `Feedback.java` |
| **Access Modifiers (`public`/`protected`/`package-private`/`private`)** | `User.java` (`internalAuditTag` package-private, `formatBaseIdentity()` protected) |
| **`static` & `final`** | `User.totalUsersCreated`, `FoodDonation.MAX_SERVINGS`, `DistanceUtil.EARTH_RADIUS_KM`, Singletons `DBConnection` & `SessionManager` |
| **Inheritance** | `abstract class User` → `Donor`, `Receiver`, `DeliveryPerson`, `Admin` |
| **Method Overriding & Polymorphism** | `getDashboardTitle()` & `toString()` overridden; `AuthService.getDashboardTitlesPolymorphic(List<User>)` |
| **Method Overloading** | `DonationService.searchDonations(String)`, `searchDonations(FoodType)`, `searchDonations(double, double, double)` |
| **Abstract Classes & Interfaces** | `User` (abstract), `Notifiable`, `Exportable`, `CrudDao<T, ID>` |
| **Generics** | `CrudDao<T, ID>`, `Result<T>`, `CollectionUtil.filterWithIterator(List<T>, Predicate<T>)` |
| **Enums with Fields & Methods** | `Role`, `DonationStatus` (`canTransitionTo`), `FoodType` (`isVegetarian`), `Language` |
| **Collections & Iterators** | `ArrayList`, `HashMap` (`ChatbotService`), `HashSet`/`TreeSet` (`CollectionUtil`), `TreeMap` (`DonationDao`), `PriorityQueue` (`DistanceUtil`), `Iterator` (`CollectionUtil`) |
| **Lambdas & Streams** | `ReceiverDashboardController.handleFilter()`, `DonationService`, `DeliveryService`, `AuthService` |
| **Custom & Built-in Exceptions** | `InvalidInputException`, `AuthenticationException`, `DuplicateUserException`, `DonationExpiredException`, `DonationAlreadyClaimedException`, `DatabaseException` |
| **File I/O** | `CsvUtil.java` (CSV export/import), `ActivityLogger.java` (`logs/sharebite-activity.log`), `ConfigManager.java` (`config.properties`) |
| **Multithreading** | `ExpirySchedulerService` (`ScheduledExecutorService`), `LoginController` & `ChatbotController` (`Task` + `Platform.runLater`) |
| **JDBC & Transactions** | `DBConnection`, `UserDao`, `DonationDao.claimDonation()` (`FOR UPDATE`, `commit`/`rollback`), `TaskDao` |
| **JavaFX Animations & i18n** | `AnimationHelper` (`Fade`, `Translate`, `Scale`, `Parallel`, `Sequential`, `Timeline`), `I18nManager` (6 UTF-8 `ResourceBundle`s) |

---

## 2. 4-Member Team Work Division

| Member | Owned Module | Packages / Files | Screens | Tests |
| :--- | :--- | :--- | :--- | :--- |
| **Member 1** | Core OOP, Exceptions & Auth | `model.*`, `exception.*`, `util.PasswordUtil`, `SessionManager`, `ValidationUtil`, `dao.UserDao`, `service.AuthService` | `splash.fxml`, `role_selection.fxml`, `login.fxml`, `register.fxml` | `ValidationUtilTest` |
| **Member 2** | Donor & Lifecycle | `dao.DonationDao`, `service.DonationService`, `ExpirySchedulerService`, `util.CsvUtil` | `donor_dashboard.fxml` | `DonationStatusTest`, `DonationServiceTest` |
| **Member 3** | Receiver, Maps & Delivery | `util.DistanceUtil`, `dao.TaskDao`, `service.DeliveryService`, `map.html` | `receiver_dashboard.fxml`, `delivery_dashboard.fxml`, `map_view.fxml` | `DistanceUtilTest`, `DonationDaoTest` |
| **Member 4** | Admin, i18n, Chatbot & UI Polish | `dao.NotificationDao`, `FeedbackDao`, `AdminService`, `ChatbotService`, `I18nManager`, `AnimationHelper`, CSS | `admin_dashboard.fxml`, `top_bar.fxml`, `chatbot_drawer.fxml` | Chatbot & i18n manual matrix |

---

## 3. Sample Viva Q&A
1. **Why use `PreparedStatement` instead of `Statement`?**  
   Prevents SQL injection, handles type conversion safely, and improves query plan reuse.
2. **How do you prevent two receivers from claiming the same food simultaneously?**  
   `DonationDao.claimDonation()` disables auto-commit, locks the row with `SELECT ... FOR UPDATE`, verifies status is `POSTED` and not expired, updates the row, inserts a `delivery_tasks` row, and calls `commit()` (or `rollback()` on failure).
3. **How does the app work without internet?**  
   `ChatbotService` falls back to a `HashMap` FAQ, `DistanceUtil` computes Haversine distances locally in Java, and `map.html` displays `"Map needs internet"` while manual lat/lng entry keeps all workflows functional.
4. **Why `Platform.runLater` in JavaFX?**  
   JavaFX UI nodes can only be mutated on the JavaFX Application Thread; background `Task` / `Thread` results must be marshaled back via `Platform.runLater` or `Task.setOnSucceeded`.
