USE TransactionalECommerceDB;
GO

BEGIN TRANSACTION;

-- Set two products to zero inventory.
UPDATE dbo.Product
SET Quantity = 0
WHERE SKU IN ('TECH-001', 'TECH-002');

-- Inspect the trigger results.
SELECT
    SKU,
    ProductName,
    Quantity,
    ProductStatus
FROM dbo.Product
WHERE SKU IN ('TECH-001', 'TECH-002');

-- Undo all test changes.
ROLLBACK TRANSACTION;
GO

-- Confirm original records were restored.
SELECT
    SKU,
    ProductName,
    Quantity,
    ProductStatus
FROM dbo.Product
WHERE SKU IN ('TECH-001', 'TECH-002');
GO