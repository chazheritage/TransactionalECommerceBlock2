USE TransactionalECommerceDB;
GO

/* ==========================================
   TEST 1: DATABASE TABLES
   ========================================== */

SELECT
    TABLE_SCHEMA,
    TABLE_NAME
FROM INFORMATION_SCHEMA.TABLES
WHERE TABLE_TYPE = 'BASE TABLE'
ORDER BY TABLE_NAME;
GO

/* ==========================================
   TEST 2: PRODUCT RECORDS
   ========================================== */

SELECT
    ProductID,
    SKU,
    ProductName,
    Price,
    Quantity,
    ProductStatus,
    VendorID
FROM dbo.Product
ORDER BY ProductID;
GO

/* ==========================================
   TEST 3: APPLICATION ROLES
   ========================================== */

SELECT *
FROM dbo.AppRole;
GO

/* ==========================================
   TEST 4: INVENTORY TRIGGER
   ========================================== */

SELECT
    name AS TriggerName,
    OBJECT_NAME(parent_id) AS ParentTable,
    is_disabled AS IsDisabled
FROM sys.triggers
WHERE name = 'TR_Product_UpdateStatus';
GO

/* ==========================================
   TEST 5: FOREIGN KEY RELATIONSHIPS
   ========================================== */

SELECT
    OBJECT_NAME(parent_object_id) AS TableName,
    name AS ForeignKeyName
FROM sys.foreign_keys
ORDER BY TableName;
GO

/* ==========================================
   TEST 6: TABLE COLUMN DEFINITIONS
   ========================================== */

SELECT
    TABLE_NAME,
    COLUMN_NAME,
    DATA_TYPE,
    IS_NULLABLE
FROM INFORMATION_SCHEMA.COLUMNS
ORDER BY TABLE_NAME, ORDINAL_POSITION;
GO