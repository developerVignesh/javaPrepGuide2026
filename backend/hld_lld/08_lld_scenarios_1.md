[⬅️ Back to Index](../../README.md)

# Set 7: Low-Level Design (LLD)
## Batch 70: Real-World LLD I (Questions 71-80)

---

## 71. Design a **parking lot system**

### 1. ðŸ“Œ Requirements & Clarification
- **Goal**: Multiple levels, Multiple spots (Small, Large, Handicapped), Automated entry/exit, Ticket generation, Payment calculation.
- **Functional**: Find availability, Park vehicle, Generate ticket, Calculate fare, Process payment.

### 2. ðŸ” Scale, Constraints & Design Goals
- **Consistency**: No two cars can park in the same spot. (Atomic updates).
- **Concurrency**: Multiple entry/exit gates operating simultaneously.

### 3. ðŸ—ï¸ Component & Class Design (Architecture)
```mermaid
classDiagram
    class ParkingLot { -levels: List~Level~ +findSpot() }
    class Level { -floor: int, -spots: List~Spot~ }
    class Spot { -id, -type, -isFree +occupy() }
    class Vehicle { <<abstract>> -plate, -type }
    class Ticket { -id, -startTime, -spot }
    ParkingLot *-- Level
    Level *-- Spot
    Vehicle <|-- Car
    Vehicle <|-- Bike
```

### 4. ðŸ”„ Data Flow & Implementation Details
- **Flow**: Vehicle enters -> `ParkingLot.findSpot(vehicleType)` -> Mark `Spot.isFree=false` -> Create `Ticket` -> [Exit] -> Calculate time duration -> `PricingStrategy.calculate(time)` -> Process Pay -> Free Spot.
- **Pattern**: **Strategy Pattern** for the `PricingStrategy` (Hourly vs Daily). 
- **Pattern**: **Singleton Pattern** for the `ParkingLot` object (Only one instance per building).

### 5. âš–ï¸ Trade-offs & Production Considerations
- **Trade-off**: "Search efficiency." Searching every spot at every entry can be slow. (Solution: Keep a `List<FreeSpots>` for each type).
- **Mistake**: Hard-coding spot types. Use an `Enum` or a `SpotType` class for extensibility.

---

## 72. Design a **library management system**

### 1. ðŸ“Œ Requirements & Clarification
- **Goal**: Manage Books (Add/Search), Members, Borrowing/Returning, Fine calculation for late returns.

### 2. ðŸ” Scale, Constraints & Design Goals
- **Search**: Fast lookup by Author, ISBN, Title.
- **Fairness**: One member can only borrow N books at a time.

### 3. ðŸ—ï¸ Component & Class Design (Architecture)
- **Entities**: `Book`, `Author`, `BookItem` (multiple copies of 1 book), `Member`, `Library`.
- **States**: `BookStatus` (Available, Reserved, Loaned, Lost).

### 4. ðŸ”„ Data Flow & Implementation Details
- **Flow**: Member searches Book -> `Library.find(title)` -> Select `BookItem` -> `Member.checkout(book)` -> Check limits -> Create `BookLending` record -> Update Status.
- **Pattern**: **Search Abstraction**. Use a `SearchCriteria` interface to allow different filters. 
- **Edge cases**: **Concurrent Reservations**. If two members try to reserve the same copy at the same time.

### 5. âš–ï¸ Trade-offs & Production Considerations
- **Trade-off**: Storing history vs. Current state. Always keep a separate `LendingLog` table for audit trails.

---

## 73. Design a **movie ticket booking system** (LLD)

### 1. ðŸ“Œ Requirements & Clarification
- **Goal**: Browse Movies, Shows (Time/Venue), Seats, Booking, Payments.
- **Functional**: List movies by City, Show available seats, Lock seat for 10 mins, Confirm booking.

### 2. ðŸ” Scale, Constraints & Design Goals
- **Integrity**: Zero double-booking.
- **State Management**: Handling "Pending Payment" state for seats.

### 3. ðŸ—ï¸ Component & Class Design (Architecture)
```mermaid
classDiagram
    class Cinema { -halls: List~Hall~ }
    class Hall { -name, -seats: List~Seat~ }
    class Show { -movie, -startTime, -endTime }
    class Booking { -id, -show, -seats, -status }
    class Payment { -amount, -status }
```

### 4. ðŸ”„ Data Flow & Implementation Details
- **Pattern**: **State Pattern** for the `BookingStatus` (REQUESTED, PENDING, CONFIRMED, CANCELLED).
- **Concurrency**: Synchronized block or DB Row locking on the `ShowSeatMap` record.
- **Flow**: Select Seat -> `Check Seat.isAvailable()` -> `markLocked()` -> `Payment.initiate()` -> Upon Success -> `markBooked()`.

