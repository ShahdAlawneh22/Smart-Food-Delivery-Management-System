
# 🍔 Smart Food Delivery Management System

## 📑 Project Overview

**Smart Food Delivery Management System** is a desktop-based food delivery application developed using **Java, Java Swing, JDBC, Maven, and PostgreSQL**.

The system allows customers to browse restaurants, select menu items, place food orders, calculate delivery costs, and receive email notifications.

Managers can manage customer orders, assign delivery drivers, update order statuses, and register and confirm cash payments.

The application follows a **Layered Architecture** and applies Object-Oriented Programming (OOP), design patterns, database integration, automated testing, and software quality analysis.

The project was developed through **five development sprints (Phase 1)**, followed by code quality analysis, automated testing, refactoring, and documentation in **Phase 2**.

---

## ✨ Main Features

### 🔐 Customer and Manager Authentication

- Customer and Manager login.
- Role-based access to application features.
- Authentication using PostgreSQL.
- Password verification using BCrypt.
- Invalid login detection and appropriate error messages.
- Database queries using JDBC PreparedStatements.
- Separate graphical interfaces based on the user's role.

### 🍽️ Restaurant and Menu Management

- Display available restaurants.
- Browse restaurant menus.
- Display menu item names, prices, and availability.
- Filter unavailable menu items.
- Select food items and quantities.
- Add items to the shopping cart.
- Remove items from the shopping cart.
- Calculate food subtotals automatically.
- Validate customer selections.

### 🛒 Order Management

- Create and save customer orders.
- Generate unique order identifiers.
- Store orders and order items in PostgreSQL.
- Validate order quantities and item availability.
- Reject empty or invalid orders.
- Validate delivery zones and addresses.
- Calculate the total order cost.
- Cancel eligible pending orders.
- Prevent unauthorized or invalid cancellations.
- Retrieve and update order information.

### 🚗 Smart Driver Assignment

- Assign available drivers to customer orders.
- Prevent the assignment of busy drivers.
- Validate driver eligibility.
- Support multiple driver selection strategies.
- Update driver availability when assigned.
- Store driver assignments in PostgreSQL.
- Prevent assigning the same driver to multiple active deliveries.

**Supported Assignment Strategies:**

**Nearest Driver Strategy**
- Selects the closest eligible and available driver.

**Fastest Driver Strategy**
- Selects the eligible driver with the shortest estimated delivery time.

### 📦 Order Status Management

The application manages the order lifecycle through the following statuses:

`PENDING → CONFIRMED → PREPARING → READY → OUT_FOR_DELIVERY → DELIVERED`

Main operations:

- Update order status.
- Validate status transitions.
- Reject invalid transitions.
- Prevent unauthorized status modifications.
- Support cancellation according to business rules.
- Store order status changes in PostgreSQL.
- Generate notifications for relevant status changes.

### 💰 Delivery Cost and Pricing

The application supports delivery cost calculations based on the delivery distance and pricing policies.

**Available Pricing Strategies:**

- Normal Pricing.
- Peak-Hour Pricing.
- Express Pricing.
- Promotional Pricing.

Main operations:

- Calculate food subtotals.
- Apply the selected pricing strategy.
- Calculate distance-based delivery fees.
- Apply additional Express Order fees.
- Calculate the final payable amount.
- Validate delivery distance and pricing inputs.

### 💳 Cash Payment Management

- Register cash payments.
- Validate payment amounts.
- Store payment records in PostgreSQL.
- Track payment status.
- Confirm cash receipt.
- Update confirmed payments to PAID.
- Retrieve existing payment information.
- Reject invalid payment amounts.
- Prevent duplicate or repeated payment operations.

### 📧 Email Notifications

The system includes SMTP-based email notification functionality.

Supported notification events include:

- Order creation confirmation.
- Driver assignment notification.
- Order status update notification.

The notification implementation uses the **Observer Design Pattern** to separate order operations from notification delivery.

Automated tests use mocked notification components to verify event handling without requiring real email delivery.

### 🧩 Order Types and Polymorphism

The application supports three specialized order types.

**Standard Order**
- Uses standard delivery rules.
- Supports regular order processing.

**Express Order**
- Uses specialized Express Order behavior.
- Includes an additional delivery fee.

**Scheduled Order**
- Allows customers to specify a future delivery date and time.
- Validates scheduled delivery information.

The implementation uses inheritance and polymorphism to represent different order types while sharing common order functionality.

