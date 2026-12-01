-- Demo data for SQL Server database: doctor_appointment
-- Run this script in SSMS after selecting the doctor_appointment database.
-- It is safe to run more than once: users are matched by email and doctors by user_id.

USE [doctor_appointment];
GO

SET XACT_ABORT ON;
BEGIN TRANSACTION;

DECLARE @Doctor1UserId BIGINT;
DECLARE @Doctor2UserId BIGINT;
DECLARE @Doctor3UserId BIGINT;

IF NOT EXISTS (SELECT 1 FROM dbo.users WHERE email = N'demo.cardiology@example.com')
    INSERT INTO dbo.users (name, email, password, role)
    VALUES (N'Demo Cardiologist', N'demo.cardiology@example.com', N'demo-password', N'DOCTOR');
SELECT @Doctor1UserId = id FROM dbo.users WHERE email = N'demo.cardiology@example.com';

IF NOT EXISTS (SELECT 1 FROM dbo.users WHERE email = N'demo.dermatology@example.com')
    INSERT INTO dbo.users (name, email, password, role)
    VALUES (N'Demo Dermatologist', N'demo.dermatology@example.com', N'demo-password', N'DOCTOR');
SELECT @Doctor2UserId = id FROM dbo.users WHERE email = N'demo.dermatology@example.com';

IF NOT EXISTS (SELECT 1 FROM dbo.users WHERE email = N'demo.pediatrics@example.com')
    INSERT INTO dbo.users (name, email, password, role)
    VALUES (N'Demo Pediatrician', N'demo.pediatrics@example.com', N'demo-password', N'DOCTOR');
SELECT @Doctor3UserId = id FROM dbo.users WHERE email = N'demo.pediatrics@example.com';

IF NOT EXISTS (SELECT 1 FROM dbo.Doctors WHERE user_id = @Doctor1UserId)
    INSERT INTO dbo.Doctors (specialty, work_start, work_end, slot_minutes, user_id, role)
    VALUES (N'Cardiology', '09:00:00', '13:00:00', 30, @Doctor1UserId, N'DOCTOR');

IF NOT EXISTS (SELECT 1 FROM dbo.Doctors WHERE user_id = @Doctor2UserId)
    INSERT INTO dbo.Doctors (specialty, work_start, work_end, slot_minutes, user_id, role)
    VALUES (N'Dermatology', '10:00:00', '14:00:00', 20, @Doctor2UserId, N'DOCTOR');

IF NOT EXISTS (SELECT 1 FROM dbo.Doctors WHERE user_id = @Doctor3UserId)
    INSERT INTO dbo.Doctors (specialty, work_start, work_end, slot_minutes, user_id, role)
    VALUES (N'Pediatrics', '08:00:00', '12:00:00', 30, @Doctor3UserId, N'DOCTOR');

COMMIT TRANSACTION;
GO

-- Use one of these DoctorId values in Swagger's id parameter.
SELECT d.id AS DoctorId, u.name AS DoctorName, d.specialty, d.work_start, d.work_end, d.slot_minutes
FROM dbo.Doctors AS d
JOIN dbo.users AS u ON u.id = d.user_id
WHERE u.email IN (
    N'demo.cardiology@example.com',
    N'demo.dermatology@example.com',
    N'demo.pediatrics@example.com'
)
ORDER BY d.id;
GO