### 5. âš–ï¸ Trade-offs & Production Considerations
- **Trade-off**: Real-time seat updates. Polling vs WebSockets for seat map.
- **Mistake**: Not handling the 10-minute timeout correctly, leaving seats locked indefinitely.

---

## 74. Design an **ATM machine system**

### 1. ðŸ“Œ Requirements & Clarification
- **Goal**: Check Balance, Withdraw Cash, Authenticate Pin, Deposit.

### 2. ðŸ” Scale, Constraints & Design Goals
- **Hardware constraints**: Cash dispenser limits (Bill counts: 100s, 500s).
- **Security**: Atomicity of withdrawalâ€”must update both the ATM cash count and the Bank Account.

### 3. ðŸ—ï¸ Component & Class Design (Architecture)
```mermaid
stateDiagram-v2
    [*] --> Idle
    Idle --> HasCard : Insert Card
    HasCard --> Authenticated : Enter PIN
    Authenticated --> SelectAmount : Choose Withdraw
    SelectAmount --> DispensingCash : Sufficient Balance
    DispensingCash --> Idle : Transaction Complete
```

### 4. ðŸ”„ Data Flow & Implementation Details
- **Pattern**: **State Pattern** (The ATM behaves differently based on `IdleState`, `CardInsertedState`, etc.).
- **Pattern**: **Chain of Responsibility** for the Cash Dispenser module (Handle $100 bills, then $50, then $10).
- **Edge cases**: **Network Failure mid-withdrawal**. Reversing the transaction on the bank side if the local ATM sensor didn't detect cash exit.

### 5. âš–ï¸ Trade-offs & Production Considerations
- **Trade-off**: Caching bank balance locally for speed vs. online check for accuracy. (Always online for safety).

---

## 75. Design a **vending machine**

### 1. ðŸ“Œ Requirements & Clarification
- **Goal**: Select Product, Insert Coins/Cash, Dispense product, Return change.

### 2. ðŸ” Scale, Constraints & Design Goals
- **Reliability**: If product is stuck or money is short, transaction must be cancelled.

### 3. ðŸ—ï¸ Component & Class Design (Architecture)
- **Entities**: `Product`, `Inventory`, `MoneyBox`, `VendingMachine`.
- **Interface**: `IVendingMachineState`.

### 4. ðŸ”„ Data Flow & Implementation Details
- **Pattern**: **State Pattern** (WAIT_FOR_MONEY, SELECT_PRODUCT, DISPENSE, RETURN_CHANGE).
- **Flow**: Insert Coins -> `state.insertCoin(val)` -> Current Total Updated -> Select Button -> `state.pressButton(code)` -> If Total >= Price -> `state.dispense()` -> Subtract Inventory.

### 5. âš–ï¸ Trade-offs & Production Considerations
- **Trade-off**: Hard-ware vs Software validation.
- **Architect's View**: Ensure the `Inventory` is separate from the `MachineUI` logic to allow remote stock tracking via an API.

---

## 76. Design a **cab booking system** (LLD)

### 1. ðŸ“Œ Requirements & Clarification
- **Goal**: Rider requests cab, Find nearby drivers, Calculate fare, Track trip.

### 2. ðŸ” Scale, Constraints & Design Goals
- **Low Latency**: Real-time matching.

### 3. ðŸ—ï¸ Component & Class Design (Architecture)
- **Entities**: `User` (Parent), `Rider`, `Driver`, `Trip`, `Cab`.
- **Services**: `RiderService`, `DriverService`, `TripManager`.

### 4. ðŸ”„ Data Flow & Implementation Details
- **Pattern**: **Observer Pattern**. Drivers are "observers" listening for new ride requests in their area.
- **Pattern**: **Strategy Pattern** for `FareCalculation (SurgePricing, RainPricing, NormalPricing)`.
- **Flow**: `Rider.request(A, B)` -> `MatchEngine.find(location)` -> Notify top 5 drivers -> Driver accepts -> Trip starts.

### 5. âš–ï¸ Trade-offs & Production Considerations
- **Trade-off**: Accurate GPS polling vs Battery consumption.
- **Design Decision**: Store trips as a **State Machine** to handle intermediate cancellations.

---

## 77. Design a **food ordering system** (LLD)

### 1. ðŸ“Œ Requirements & Clarification
- **Goal**: Menu management, Cart, Order placement, Payment, Notification to restaurant and customer.