### 🚴 Driver Types and Eligibility

The application supports four driver types:

**Bicycle Driver**
- Designed for shorter delivery distances.

**Motorcycle Driver**
- Supports deliveries according to motorcycle eligibility rules.

**Car Driver**
- Supports deliveries according to car-specific requirements.

**Electric Vehicle Driver**
- Uses electric vehicle eligibility rules, including battery range considerations.

Driver selection considers driver availability and the requirements of the delivery.

---

## ⚖️ Business Rules

The system applies business rules to maintain data consistency and prevent invalid operations.

- Only authenticated users can access role-specific features.
- Only available menu items can be ordered.
- Order quantities must be positive.
- Empty orders cannot be submitted.
- Delivery information must be valid.
- Restaurant delivery policies must be satisfied.
- Order totals must be calculated correctly.
- Only eligible orders can be cancelled.
- Customers cannot cancel other customers' orders.
- Orders cannot be cancelled after reaching restricted statuses.
- Only available and eligible drivers can be assigned.
- A busy driver cannot be assigned to another active delivery.
- Invalid order status transitions are rejected.
- Scheduled order times must be in the future.
- Payment amounts must match the required rules.
- Duplicate cash payment operations are rejected.
- Payment confirmation must follow the supported payment workflow.

---

## 🛠️ Technologies Used

| Category | Technologies |
|---|---|
| Programming Language | Java 17 |
| Desktop GUI | Java Swing |
| Database | PostgreSQL |
| Database Connectivity | JDBC |
| Development Environment | Eclipse IDE |
| Build Tool | Apache Maven |
| Unit Testing | JUnit 5 |
| Mocking Framework | Mockito |
| Code Coverage | JaCoCo |
| Static Code Analysis | SonarCloud |
| Version Control | Git and GitHub |
| Documentation | Javadoc |
| Database Administration | pgAdmin 4 |
| Email Integration | SMTP |

---

## 🏗️ System Architecture

The project follows a layered architecture that separates presentation, business logic, domain entities, and database operations.

### 1. Presentation Layer

Responsible for the graphical user interface and interaction with customers and managers.

**Main Classes:**
- LoginFrame
- RestaurantFrame
- MenuFrame
- OrderManagementFrame

### 2. Service Layer

Responsible for business logic and application operations.

**Main Components:**
- LoginService
- RestaurantService
- MenuService
- OrderService
- DriverAssignmentService
- OrderStatusService
- PaymentService
- DeliveryCostService
- PricingService
- OrderEventPublisher
- Email notification services

### 3. Domain Layer

Responsible for representing business entities and their behavior.

**Main Components:**
- User
- Order
- OrderItem
- Driver
- StandardOrder
- ExpressOrder
- ScheduledOrder
- BicycleDriver
- MotorcycleDriver
- CarDriver
- ElectricVehicleDriver

### 4. Persistence Layer

Responsible for communication with the PostgreSQL database.

**Main Components:**
- DatabaseConnection
- UserRepository
- RestaurantRepository
- MenuRepository
- OrderRepository
- DriverRepository
- PaymentRepository

### Application Flow

`Java Swing GUI → Service Layer → Persistence Layer → PostgreSQL Database`

The Domain Layer provides the business entities shared between application components.

---

## 📂 Project Structure

The following tree presents the main project packages and representative files.

