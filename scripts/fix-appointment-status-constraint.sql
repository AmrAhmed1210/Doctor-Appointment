USE doctor_appointment;
GO

BEGIN TRY
    BEGIN TRANSACTION;

    IF EXISTS (
        SELECT 1
        FROM sys.check_constraints
        WHERE name = N'CK__appointme__appoi__5CD6CB2B'
          AND parent_object_id = OBJECT_ID(N'dbo.appointments')
    )
    BEGIN
        ALTER TABLE dbo.appointments
            DROP CONSTRAINT [CK__appointme__appoi__5CD6CB2B];
    END;

    IF NOT EXISTS (
        SELECT 1
        FROM sys.check_constraints
        WHERE name = N'CK_appointments_appointment_status'
          AND parent_object_id = OBJECT_ID(N'dbo.appointments')
    )
    BEGIN
        ALTER TABLE dbo.appointments WITH CHECK
            ADD CONSTRAINT [CK_appointments_appointment_status]
            CHECK ([appointment_status] IN (N'BOOKED', N'CANCELLED', N'COMPLETED', N'PENDING'));
    END;

    ALTER TABLE dbo.appointments
        CHECK CONSTRAINT [CK_appointments_appointment_status];

    COMMIT TRANSACTION;
END TRY
BEGIN CATCH
    IF XACT_STATE() <> 0
        ROLLBACK TRANSACTION;
    THROW;
END CATCH;
GO
