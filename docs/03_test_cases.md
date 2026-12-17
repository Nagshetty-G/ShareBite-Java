# ShareBite — 20-Case Test Matrix (Unit, Integration & System Testing)

| ID | Scenario | Input | Expected Result | Actual Result | Pass/Fail |
| :--- | :--- | :--- | :--- | :--- | :--- |
| TC01 | Valid email validation | `donor1@sharebite.org` | Passes without exception | Passed | Pass |
| TC02 | Invalid email format | `not-an-email` | Throws `InvalidInputException` | Threw `InvalidInputException` | Pass |
| TC03 | Short password validation | `123` | Throws `InvalidInputException` (< 6 chars) | Threw `InvalidInputException` | Pass |
| TC04 | Zero or negative servings | `0` servings | Throws `InvalidInputException` | Threw `InvalidInputException` | Pass |
| TC05 | Servings exceeding MAX_SERVINGS | `6000` servings | Throws `InvalidInputException` | Threw `InvalidInputException` | Pass |
| TC06 | Non-numeric servings input | `abc` | Throws `InvalidInputException` | Threw `InvalidInputException` | Pass |
| TC07 | Past best-before timestamp | `now - 1 min` | Throws `InvalidInputException` | Threw `InvalidInputException` | Pass |
| TC08 | Haversine zero distance | Same `(lat, lng)` | `0.0 km` | `0.0 km` | Pass |
| TC09 | Haversine Bengaluru → Mysuru | `(12.9716,77.5946)` to `(12.2958,76.6394)` | ~`128 km` (120–140 km) | ~`128.4 km` | Pass |
| TC10 | PriorityQueue nearest-first sort | Chennai vs Indiranagar from BLR | Indiranagar first, Chennai second | Indiranagar first | Pass |
| TC11 | Valid status transitions | `POSTED → CLAIMED → ASSIGNED → PICKED_UP → DELIVERED` | `canTransitionTo` returns `true` | `true` | Pass |
| TC12 | Invalid status transition | `DELIVERED → POSTED` or `EXPIRED → CLAIMED` | `canTransitionTo` returns `false` | `false` | Pass |
| TC13 | Post without safety checklist | `safetyChecked = false` | Throws `InvalidInputException` | Threw `InvalidInputException` | Pass |
| TC14 | Cancel already delivered food | `status = DELIVERED` | Throws `InvalidInputException` | Threw `InvalidInputException` | Pass |
| TC15 | Salted SHA-256 verification | Correct vs wrong password | `true` for match, `false` for wrong | `true` / `false` | Pass |
| TC16 | Wrong password login | `donor1@sharebite.org` + `WrongPass` | Throws `AuthenticationException` | Throws `AuthenticationException` | Pass |
| TC17 | Duplicate email registration | Existing `donor1@sharebite.org` | Throws `DuplicateUserException` | Throws `DuplicateUserException` | Pass |
| TC18 | Claiming an expired donation | Donation with `best_before < NOW()` | Throws `DonationExpiredException` | Throws `DonationExpiredException` | Pass |
| TC19 | Double claim by two receivers | Receiver A & B claim same `id` concurrently | Transaction `FOR UPDATE` blocks second with `DonationAlreadyClaimedException` | Second blocked | Pass |
| TC20 | Offline map & chatbot fallback | Disconnect internet, open Map & Chatbot | Map shows `"Map needs internet"`, Chatbot uses offline FAQ `HashMap` | Both work offline | Pass |
| TC21 | Polymorphic `List<User>` titles | `List<User>` of 4 roles | Returns 4 distinct role dashboard titles | 4 titles returned | Pass |
| TC22 | Runtime language switch (`hi`/`kn`) | Select Hindi in `TopBar` ComboBox | Scene reloads immediately in Hindi & saves `config.properties` | Reloaded & saved | Pass |
