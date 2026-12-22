USE TransactionalECommerceDB;
GO

/* =========================================
   1. VENDOR
   ========================================= */

CREATE TABLE Vendor
(
    VendorID INT IDENTITY(1,1) PRIMARY KEY,
    VendorName NVARCHAR(120) NOT NULL,
    ContactName NVARCHAR(100),
    Email NVARCHAR(150) NOT NULL UNIQUE,
    Phone NVARCHAR(30),
    IsActive BIT NOT NULL DEFAULT 1,
    CreatedAt DATETIME2 NOT NULL DEFAULT SYSDATETIME()
);
GO

/* =========================================
   2. CUSTOMER
   ========================================= */

CREATE TABLE Customer
(
    CustomerID INT IDENTITY(1,1) PRIMARY KEY,
    FirstName NVARCHAR(60) NOT NULL,
    LastName NVARCHAR(60) NOT NULL,
    Email NVARCHAR(150) NOT NULL UNIQUE,
    Phone NVARCHAR(30),
    CreatedAt DATETIME2 NOT NULL DEFAULT SYSDATETIME()
);
GO

/* =========================================
   3. APPLICATION USERS
   ========================================= */

CREATE TABLE AppUser
(
    UserID INT IDENTITY(1,1) PRIMARY KEY,
    Username NVARCHAR(80) NOT NULL UNIQUE,
    Email NVARCHAR(150) NOT NULL UNIQUE,
    PasswordHash NVARCHAR(255) NOT NULL,
    CustomerID INT NULL UNIQUE,
    VendorID INT NULL UNIQUE,
    IsActive BIT NOT NULL DEFAULT 1,
    CreatedAt DATETIME2 NOT NULL DEFAULT SYSDATETIME(),
    CONSTRAINT FK_AppUser_Customer
        FOREIGN KEY (CustomerID)
        REFERENCES Customer(CustomerID),
    CONSTRAINT FK_AppUser_Vendor
        FOREIGN KEY (VendorID)
        REFERENCES Vendor(VendorID),
    CONSTRAINT CK_AppUser_AccountType
        CHECK (CustomerID IS NULL OR VendorID IS NULL)
);
GO

/* =========================================
   4. APPLICATION ROLES
   ========================================= */

CREATE TABLE AppRole
(
    RoleID INT IDENTITY(1,1) PRIMARY KEY,
    RoleName NVARCHAR(30) NOT NULL UNIQUE
);
GO

/* =========================================
   5. USER ROLE RELATIONSHIP
   ========================================= */

CREATE TABLE AppUserRole
(
    UserID INT NOT NULL,
    RoleID INT NOT NULL,
    CONSTRAINT PK_AppUserRole
        PRIMARY KEY (UserID, RoleID),
    CONSTRAINT FK_AppUserRole_User
        FOREIGN KEY (UserID)
        REFERENCES AppUser(UserID),
    CONSTRAINT FK_AppUserRole_Role
        FOREIGN KEY (RoleID)
        REFERENCES AppRole(RoleID)
);
GO

/* =========================================
   6. PRODUCT
   ========================================= */

CREATE TABLE Product
(
    ProductID INT IDENTITY(1,1) PRIMARY KEY,
    SKU NVARCHAR(40) NOT NULL UNIQUE,
    ProductName NVARCHAR(150) NOT NULL,
    Description NVARCHAR(1000),
    Price DECIMAL(12,2) NOT NULL,
    Quantity INT NOT NULL DEFAULT 0,
    ProductStatus NVARCHAR(20)
        NOT NULL DEFAULT 'IN_STOCK',
    VendorID INT NOT NULL,
    CreatedAt DATETIME2 NOT NULL DEFAULT SYSDATETIME(),
    UpdatedAt DATETIME2 NOT NULL DEFAULT SYSDATETIME(),
    RowVersion ROWVERSION,
    CONSTRAINT FK_Product_Vendor
        FOREIGN KEY (VendorID)
        REFERENCES Vendor(VendorID),
    CONSTRAINT CK_Product_Price
        CHECK (Price > 0),
    CONSTRAINT CK_Product_Quantity
        CHECK (Quantity >= 0),
    CONSTRAINT CK_Product_Status
        CHECK (
            ProductStatus IN
            ('IN_STOCK', 'OUT_OF_STOCK')
        )
);
GO

/* =========================================
   7. SALES ORDER
   ========================================= */