### 2. ðŸ” Scale, Constraints & Design Goals
- **Flexibility**: Different restaurants have different tax/delivery rules.

### 3. ðŸ—ï¸ Component & Class Design (Architecture)
```mermaid
classDiagram
    class Restaurant { -menu: List~Item~ }
    class Order { -items, -total, -status }
    class Discount { -code, -strategy }
    class DeliveryAgent { -location, -isBusy }
```

### 4. ðŸ”„ Data Flow & Implementation Details
- **Pattern**: **Decorator Pattern** for adding add-ons (Extra cheese, Coke) to a base food item.
- **Pattern**: **Factory Pattern** for generating different order types (Takeaway, HomeDelivery).
- **Flow**: Add to Cart -> `ApplyCoupon()` -> `Payment.process()` -> Notification to `RestaurantApp`.

### 5. âš–ï¸ Trade-offs & Production Considerations
- **Trade-off**: Bundled vs. Unbundled menus.

---

## 78. Design a **splitwise / expense sharing app** (LLD)

### 1. ðŸ“Œ Requirements & Clarification
- **Goal**: Create Groups, Add Expense, Split options (Equally, Exactly, Percentage), Settlement, Simplify Debts.

### 2. ðŸ” Scale, Constraints & Design Goals
- **Accuracy**: Mathematical precision with 2 decimal places.

### 3. ðŸ—ï¸ Component & Class Design (Architecture)
- **Entities**: `User`, `Group`, `Expense`, `Split` (Abstract).
- **Subclasses**: `EqualSplit`, `ExactSplit`, `PercentSplit`.

### 4. ðŸ”„ Data Flow & Implementation Details
- **Pattern**: **Strategy Pattern** for the `SplitLogic`.
- **Logic**: For an expense of $100 paid by User A, shared with B and C. `Expense` object stores `UserA (Payer)` and a list of `Split` objects.
- **Settlement Logic**: `BalanceMap` per group: `UserID -> Amount (Positive for Credit, Negative for Debt)`. 

### 5. âš–ï¸ Trade-offs & Production Considerations
- **Complexity**: **Debt Simplification** (Minimize transactions). This is an algorithmic problem (Max/Min heaps) integrated into the LLD.

---

## 79. Design a **shopping cart system**

### 1. ðŸ“Œ Requirements & Clarification
- **Goal**: Add/Remove items, Change quantity, Persist cart, Sync with inventory prices.

### 2. ðŸ” Scale, Constraints & Design Goals
- **Performance**: Very low latency for "Add to cart."

### 3. ðŸ—ï¸ Component & Class Design (Architecture)
```mermaid
classDiagram
    class Product { -id, -price }
    class CartItem { -product, -quantity, -finalPrice }
    class ShoppingCart { -items: Map~ID, CartItem~ +calculateTotal() }
```

### 4. ðŸ”„ Data Flow & Implementation Details
- **Pattern**: **Singleton/Scoped** cart based on user session.
- **Price Sync**: Every time the cart is shown, it must re-validate prices against the `ProductCatalogueSvc`.
- **Edge cases**: Managing cart across multiple devices (browser vs mobile).

### 5. âš–ï¸ Trade-offs & Production Considerations
- **Trade-off**: "Reserve on Add" vs "Reserve on Checkout." Most e-commerce apps only reserve stock at checkout to avoid locking inventory for casual browsers.

---

## 80. Design a **coupon / discount strategy engine** (LLD)

### 1. ðŸ“Œ Requirements & Clarification
- **Goal**: Flexibly calculate discounts based on cart value, user category, or specific bank cards.

### 2. ðŸ” Scale, Constraints & Design Goals
- **Extensibility**: Adding a "Christmas Sale" should be done by adding one class, not modifying the checkout service (OCP).

### 3. ðŸ—ï¸ Component & Class Design (Architecture)
```mermaid
classDiagram
    class IDiscountStrategy { <<interface>> +apply(cart) }
    class MinTotalDiscount { +apply() }
    class FlatDiscount { +apply() }
    class CouponEngine { -strategies: List~IDiscountStrategy~ }
```

### 4. ðŸ”„ Data Flow & Implementation Details
- **Pattern**: **Strategy Pattern** + **Composite Pattern** (if multiple discounts can be applied).
- **Rule Engine**: A `Rule` class that checks `isEligible()`. If yes, the `Strategy.apply()` is triggered.

### 5. âš–ï¸ Trade-offs & Production Considerations
- **Trade-off**: Execution order. If you have "10% off" and "$5 off", which one goes first? This must be handled by an `OrderComparator` or `Priority` field.

---
[⬅️ Back to Index](../../README.md)
