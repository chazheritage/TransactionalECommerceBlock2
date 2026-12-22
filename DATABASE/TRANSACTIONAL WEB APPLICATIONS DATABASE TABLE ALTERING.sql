USE TransactionalECommerceDB;
GO

-- Remove the existing unique constraint on VendorID.
ALTER TABLE dbo.AppUser
DROP CONSTRAINT [UQ__AppUser__FC8618D2BE5D735E];
GO

-- Allow multiple NULL VendorIDs while preserving uniqueness
-- for VendorIDs that actually have a value.
CREATE UNIQUE INDEX UX_AppUser_VendorID_NotNull
ON dbo.AppUser (VendorID)
WHERE VendorID IS NOT NULL;
GO