CREATE TABLE SalesOrder
(
    OrderID INT IDENTITY(1,1) PRIMARY KEY,
    CustomerID INT NOT NULL,
    OrderDate DATETIME2 NOT NULL DEFAULT SYSDATETIME(),
    OrderStatus NVARCHAR(30) NOT NULL DEFAULT 'PENDING',
    Subtotal DECIMAL(12,2) NOT NULL,
    GSTAmount DECIMAL(12,2) NOT NULL DEFAULT 0,
    QSTAmount DECIMAL(12,2) NOT NULL DEFAULT 0,
    Tax DECIMAL(12,2) NOT NULL DEFAULT 0,
    Total DECIMAL(12,2) NOT NULL,
    CONSTRAINT FK_SalesOrder_Customer
        FOREIGN KEY (CustomerID)
        REFERENCES Customer(CustomerID),
    CONSTRAINT CK_SalesOrder_Subtotal
        CHECK (Subtotal >= 0),
    CONSTRAINT CK_SalesOrder_Tax
        CHECK (Tax >= 0),
    CONSTRAINT CK_SalesOrder_Total
        CHECK (Total >= 0),
    CONSTRAINT CK_SalesOrder_Status
        CHECK (
            OrderStatus IN
            ('PENDING', 'COMPLETED', 'CANCELLED')
        )
);
GO

/* =========================================
   8. ORDER ITEMS
   ========================================= */

CREATE TABLE OrderItem
(
    OrderItemID INT IDENTITY(1,1) PRIMARY KEY,
    OrderID INT NOT NULL,
    ProductID INT NOT NULL,
    Quantity INT NOT NULL,
    UnitPrice DECIMAL(12,2) NOT NULL,
    LineTotal AS
        (CONVERT(DECIMAL(12,2), Quantity * UnitPrice))
        PERSISTED,
    CONSTRAINT FK_OrderItem_Order
        FOREIGN KEY (OrderID)
        REFERENCES SalesOrder(OrderID),
    CONSTRAINT FK_OrderItem_Product
        FOREIGN KEY (ProductID)
        REFERENCES Product(ProductID),
    CONSTRAINT CK_OrderItem_Quantity
        CHECK (Quantity > 0),
    CONSTRAINT CK_OrderItem_UnitPrice
        CHECK (UnitPrice > 0)
);
GO

/* =========================================
   9. INVOICE
   ========================================= */

CREATE TABLE Invoice
(
    InvoiceID INT IDENTITY(1,1) PRIMARY KEY,
    OrderID INT NOT NULL UNIQUE,
    InvoiceNumber NVARCHAR(40) NOT NULL UNIQUE,
    InvoiceDate DATETIME2 NOT NULL DEFAULT SYSDATETIME(),
    Subtotal DECIMAL(12,2) NOT NULL,
    GSTAmount DECIMAL(12,2) NOT NULL DEFAULT 0,
    QSTAmount DECIMAL(12,2) NOT NULL DEFAULT 0,
    TaxAmount DECIMAL(12,2) NOT NULL DEFAULT 0,
    TotalAmount DECIMAL(12,2) NOT NULL,
    InvoiceStatus NVARCHAR(30) NOT NULL DEFAULT 'ISSUED',
    CONSTRAINT FK_Invoice_Order
        FOREIGN KEY (OrderID)
        REFERENCES SalesOrder(OrderID),
    CONSTRAINT CK_Invoice_Total
        CHECK (TotalAmount >= 0),
    CONSTRAINT CK_Invoice_Status
        CHECK (
            InvoiceStatus IN
            ('ISSUED', 'CANCELLED')
        )
);
GO

/* =========================================
   10. PAYMENT
   ========================================= */

CREATE TABLE Payment
(
    PaymentID INT IDENTITY(1,1) PRIMARY KEY,
    OrderID INT NOT NULL,
    PaymentMethod NVARCHAR(30) NOT NULL,
    PaymentAmount DECIMAL(12,2) NOT NULL,
    PaymentStatus NVARCHAR(30) NOT NULL,
    TransactionReference NVARCHAR(100),
    PaymentDate DATETIME2 NOT NULL DEFAULT SYSDATETIME(),
    CONSTRAINT FK_Payment_Order
        FOREIGN KEY (OrderID)
        REFERENCES SalesOrder(OrderID),
    CONSTRAINT CK_Payment_Amount
        CHECK (PaymentAmount > 0),
    CONSTRAINT CK_Payment_Method
        CHECK (
            PaymentMethod IN
            ('CREDIT_CARD', 'BANK_TRANSFER')
        ),
    CONSTRAINT CK_Payment_Status
        CHECK (
            PaymentStatus IN
            ('PENDING', 'SUCCESS', 'FAILED')
        )
);
GO

/* =========================================
   11. INDEXES
   ========================================= */

CREATE INDEX IX_Product_VendorID
ON Product(VendorID);
GO

CREATE INDEX IX_Product_ProductName
ON Product(ProductName);
GO

CREATE INDEX IX_Order_CustomerID
ON SalesOrder(CustomerID);
GO

CREATE INDEX IX_OrderItem_OrderID
ON OrderItem(OrderID);
GO

CREATE INDEX IX_OrderItem_ProductID
ON OrderItem(ProductID);
GO

CREATE INDEX IX_Payment_OrderID
ON Payment(OrderID);
GO

PRINT 'All database tables and indexes created successfully.';
GO