```text
smart-food-delivery/
│
├── src/
│   │
│   ├── main/
│   │   └── java/
│   │       └── com/
│   │           └── delivery/
│   │               │
│   │               ├── Main.java
│   │               ├── EmailTestLauncher.java
│   │               │
│   │               ├── domain/
│   │               │   ├── User.java
│   │               │   ├── Role.java
│   │               │   ├── Order.java
│   │               │   ├── OrderItem.java
│   │               │   ├── Driver.java
│   │               │   ├── StandardOrder.java
│   │               │   ├── ExpressOrder.java
│   │               │   ├── ScheduledOrder.java
│   │               │   ├── BicycleDriver.java
│   │               │   ├── MotorcycleDriver.java
│   │               │   ├── CarDriver.java
│   │               │   └── ElectricVehicleDriver.java
│   │               │
│   │               ├── presentation/
│   │               │   ├── LoginFrame.java
│   │               │   ├── RestaurantFrame.java
│   │               │   ├── MenuFrame.java
│   │               │   └── OrderManagementFrame.java
│   │               │
│   │               ├── service/
│   │               │   ├── LoginService.java
│   │               │   ├── RestaurantService.java
│   │               │   ├── MenuService.java
│   │               │   ├── OrderService.java
│   │               │   ├── DriverAssignmentService.java
│   │               │   ├── OrderStatusService.java
│   │               │   ├── PaymentService.java
│   │               │   ├── DeliveryCostService.java
│   │               │   ├── PricingService.java
│   │               │   ├── OrderEventPublisher.java
│   │               │   └── SmtpEmailSender.java
│   │               │
│   │               └── persistence/
│   │                   ├── DatabaseConnection.java
│   │                   ├── UserRepository.java
│   │                   ├── RestaurantRepository.java
│   │                   ├── MenuRepository.java
│   │                   ├── OrderRepository.java
│   │                   ├── DriverRepository.java
│   │                   └── PaymentRepository.java
│   │
│   └── test/
│       └── java/
│           └── com/
│               └── delivery/
│                   │
│                   ├── domain/
│                   ├── presentation/
│                   ├── service/
│                   └── persistence/
│
├── doc/
│   └── smart_food_delivery_UML.svg
│
├── pom.xml
└── README.md
```

**Note:** The structure above is a summarized representation. The complete project contains additional source files, test classes, database scripts, and documentation.

---

## 📐 UML Class Diagram

The project includes a UML Class Diagram representing the object-oriented structure of the Smart Food Delivery Management System.

The diagram illustrates:

- Main classes and interfaces.
- Class attributes and methods.
- Inheritance relationships.
- Service dependencies.
- Repository relationships.
- Order and driver polymorphism.
- Strategy Pattern.
- Observer Pattern.

### UML Diagram

![Smart Food Delivery UML Class Diagram](doc/smart_food_delivery_UML.svg)

[View UML Class Diagram](doc/smart_food_delivery_UML.svg)

The UML diagram helps explain how the application components interact and how object-oriented principles are applied throughout the system.

---

## 🗄️ Database Design

The system uses PostgreSQL as its relational database management system.

The database stores user accounts, restaurants, menu items, customer orders, assigned drivers, and payment information.

### Main Database Tables

| Table Name | Description |
|---|---|
| users | Stores customer and manager accounts, roles, and authentication information. |
| restaurants | Stores restaurant information and delivery policies. |
| menu_items | Stores menu items, prices, availability, and restaurant associations. |
| orders | Stores customer orders, delivery details, totals, assigned drivers, and statuses. |
| order_items | Stores the individual items included in each order. |
| drivers | Stores driver information, driver types, availability, and delivery-related attributes. |
| payments | Stores payment details, amounts, methods, and payment statuses. |

### Main Database Relationships

- A customer can place multiple orders.
- A restaurant can provide multiple menu items.
- A restaurant can receive multiple customer orders.
- An order can contain multiple order items.
- An order can be assigned to an eligible driver.
- Payment records are associated with orders.

The project includes a Database Entity Relationship Diagram (ERD) showing the main entities and relationships.

---

## 🧠 Design Patterns and OOP Principles

### Strategy Design Pattern

The Strategy Pattern allows the application to use different algorithms without modifying the main business services.

**Driver Assignment Strategies:**
- Nearest Driver Strategy
- Fastest Driver Strategy

**Pricing Strategies:**
- Normal Pricing
- Peak-Hour Pricing
- Express Pricing
- Promotional Pricing

This design improves flexibility and extensibility.

### Observer Design Pattern

The Observer Pattern supports event-driven order notifications.

**Main Components:**
- OrderEventPublisher
- OrderObserver
- EmailNotificationObserver

Order events can be published to registered observers without tightly coupling the notification implementation to the main order-processing logic.

### Inheritance and Polymorphism

Inheritance and polymorphism are used to support different order and driver types.

**Order Types:**
- StandardOrder
- ExpressOrder
- ScheduledOrder

**Driver Types:**
- BicycleDriver
- MotorcycleDriver
- CarDriver
- ElectricVehicleDriver

### Main OOP Principles

- Encapsulation
- Inheritance
- Polymorphism
- Abstraction

---

## 🚀 Installation and Setup

### Requirements

Before running the application, install:

- Java Development Kit (JDK 17).
- Eclipse IDE.
- Apache Maven.
- PostgreSQL.
- pgAdmin 4.

### 1. Clone the Repository

```bash
git clone https://github.com/ShahdAlawneh22/Smart-Food-Delivery-Management-System.git
```

