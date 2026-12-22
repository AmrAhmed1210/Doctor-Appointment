# Exceptions and HTTP status codes

An exception describes the problem in Java. The HTTP status code is the result sent back by the API. `GlobalExceptionHandler` connects the two.

## Current handlers

| Exception | HTTP status | Meaning | Example |
|---|---:|---|---|
| `ResourceNotFoundException` | `404 Not Found` | The requested resource does not exist. | Looking up a doctor, user, or appointment ID that is not in the database. |
| `AppointmentConflictException` | `409 Conflict` | The operation conflicts with the current appointment state. | Confirming an appointment that is not `PENDING`, or trying to book an already booked slot. |
| `IllegalArgumentException` | `400 Bad Request` | The request contains invalid or missing values. | Missing booking fields, a past appointment time, or an invalid slot. |
| `HttpMessageNotReadableException` | `400 Bad Request` | The request body cannot be read or converted to the expected Java types. | Sending text where a number is expected, or an invalid date/time format. |
| Other exceptions (`Exception`) | `500 Internal Server Error` | An unexpected server-side error occurred. | An unhandled programming or database error. |

## How the handlers are selected

All five handlers are registered, but a single request normally reaches only one handler: the one matching the exception that was thrown. For example, a missing doctor throws `ResourceNotFoundException` and reaches the 404 handler. A malformed date in the request body throws `HttpMessageNotReadableException` and reaches its 400 handler.

`Exception` is the general fallback for errors that do not match a more specific handler. Its position in the file does not prevent the specific handlers from being selected. A handler runs only when code throws its matching exception type.

Appointment state conflicts use the project's `AppointmentConflictException`, which is mapped to `409 Conflict`.

## Quick guide

- `400`: the request data is invalid.
- `404`: the requested resource was not found.
- `409`: the request conflicts with the resource's current state.
- `500`: an unexpected server error occurred.
