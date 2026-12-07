# Doctor-Appointment

## Run locally

This project connects to the local SQL Server Express instance using Windows Authentication. It uses the Windows account that starts the app, so no SQL username or password is needed. The account must have access to the `doctor_appointment` database.

After importing or reloading the Maven project in IntelliJ, run `DoctorAppointmentApplication`. Maven downloads Microsoft's Windows authentication library, and the application loads it at startup.

You can also start the app with:

```powershell
.\mvnw.cmd spring-boot:run
```
