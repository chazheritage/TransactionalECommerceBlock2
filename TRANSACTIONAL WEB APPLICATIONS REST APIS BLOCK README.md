# Transactional E-Commerce — Block 2 REST API

## 1. Project Overview

This project is a transactional e-commerce application developed using Java and Spring Boot. It provides REST APIs for managing products, user accounts, orders, payments, and invoices. It uses a Microsoft SQL Server database to store application data.
The application also includes user authentication, role-based access, inventory management, and transaction processing.

## 2. Technologies Used

- Java 21
- Spring Boot 4.2.0
- Spring MVC and REST
- Spring Data JPA and Hibernate
- Spring Security
- Jakarta Bean Validation
- Maven
- Microsoft SQL Server
- Springdoc OpenAPI and Swagger UI

## 3. Project Structure

The project is organized into the following main areas:

TransactionalECommerceBlock2 — Spring Boot application, including controllers, DTOs, entities, repositories, services, security, configuration, and tests.

frontend — React, TypeScript, and React Bootstrap frontend application.

DATABASE — SQL Server scripts for database creation, tables, sample data, triggers, schema changes, and database verification.

TRANSACTIONAL WEB APPLICATIONS ECOMMERCE PROJECT REST APIS BLOCK SCREENSHOTS — Screenshots showing the backend application, API tests, database results, and SQL Server connection configuration.

SCREENSHOTS/FRONTEND — Screenshots documenting frontend functionality and testing.

## 4. Database

The application uses a SQL Server database named `TransactionalECommerceDB`.
The database scripts include:

- Database creation.
- Table creation.
- Sample data insertion.
- Product status trigger.
- Database schema modifications.
- Verification and rollback tests.

The database also includes scripts for checking table structures, relationships, constraints, inventory updates, and transaction rollback.

## Database setup

The SQL Server database is named `TransactionalECommerceDB`. The database itself is not included; the scripts are.
For a new database, run the applicable scripts in this order:

1. `TRANSACTIONAL WEB APPLICATIONS PROJECT DATABASE CREATION.sql`
2. `TRANSACTIONAL WEB APPLICATIONS PROJECT DATABASE TABLES CREATION.sql`
3. `TRANSACTIONAL WEB APPLICATIONS PROJECT DATABASE SAMPLE DATA INSERTED.sql`
4. `TRANSACTIONAL WEB APPLICATIONS PROJECT DATABASE CREATE OR ALTER TRIGGER TR PRODUCT UPDATES STATUS.sql`
The `TRANSACTIONAL WEB APPLICATIONS DATABASE TABLE ALTERING.sql` script is a schema adjustment for the AppUser VendorID unique index. It contains a specific generated constraint name. Inspect the actual constraint name in the target database before running it; do not blindly execute it against a database where that constraint name differs.

Useful verification scripts include:
- `TRANSACTIONAL WEB APPLICATIONS PROJECT FINAL DATABASE VERIFICATION.sql`
- `TRANSACTIONAL WEB APPLICATIONS PROJECT TEN TABLES VERIFICATION.sql`
- `TRANSACTIONAL WEB APPLICATIONS DATABASE TABLES KEYS CONSTRAINTS TRIGGER TESTS ROLLBACK TESTS SUPREME VERIFICATION.sql`
- `TRANSACTIONAL WEB APPLICATIONS PROJECT INVENTORY TRIGGER AND ROLLBACK VERIFICATION.sql`
- `TRANSACTIONAL WEB APPLICATIONS PROJECT DATABASE ROLLBACK VERIFICATION.sql`
The trigger `dbo.TR_Product_UpdateStatus` updates a product's status according to its available quantity. Products with a quantity of zero are marked `OUT_OF_STOCK`, while products with available inventory are marked `IN_STOCK`. The trigger uses SQL Server's `inserted` table to handle updates affecting multiple products.

Do not rerun database creation or sample-data insertion scripts against the already populated working database unless you intend to create/reset that database.

## 5. Backend Configuration

The backend is a Maven-based Spring Boot application. It connects to SQL Server using JDBC and uses Spring Data JPA for database operations.
The application is configured to run on port `8081`.
The database connection settings and other local configuration values are stored in `application.properties`.
VERY IMPORTANT NOTE: After opening and connecting the SSMS database, run the powershell prompt 'sqllocaldb info MSSQLLocalDB' to find the local pipename of the SSMS database. Once found, copy and paste to the corresponding section of line 6 in 'application.properties' in IntelliJ. This will allow the ECommerceApplication in IntelliJ to connect the backend to the SSMS database. If SSMS closes, and you want to continue working with it, run the process again, as the local pipename changes on every startup of the SSMS database connection.
The main application class is:

`com.example.ecommerce.EcommerceApplication`

## 6. REST API Endpoints

