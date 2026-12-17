# ShareBite — 10-Slide Presentation Outline & Live Demo Script

## 10-Slide Presentation Outline
1. **Title Slide:** ShareBite (*Share a Bite, Share Hope*) — Team Members, Course (AAT), Guide.
2. **Problem Statement:** Daily surplus food waste vs. hunger in old age homes & *anath ashrams*.
3. **Objectives & Stakeholders:** Donors, Receivers, Delivery Volunteers, Admin.
4. **System Architecture:** 4-Layer Pure Java 17 + JavaFX + Plain JDBC + MySQL (`sharebite_db`).
5. **Database & ER Design:** 8 normalized tables, foreign keys, `CHECK` constraints, atomic transactions.
6. **Java OOP & Design Patterns:** `User` hierarchy, `Notifiable`/`Exportable`, `CrudDao<T,ID>`, Singletons, `Result<T>`.
7. **Key Algorithms:** Haversine + `PriorityQueue` sorting & `DonationStatus` lifecycle state machine.
8. **GUI, Animations & Multilingual Support:** Splash intro, Light/Dark themes, 6 Indian/English languages.
9. **Maps, AI Chatbot & Testing:** Leaflet `WebView` JS bridge, `HttpClient` + offline FAQ, 22 test cases & JUnit 5.
10. **Conclusion & Future Scope:** Impact summary, Android app & live GPS roadmap.

---

## 5-Minute Live Demo Script
1. **Launch (`mvn javafx:run`):** Show the 3.5s animated Splash screen (`🍽️💚` pulse + progress bar) → Role Selection.
2. **i18n & Dark Mode:** Switch language from `English` to `हिन्दी` or `ಕನ್ನಡ` in the top bar (instant reload) and toggle Dark Mode.
3. **Donor Flow:** Log in as `donor1@sharebite.org` (`ShareBite@123`) → tick safety checklist → post 40 servings → pick pin on Map → view in `TableView` & export CSV.
4. **Receiver Flow:** Log in as `receiver1@sharebite.org` → see listings sorted nearest-first → filter & claim atomically.
5. **Delivery & Admin Flow:** Log in as `delivery1@sharebite.org` → accept task → `PICKED_UP` → `DELIVERED`. Log in as `admin@sharebite.org` → approve pending `receiver2@sharebite.org` → show animated counters & `BarChart`.
6. **AI Chatbot:** Click `🤖 AI Help` → click `"Food safety tips"` quick-reply to show typing animation & response.
