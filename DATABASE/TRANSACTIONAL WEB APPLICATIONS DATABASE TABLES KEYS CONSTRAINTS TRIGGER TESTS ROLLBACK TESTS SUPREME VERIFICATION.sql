USE TransactionalECommerceDB;
GO

-- 1. Verify tables
SELECT TABLE_NAME
FROM INFORMATION_SCHEMA.TABLES
WHERE TABLE_TYPE = 'BASE TABLE'
ORDER BY TABLE_NAME;

-- 2. Verify primary keys
SELECT
    OBJECT_NAME(parent_object_id) AS TableName,
    name AS PrimaryKeyName
FROM sys.key_constraints
WHERE type = 'PK'
ORDER BY TableName;

-- 3. Verify foreign keys
SELECT
    OBJECT_NAME(parent_object_id) AS TableName,
    name AS ForeignKeyName
FROM sys.foreign_keys
ORDER BY TableName;

-- 4. Verify unique constraints and indexes
SELECT
    OBJECT_NAME(object_id) AS TableName,
    name AS IndexName,
    is_unique
FROM sys.indexes
WHERE is_unique = 1
  AND is_hypothetical = 0
ORDER BY TableName;

-- 5. Verify trigger
SELECT
    name AS TriggerName,
    OBJECT_NAME(parent_id) AS ParentTable,
    is_disabled
FROM sys.triggers
WHERE name = 'TR_Product_UpdateStatus';
GO

USE TransactionalECommerceDB;
GO

SELECT
    TABLE_SCHEMA,
    TABLE_NAME
FROM INFORMATION_SCHEMA.TABLES
WHERE TABLE_TYPE = 'BASE TABLE'
ORDER BY TABLE_NAME;
GO

USE TransactionalECommerceDB;
GO

SELECT
    name AS TriggerName,
    OBJECT_NAME(parent_id) AS ParentTable,
    is_disabled AS IsDisabled,
    OBJECT_DEFINITION(object_id) AS TriggerDefinition
FROM sys.triggers
WHERE name = 'TR_Product_UpdateStatus';
GO

USE TransactionalECommerceDB;
GO

-- PRIMARY KEYS
SELECT
    OBJECT_NAME(parent_object_id) AS TableName,
    name AS PrimaryKeyName
FROM sys.key_constraints
WHERE type = 'PK'
ORDER BY TableName;
GO

-- FOREIGN KEYS
SELECT
    OBJECT_NAME(parent_object_id) AS ChildTable,
    name AS ForeignKeyName,
    OBJECT_NAME(referenced_object_id) AS ParentTable
FROM sys.foreign_keys
ORDER BY ChildTable;
GO

USE TransactionalECommerceDB;
GO

BEGIN TRY

    BEGIN TRANSACTION;

    -- TEST A:
    -- Set two products to zero inventory.

    UPDATE dbo.Product
    SET Quantity = 0
    WHERE SKU IN ('TECH-001', 'TECH-002');

    SELECT
        SKU,
        ProductName,
        Quantity,
        ProductStatus
    FROM dbo.Product
    WHERE SKU IN ('TECH-001', 'TECH-002');

    -- TEST B:
    -- Restore positive inventory temporarily.

    UPDATE dbo.Product
    SET Quantity = 5
    WHERE SKU IN ('TECH-001', 'TECH-002');

    SELECT
        SKU,
        ProductName,
        Quantity,
        ProductStatus
    FROM dbo.Product
    WHERE SKU IN ('TECH-001', 'TECH-002');

    -- Undo all test modifications.

    ROLLBACK TRANSACTION;

    PRINT 'Trigger tests completed. Test changes rolled back.';

END TRY

BEGIN CATCH

    IF @@TRANCOUNT > 0
        ROLLBACK TRANSACTION;

    THROW;

END CATCH;
GO

-- Verify original values were restored.

SELECT
    SKU,
    ProductName,
    Quantity,
    ProductStatus
FROM dbo.Product
WHERE SKU IN ('TECH-001', 'TECH-002');
GO

USE TransactionalECommerceDB;
GO

-- UNIQUE INDEXES AND CONSTRAINTS
SELECT
    OBJECT_NAME(object_id) AS TableName,
    name AS IndexName,
    is_unique,
    is_primary_key
FROM sys.indexes
WHERE is_unique = 1
  AND is_hypothetical = 0
ORDER BY TableName;
GO

-- CHECK CONSTRAINTS
SELECT
    OBJECT_NAME(parent_object_id) AS TableName,
    name AS ConstraintName,
    definition,
    is_disabled
FROM sys.check_constraints
ORDER BY TableName;
GO

-- NOT NULL COLUMNS
SELECT
    TABLE_NAME,
    COLUMN_NAME,
    DATA_TYPE,
    IS_NULLABLE
FROM INFORMATION_SCHEMA.COLUMNS
WHERE IS_NULLABLE = 'NO'
ORDER BY TABLE_NAME, ORDINAL_POSITION;
GO

USE TransactionalECommerceDB;
GO

-- VENDORS
SELECT * FROM dbo.Vendor;
GO

-- CUSTOMERS
SELECT * FROM dbo.Customer;
GO

-- PRODUCTS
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

-- APPLICATION ROLES
SELECT * FROM dbo.AppRole;
GO