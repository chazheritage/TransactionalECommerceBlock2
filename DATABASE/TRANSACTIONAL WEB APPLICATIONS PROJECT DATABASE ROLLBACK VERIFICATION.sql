USE TransactionalECommerceDB;
GO

BEGIN TRANSACTION;

UPDATE dbo.Product
SET Quantity = 0
WHERE SKU IN ('TECH-001', 'TECH-002');

-- Check the trigger results.

SELECT
    SKU,
    ProductName,
    Quantity,
    ProductStatus
FROM dbo.Product
WHERE SKU IN ('TECH-001', 'TECH-002');

-- Undo the test.

ROLLBACK TRANSACTION;
GO

-- Verify that inventory and status were restored.

SELECT
    SKU,
    ProductName,
    Quantity,
    ProductStatus
FROM dbo.Product
WHERE SKU IN ('TECH-001', 'TECH-002');
GO