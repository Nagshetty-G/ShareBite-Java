# ShareBite — *Share a Bite, Share Hope*

> **"No food wasted, no one hungry"**  
> A pure Java 17 + JavaFX + plain JDBC (MySQL) desktop application connecting surplus food from hotels, restaurants, caterers, function halls, and households with old age homes, orphanages (*anath ashrams*), NGOs, and community kitchens.

---

## Tech Stack (Strict Course Constraints)
- **Language:** Pure Java 17+
- **GUI:** JavaFX 21 (FXML + CSS, Light & Dark themes, 6-language runtime i18n)
- **Database:** MySQL 8.0+ via plain JDBC (`PreparedStatement`, transactions, `try-with-resources`) — **no Spring, no Hibernate/JPA**
- **Maps:** Leaflet + OpenStreetMap inside JavaFX `WebView` (`JSObject` bridge) + Haversine distance sorting
- **AI Chatbot:** `java.net.http.HttpClient` + `Gson` (with offline `HashMap` FAQ fallback)
- **Build & Test:** Maven + JUnit 5

---

## Setup & Run Instructions

### 1. Prerequisites
- **JDK 17 or 21** (`java -version` should show `17.x` or `21.x`)
- **Apache Maven 3.9+** (`mvn -v`)
- **MySQL 8.0+** running locally

### 2. Initialize the MySQL Database
Run the schema and seed scripts in MySQL Workbench or CLI:
```sql
SOURCE sql/01_schema.sql;
SOURCE sql/02_seed_data.sql;
```
Update `config/db.properties` (copied from `config/db.properties.example`) with your MySQL username and password.

### 3. (Optional) Enable Live AI Chatbot
Set an environment variable before launching:
```powershell
$env:SHAREBITE_AI_API_KEY="your-openai-api-key"
```
*(If unset or offline, the Chatbot automatically uses the built-in offline FAQ `HashMap`.)*

### 4. Build, Test & Launch
```powershell
mvn test
mvn javafx:run
```

---

## Demo Accounts (Seeded Password: `ShareBite@123`)
| Role | Email | Status |
| :--- | :--- | :--- |
| **Admin** | `admin@sharebite.org` | `APPROVED` |
| **Donor** | `donor1@sharebite.org` | `APPROVED` |
| **Receiver** | `receiver1@sharebite.org` | `APPROVED` |
| **Receiver (Pending)** | `receiver2@sharebite.org` | `PENDING` (for Admin approval demo) |
| **Delivery Person** | `delivery1@sharebite.org` | `APPROVED` |