The application provides the following endpoints:

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/products` | Retrieve products |
| GET | `/api/products/{id}` | Retrieve a product by ID |
| POST | `/api/products` | Create a product |
| PUT | `/api/products/{id}` | Update a product |
| DELETE | `/api/products/{id}` | Delete a product |
| POST | `/api/auth/register` | Register a user |
| GET | `/api/auth/me` | Retrieve the authenticated user's information |
| POST | `/api/orders/checkout` | Process an order checkout |
| GET | `/api/orders/{id}` | Retrieve an order |
| GET | `/api/payments/order/{orderId}` | Retrieve payment information for an order |
| GET | `/api/invoices/order/{orderId}` | Retrieve invoice information for an order |
| GET | `/api/health/database` | Check the database connection |

## 7. Swagger Documentation

The REST APIs are documented using Springdoc OpenAPI.
When the application is running, the documentation is available at:

- Swagger UI: `http://localhost:8081/swagger-ui.html`
- OpenAPI JSON: `http://localhost:8081/v3/api-docs`

Protected endpoints use HTTP Basic authentication and the application's configured security roles.

## 8. Application Architecture

The application follows a layered structure that separates controllers, services, repositories, entities, and DTOs.
`ProductService` is implemented as a concrete Spring service.
Payment processing uses a `PaymentService` interface with two implementations:

- `CreditCardPaymentServiceImpl`
- `BankPaymentServiceImpl`

`PaymentProcessor` selects the appropriate implementation according to the payment method (`CREDIT_CARD` or `BANK_TRANSFER`).
The payment implementations simulate payment processing. They do not connect to actual credit card networks or banking services.

## 9. Order Processing and Transactions

Order checkout is handled by `OrderService.checkout`, which uses Spring's `@Transactional` annotation.
During checkout, the application:

1. Retrieves the customer and requested products.
2. Calculates the order subtotal.
3. Calculates Québec GST and QST.
4. Checks and deducts the required inventory.
5. Creates the order and its order items.
6. Processes the selected payment method.
7. Records the payment.
8. Completes the order and creates its invoice.

Inventory deduction is performed through a conditional database update that checks the available quantity before reducing stock. This helps prevent inventory from becoming negative when multiple requests attempt to purchase the same product.
If payment processing fails during checkout, the transaction is rolled back so that the related database changes are not committed.
Money values are represented using `BigDecimal`.

## 10. Tests

The project includes the following tests:

**PaymentFailureRollbackIntegrationTest**

Tests the checkout rollback process when payment processing fails. It verifies that the inventory, order, order-item, payment, and invoice records remain unchanged after the failed transaction.

**QuebecTaxCalculatorTest**

Tests Québec tax calculations and the handling of invalid subtotal values.
The Maven Surefire test reports included with the project record one passing rollback integration test and four passing tax tests, with no failures or errors.

## 11. Québec Sales Taxes

The application calculates Québec sales taxes during checkout:

- GST: 5%
- QST: 9.975%

The calculated tax amounts are included in the order total and stored with the order information.

## 12. React Frontend

The project also includes a React frontend developed using TypeScript, Vite, and React Bootstrap.
The frontend communicates with the Spring Boot REST API backend to provide the following functionality:

- User login and authentication.
- Product catalogue and inventory display.
- Shopping cart management and quantity selection.
- Credit Card and Bank Transfer payment selection.
- Order checkout and processing.
- Order confirmation with subtotal, GST, QST, and total amounts.
- Session restoration and cart persistence.
- Error handling for authentication and backend connection problems.

### Frontend Setup and Execution

The frontend requires Node.js and npm.
Open a terminal in the `frontend` directory and execute the following commands.

**1. Install dependencies:**

```bash
npm install
```

**2. Start the development server:**

```bash
npm run dev
```

**3. Open the application in a browser:**

`http://localhost:5173`

The Spring Boot backend must also be running on port `8081`, with a correctly configured SQL Server database connection.
The Vite development server is configured to proxy `/api` requests to the Spring Boot backend.

### Production Build

To compile TypeScript and generate the production build, execute:

```bash
npm run build
```

The generated production files are placed in the `frontend/dist` directory.

## 13. Screenshots and Documentation

The project includes screenshots documenting the backend REST API implementation, database operations, frontend functionality, and application testing.

- `TRANSACTIONAL WEB APPLICATIONS ECOMMERCE PROJECT REST APIS BLOCK SCREENSHOTS` — Backend, REST API, SQL Server, and database screenshots, including LocalDB connection configuration guidance.
- `SCREENSHOTS/FRONTEND` — Frontend screenshots documenting login, product browsing, shopping cart, tax calculations, payment selection, order confirmation, and error handling.
The SQL Server scripts are included separately in the `DATABASE` directory.