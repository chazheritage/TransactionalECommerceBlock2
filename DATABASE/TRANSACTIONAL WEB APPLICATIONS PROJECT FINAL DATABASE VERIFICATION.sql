USE TransactionalECommerceDB;
GO

-- A. Verify all ten tables.

SELECT
    TABLE_NAME
FROM INFORMATION_SCHEMA.TABLES
WHERE TABLE_TYPE = 'BASE TABLE'
ORDER BY TABLE_NAME;
GO

-- B. Verify all sample products.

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

-- C. Verify the trigger.

SELECT
    name,
    OBJECT_NAME(parent_id) AS ParentTable,
    is_disabled
FROM sys.triggers
WHERE name = 'TR_Product_UpdateStatus';
GO

-- D. Verify foreign keys.

SELECT
    OBJECT_NAME(parent_object_id) AS TableName,
    name AS ForeignKeyName
FROM sys.foreign_keys
ORDER BY TableName;
GO

-- E. Verify sample roles.

SELECT * FROM dbo.AppRole;
GO