USE TransactionalECommerceDB;
GO

/* =========================================
   1. VENDORS
   ========================================= */

IF NOT EXISTS (
    SELECT 1 FROM dbo.Vendor
    WHERE Email = 'techsource@gmail.com'
)
BEGIN
    INSERT INTO dbo.Vendor
    (VendorName, ContactName, Email, Phone)
    VALUES
    ('TechSource Electronics', 'Robert Thompson',
     'techsource@gmail.com', '514-387-2966');
END;

IF NOT EXISTS (
    SELECT 1 FROM dbo.Vendor
    WHERE Email = 'digitalworld@yahoo.com'
)
BEGIN
    INSERT INTO dbo.Vendor
    (VendorName, ContactName, Email, Phone)
    VALUES
    ('Digital World Supplies', 'Jane Rodriguez',
     'digitalworld@yahoo.com', '514-792-4388');
END;
GO

/* =========================================
   2. CUSTOMERS
   ========================================= */

IF NOT EXISTS (
    SELECT 1 FROM dbo.Customer
    WHERE Email = 'msampson@gmail.com'
)
BEGIN
    INSERT INTO dbo.Customer
    (FirstName, LastName, Email, Phone)
    VALUES
    ('Mark', 'Sampson',
     'msampson@gmail.com', '514-641-8744');
END;

IF NOT EXISTS (
    SELECT 1 FROM dbo.Customer
    WHERE Email = 'jessicamclean@hotmail.com'
)
BEGIN
    INSERT INTO dbo.Customer
    (FirstName, LastName, Email, Phone)
    VALUES
    ('Jessica', 'McLean',
     'jessicamclean@hotmail.com', '514-038-5311');
END;

IF NOT EXISTS (
    SELECT 1 FROM dbo.Customer
    WHERE Email = 'davidjohnson@hotmail.com'
)
BEGIN
    INSERT INTO dbo.Customer
    (FirstName, LastName, Email, Phone)
    VALUES
    ('David', 'Johnson',
     'davidjohnson@hotmail.com', '514-387-7821');
END;
GO

/* =========================================
   3. PRODUCTS
   ========================================= */

IF NOT EXISTS (
    SELECT 1 FROM dbo.Product WHERE SKU = 'TECH-001'
)
INSERT INTO dbo.Product
(SKU, ProductName, Description, Price, Quantity, VendorID)
SELECT
'TECH-001', 'Wireless Keyboard',
'Wireless computer keyboard', 49.99, 15, VendorID
FROM dbo.Vendor
WHERE Email = 'techsource@gmail.com';

IF NOT EXISTS (
    SELECT 1 FROM dbo.Product WHERE SKU = 'TECH-002'
)
INSERT INTO dbo.Product
(SKU, ProductName, Description, Price, Quantity, VendorID)
SELECT
'TECH-002', 'Wireless Mouse',
'Wireless optical mouse', 24.99, 20, VendorID
FROM dbo.Vendor
WHERE Email = 'techsource@gmail.com';

IF NOT EXISTS (
    SELECT 1 FROM dbo.Product WHERE SKU = 'TECH-003'
)
INSERT INTO dbo.Product
(SKU, ProductName, Description, Price, Quantity, VendorID)
SELECT
'TECH-003', 'Gaming Headset',
'Over-ear gaming headset', 89.99, 8, VendorID
FROM dbo.Vendor
WHERE Email = 'techsource@gmail.com';

IF NOT EXISTS (
    SELECT 1 FROM dbo.Product WHERE SKU = 'DIG-001'
)
INSERT INTO dbo.Product
(SKU, ProductName, Description, Price, Quantity, VendorID)
SELECT
'DIG-001', 'USB-C Hub',
'Multiport USB-C adapter', 39.99, 12, VendorID
FROM dbo.Vendor
WHERE Email = 'digitalworld@yahoo.com';

IF NOT EXISTS (
    SELECT 1 FROM dbo.Product WHERE SKU = 'DIG-002'
)
INSERT INTO dbo.Product
(SKU, ProductName, Description, Price, Quantity, VendorID)
SELECT
'DIG-002', 'External SSD',
'Portable external solid-state drive', 119.99, 5, VendorID
FROM dbo.Vendor
WHERE Email = 'digitalworld@yahoo.com';

IF NOT EXISTS (
    SELECT 1 FROM dbo.Product WHERE SKU = 'DIG-003'
)
INSERT INTO dbo.Product
(SKU, ProductName, Description, Price, Quantity, VendorID)
SELECT
'DIG-003', 'Webcam',
'Full HD webcam', 59.99, 0, VendorID
FROM dbo.Vendor
WHERE Email = 'digitalworld@yahoo.com';
GO

/* =========================================
   4. APPLICATION ROLES
   ========================================= */

IF NOT EXISTS (
    SELECT 1 FROM dbo.AppRole WHERE RoleName = 'ADMIN'
)
INSERT INTO dbo.AppRole(RoleName) VALUES ('ADMIN');

IF NOT EXISTS (
    SELECT 1 FROM dbo.AppRole WHERE RoleName = 'VENDOR'
)
INSERT INTO dbo.AppRole(RoleName) VALUES ('VENDOR');

IF NOT EXISTS (
    SELECT 1 FROM dbo.AppRole WHERE RoleName = 'CUSTOMER'
)
INSERT INTO dbo.AppRole(RoleName) VALUES ('CUSTOMER');
GO

PRINT 'Sample data successfully verified and inserted.';
GO