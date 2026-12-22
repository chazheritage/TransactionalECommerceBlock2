USE TransactionalECommerceDB;
GO

CREATE OR ALTER TRIGGER dbo.TR_Product_UpdateStatus
ON dbo.Product
AFTER INSERT, UPDATE
AS
BEGIN
    SET NOCOUNT ON;

    -- Prevent recursive execution.
    IF TRIGGER_NESTLEVEL() > 1
        RETURN;

    -- Update every affected product.
    UPDATE P
    SET
        ProductStatus =
            CASE
                WHEN P.Quantity = 0
                    THEN 'OUT_OF_STOCK'
                ELSE 'IN_STOCK'
            END,

        UpdatedAt = SYSDATETIME()

    FROM dbo.Product AS P

    INNER JOIN inserted AS I
        ON P.ProductID = I.ProductID

    WHERE
        P.ProductStatus <>
            CASE
                WHEN P.Quantity = 0
                    THEN 'OUT_OF_STOCK'
                ELSE 'IN_STOCK'
            END;
END;
GO

PRINT 'Inventory status trigger created successfully.';
GO