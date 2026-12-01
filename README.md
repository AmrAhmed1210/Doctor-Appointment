# Doctor-Appointment

## Run locally

This project connects to SQL Server. Set the database password in PowerShell, then start the application:

```powershell
$env:DB_PASSWORD = "your SQL Server password"
.\mvnw.cmd spring-boot:run
```

The database username defaults to `appuser`. To use another username, set `DB_USERNAME` before starting the app.
