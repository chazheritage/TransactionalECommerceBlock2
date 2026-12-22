IF DB_ID('TransactionalECommerceDB') IS NULL
BEGIN
    CREATE DATABASE TransactionalECommerceDB;
END;
GO

USE TransactionalECommerceDB;
GO

PRINT 'TransactionalECommerceDB created successfully.';
GO