```bash
cd Smart-Food-Delivery-Management-System
```

### 2. Database Setup

Create a PostgreSQL database named:

`smart_food_delivery`

Use pgAdmin 4 to execute the required project SQL schema and migration scripts in their intended order.

Make sure the database contains the required tables and development data.

### 3. Configure Database Connection

The project uses environment variables for database connection settings.

| Variable | Description |
|---|---|
| DB_NAME | PostgreSQL database name |
| DB_USER | PostgreSQL username |
| DB_PASSWORD | PostgreSQL password |

Example Windows PowerShell configuration:

```powershell
$env:DB_NAME="smart_food_delivery"
$env:DB_USER="postgres"
$env:DB_PASSWORD="<your-local-database-password>"
```

Configure the same variables in Eclipse Run Configurations when running the application from Eclipse.

**Important:** Never publish real database passwords or SMTP credentials in a public GitHub repository.

### 4. Email Configuration

The application supports SMTP email notifications.

Configure the SMTP settings required by the email service implementation.

Use an appropriate application password or provider-specific authentication method.

Email credentials must be kept private.

### 5. Run the Application

1. Open Eclipse IDE.
2. Import the project as an existing Maven project.
3. Allow Maven to download and configure dependencies.
4. Configure PostgreSQL environment variables.
5. Ensure PostgreSQL is running.
6. Run `Main.java` as a Java Application.
7. Sign in using an existing Customer or Manager account.

### 6. Run Automated Tests

Execute:

```bash
mvn clean verify
```

This command compiles the project, runs automated tests, and generates verification reports.

Database integration tests require a correctly configured PostgreSQL connection and suitable test data.

---

## 🧪 Testing

The project uses **JUnit 5** and **Mockito** to test application functionality.

Integration tests are also used to validate interactions with PostgreSQL.

### Tested Functionality

- Customer authentication.
- Manager authentication.
- Restaurant availability.
- Menu item filtering.
- Order creation.
- Order cancellation.
- Order data persistence.
- Driver assignment.
- Driver eligibility.
- Order status transitions.
- Delivery pricing.
- Cash payments.
- Notification events.
- Express and Scheduled Orders.
- Specialized driver types.
- Input validation and edge cases.

### Final Automated Test Results

| Metric | Result |
|---|---|
| Total Tests | 348 |
| Passed Tests | 348 |
| Failed Tests | 0 |
| Errors | 0 |
| Skipped Tests | 0 |
| Maven Build | SUCCESS |

All 348 automated tests passed successfully in the final verified Maven run.

---

## 📊 JaCoCo Code Coverage

JaCoCo was used to evaluate how much application code is executed by the automated tests.

### Final Coverage Results

| Package | Instruction Coverage |
|---|---:|
| com.delivery.domain | 91% |
| com.delivery.persistence | 90% |
| com.delivery.presentation | 84% |
| com.delivery.service | 80% |
| com.delivery | 0% |
| **Overall** | **84%** |

**Overall Instruction Coverage: 84%**

**Overall Branch Coverage: 72%**

The JaCoCo report is generated locally at:

`target/site/jacoco/index.html`

The final results demonstrate strong automated test coverage across the main application layers.

---

## 🔍 SonarCloud Code Quality Analysis

SonarCloud was used during Phase 2 to analyze the quality and maintainability of the application.

The analysis covered:

- Code maintainability.
- Reliability.
- Security.
- Code duplication.
- Code smells.

### Recorded Analysis Results

| Metric | Result |
|---|---|
| Quality Gate | Passed |
| Maintainability Issues | 137 |
| Reliability Issues | 3 |
| Security Issues | 2 |
| Duplicated Code | 0.0% |

The Quality Gate passed, although some analysis issues remained open.

### Refactoring Improvements

Three code quality improvements were documented.

**1. Empty Constructor — EmailTestLauncher.java**

An explanatory comment was added to clarify the purpose of an intentionally empty constructor.

**2. Static Member Access — MenuFrame.java**

Static constant access was improved by using `WindowConstants.DISPOSE_ON_CLOSE`.

**3. Duplicated String Literal — OrderService.java**

Repeated occurrences of `"ORDER_PLACED"` were replaced with a named constant.

These changes improved readability and maintainability while preserving the intended application behavior.

---

## ✅ Practical System Testing

In addition to automated tests, the desktop application was tested using real user interactions and PostgreSQL database operations.

