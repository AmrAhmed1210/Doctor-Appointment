package com.example.doctorappointment.exception;


import org.springframework.http.HttpStatus; //500,404,200
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ResourceNotFoundException.class)

    public ResponseEntity<Map<String, String>> handleNotFound(ResourceNotFoundException exception) {
        return ResponseEntity
                // Sets HTTP status to 404 NOT FOUND
                .status(HttpStatus.NOT_FOUND)

                // Returns the error message in the response body
                .body(Map.of("message", exception.getMessage()));
    }


    @ExceptionHandler(AppointmentConflictException.class)
    public ResponseEntity<Map<String, String>> handleAppointmentConflict(
            AppointmentConflictException exception) {

        return ResponseEntity
                .status(HttpStatus.CONFLICT)
                .body(Map.of("message", exception.getMessage()));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, String>> handleUnexpectedError(Exception exception) {

        return ResponseEntity
                // Sets HTTP status to 500 INTERNAL SERVER ERROR
                .status(HttpStatus.INTERNAL_SERVER_ERROR)

                // Returns the error message in the response body
                .body(Map.of("message", "An unexpected error occurred"));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> handleBadRequest(
            IllegalArgumentException exception) {

        return ResponseEntity
                // Sets HTTP status to 400 BAD REQUEST
                .status(HttpStatus.BAD_REQUEST)
                // Returns the error message in the response body
                .body(Map.of("message", exception.getMessage()));
    }

    //--> handle unreadable request body if an invalid value is provided in the request body, such as a string instead of a number
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Map<String, String>> handleUnreadableBody(
            HttpMessageNotReadableException exception) {

        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(Map.of("message", "Request body has invalid values"));
    }
}

