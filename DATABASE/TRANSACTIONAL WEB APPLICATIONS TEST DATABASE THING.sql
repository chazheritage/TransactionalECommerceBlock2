CREATE DATABASE CollegeDB;
GO
 
USE CollegeDB;
GO
 
CREATE TABLE Departments (
    Id INT IDENTITY(1,1) PRIMARY KEY,
    Name NVARCHAR(100) NOT NULL UNIQUE
);
 
CREATE TABLE Instructors (
    Id INT IDENTITY(1,1) PRIMARY KEY,
    Name NVARCHAR(100) NOT NULL,
    DepartmentId INT NOT NULL,
    CONSTRAINT FK_Instructors_Departments 
        FOREIGN KEY (DepartmentId) REFERENCES Departments(Id)
);
 
CREATE TABLE Courses (
    Id INT IDENTITY(1,1) PRIMARY KEY,
    Title NVARCHAR(150) NOT NULL,
    InstructorId INT NOT NULL,
    CONSTRAINT FK_Courses_Instructors 
        FOREIGN KEY (InstructorId) REFERENCES Instructors(Id)
);
 
CREATE TABLE Students (
    Id INT IDENTITY(1,1) PRIMARY KEY,
    Name NVARCHAR(100) NOT NULL,
    Program NVARCHAR(100) NOT NULL
);
 
CREATE TABLE Enrollments (
    StudentId INT NOT NULL,
    CourseId INT NOT NULL,
    CONSTRAINT PK_Enrollments PRIMARY KEY (StudentId, CourseId),
    CONSTRAINT FK_Enrollments_Students 
        FOREIGN KEY (StudentId) REFERENCES Students(Id) ON DELETE CASCADE,
    CONSTRAINT FK_Enrollments_Courses 
        FOREIGN KEY (CourseId) REFERENCES Courses(Id) ON DELETE CASCADE
);
 
-- Physical performance indexes on Foreign Keys
CREATE INDEX IX_Instructors_DepartmentId ON Instructors(DepartmentId);
CREATE INDEX IX_Courses_InstructorId ON Courses(InstructorId);
CREATE INDEX IX_Enrollments_CourseId ON Enrollments(CourseId);
GO