### Standard Order

- **Order ID:** 1865
- **Food Total:** 30.00
- **Delivery Fee:** 4.50
- **Final Amount:** 34.50
- **Result:** Successfully created

### Express Order

- **Order ID:** 1866
- **Food Total:** 30.00
- **Delivery Fee:** 4.50
- **Express Fee:** 5.00
- **Final Amount:** 39.50
- **Result:** Successfully created

### Scheduled Order

- **Order ID:** 1867
- **Scheduled Date and Time:** December 15, 2026, at 18:30
- **Final Amount:** 34.50
- **Result:** Successfully created

The scheduled order test verified creation and storage of the scheduled order information.

### Driver Assignment

Order 1834 was used to test driver assignment.

- **Selection Strategy:** Nearest Driver
- **Assigned Driver:** Driver 2
- **Driver Name:** Omar
- **Result:** Assignment successful

### Order Status Update

- **Order ID:** 1834
- **Updated Status:** CONFIRMED
- **Result:** Status updated successfully

### Cash Payment

- **Order ID:** 1834
- **Payment Amount:** 34.50
- **Payment Method:** Cash
- **Initial Payment Status:** PENDING
- **Final Payment Status:** PAID

The system successfully registered and confirmed the cash payment.

### Email Verification

Email notifications were received during practical tests for order creation, driver assignment, and order status updates.

These demonstrations verified the integration between the graphical user interface, business services, database operations, and email notification functionality.

---

## 🔒 Security

The application implements several security and validation mechanisms.

- BCrypt-based password verification.
- JDBC PreparedStatements.
- Role-based application access.
- Input validation.
- Order ownership checks.
- Driver availability validation.
- Order status transition restrictions.
- Payment validation.
- Database configuration using environment variables.

Real database and email credentials should not be committed to public repositories.

---

## 📚 Project Documentation

The project documentation includes:

- UML Class Diagram.
- Database ERD.
- Javadoc API Documentation.
- JUnit automated tests.
- JaCoCo Code Coverage Report.
- SonarCloud Code Quality Analysis.
- GitHub Version History.

### Javadoc

Javadoc was generated to provide documentation for the application's packages, classes, interfaces, constructors, and methods.

It can be generated through Eclipse using:

`Project → Generate Javadoc`

### UML and ERD

The UML Class Diagram illustrates the relationships between application classes and interfaces.

The Database ERD illustrates the database structure and relationships between tables.

---

## ⚠️ Current Limitations

- The system is currently a desktop application.
- PostgreSQL must be configured before running the application.
- SMTP configuration is required for live email notifications.
- Scheduled order creation is supported, but automatic dispatch at the scheduled time has not been demonstrated.
- Independent notifications to restaurant and driver accounts have not been fully verified.
- Some SonarCloud code quality issues remain open.
- Integration tests depend on the database environment and test data.

---

## 🔮 Future Improvements

- Develop a web-based version of the application.
- Create a mobile application for customers and drivers.
- Integrate real-time GPS delivery tracking.
- Support online payments.
- Automate scheduled order dispatch.
- Add advanced manager dashboards.
- Expand restaurant and driver notification functionality.
- Improve database test isolation.
- Add database backup and recovery functionality.
- Continue improving security and code maintainability.

---

## 🎓 Academic Information & Authors

**University:** An-Najah National University

**Faculty:** Faculty of Engineering

**Department:** Computer Engineering

**Course:** Software Engineering

**Project:** Smart Food Delivery Management System

**Academic Year:** 2026–2027

### 👩‍💻 Developed By

- **Shahd Alawneh**
- **Ayham Maen**
- **Shimaa Abu Rideh**

### 👩‍🏫 Supervisor

**Dr. Haya Smaneh**

---

## 📄 Project Status

| Component | Status |
|---|---|
| Phase 1 — Five Sprints | Completed |
| Phase 2 — Refactoring and Quality Analysis | Completed |
| PostgreSQL Integration | Implemented |
| Java Swing GUI | Implemented |
| Automated Tests | 348 Passed |
| JaCoCo Instruction Coverage | 84% |
| JaCoCo Branch Coverage | 72% |
| SonarCloud Quality Gate | Passed |
| Javadoc Documentation | Generated |
| Version Control | GitHub |

### 🔗 GitHub Repository

[Smart Food Delivery Management System](https://github.com/ShahdAlawneh22/Smart-Food-Delivery-Management-System)
