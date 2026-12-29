package com.incidentintel.incident_platform.exception;

import java.time.Instant;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.incidentintel.incident_platform.dto.ApiErrorResponse;

import jakarta.servlet.http.HttpServletRequest;

@RestControllerAdvice
public class GlobalExceptionHandler{

    @ExceptionHandler(IncidentNotFoundException.class)
    public ResponseEntity<ApiErrorResponse> handleNotFoundException(IncidentNotFoundException exception, HttpServletRequest request){
        ApiErrorResponse response = new ApiErrorResponse(HttpStatus.NOT_FOUND.value(), 
        HttpStatus.NOT_FOUND.getReasonPhrase(), 
        exception.getMessage(), 
        request.getRequestURI(), 
        Instant.now());

        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
    }

    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<ApiErrorResponse> handleInvalidIncidentStatus(
        IllegalStateException exception, HttpServletRequest request){

            ApiErrorResponse response = new ApiErrorResponse(HttpStatus.BAD_REQUEST.value(), 
            HttpStatus.BAD_REQUEST.getReasonPhrase(), 
            exception.getMessage(), request.getRequestURI(), Instant.now());

            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
    }
}
