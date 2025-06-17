package com.timetracking.exception;

import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.NoHandlerFoundException;

import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    @ExceptionHandler(EntityNotFoundException.class)
    public ResponseEntity<ApiError> handleEntityNotFound(
            EntityNotFoundException ex, 
            HttpServletRequest request) {
        
        log.warn("Entity not found: {}", ex.getMessage());
        
        ApiError error = new ApiError(
            HttpStatus.NOT_FOUND,
            ex.getMessage(),
            request.getRequestURI()
        );
        
        return new ResponseEntity<>(error, HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(BusinessRuleViolationException.class)
    public ResponseEntity<ApiError> handleBusinessRuleViolation(
            BusinessRuleViolationException ex, 
            HttpServletRequest request) {
        
        log.warn("Business rule violation: {}", ex.getMessage());
        
        ApiError error = new ApiError(
            HttpStatus.BAD_REQUEST,
            ex.getMessage(),
            request.getRequestURI()
        );
        
        return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ApiError> handleIllegalArgument(
            IllegalArgumentException ex, 
            HttpServletRequest request) {
        
        log.warn("Illegal argument: {}", ex.getMessage());
        
        ApiError error = new ApiError(
            HttpStatus.BAD_REQUEST,
            "Nieprawidłowe dane wejściowe: " + ex.getMessage(),
            request.getRequestURI()
        );
        
        return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiError> handleValidationErrors(
            MethodArgumentNotValidException ex, 
            HttpServletRequest request) {
        
        Map<String, String> errors = new HashMap<>();
        
        ex.getBindingResult().getAllErrors().forEach((error) -> {
            String fieldName = ((FieldError) error).getField();
            String errorMessage = error.getDefaultMessage();
            errors.put(fieldName, errorMessage);
        });
        
        log.warn("Validation errors: {}", errors);
        
        ApiError error = new ApiError(
            HttpStatus.BAD_REQUEST,
            "Błędy walidacji: " + errors.toString(),
            request.getRequestURI()
        );
        
        return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiError> handleJsonParseError(
            HttpMessageNotReadableException ex, 
            HttpServletRequest request) {
        
        log.warn("JSON parse error: {}", ex.getMessage());
        
        ApiError error = new ApiError(
            HttpStatus.BAD_REQUEST,
            "Nieprawidłowy format JSON",
            request.getRequestURI()
        );
        
        return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ApiError> handleTypeMismatch(
            MethodArgumentTypeMismatchException ex, 
            HttpServletRequest request) {
        
        log.warn("Type mismatch: {}", ex.getMessage());
        
        ApiError error = new ApiError(
            HttpStatus.BAD_REQUEST,
            "Nieprawidłowy typ parametru: " + ex.getName(),
            request.getRequestURI()
        );
        
        return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ApiError> handleAccessDenied(
            AccessDeniedException ex, 
            HttpServletRequest request) {
        
        log.warn("Access denied: {}", ex.getMessage());
        
        ApiError error = new ApiError(
            HttpStatus.FORBIDDEN,
            "Brak uprawnień do tego zasobu",
            request.getRequestURI()
        );
        
        return new ResponseEntity<>(error, HttpStatus.FORBIDDEN);
    }

    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<ApiError> handleBadCredentials(
            BadCredentialsException ex, 
            HttpServletRequest request) {
        
        log.warn("Bad credentials: {}", ex.getMessage());
        
        ApiError error = new ApiError(
            HttpStatus.UNAUTHORIZED,
            "Nieprawidłowe dane logowania",
            request.getRequestURI()
        );
        
        return new ResponseEntity<>(error, HttpStatus.UNAUTHORIZED);
    }

    @ExceptionHandler(NoHandlerFoundException.class)
    public ResponseEntity<ApiError> handleNoHandlerFound(
            NoHandlerFoundException ex, 
            HttpServletRequest request) {
        
        log.warn("Invalid endpoint accessed: {} {}", ex.getHttpMethod(), ex.getRequestURL());
        
        ApiError error = new ApiError(
            HttpStatus.BAD_REQUEST,
            "Nieprawidłowy endpoint: " + ex.getHttpMethod() + " " + ex.getRequestURL(),
            request.getRequestURI()
        );
        
        return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(org.springframework.web.servlet.resource.NoResourceFoundException.class)
    public ResponseEntity<ApiError> handleNoResourceFound(
            org.springframework.web.servlet.resource.NoResourceFoundException ex, 
            HttpServletRequest request) {
        
        log.warn("Invalid endpoint accessed: {}", request.getRequestURI());
        
        ApiError error = new ApiError(
            HttpStatus.BAD_REQUEST,
            "Nieprawidłowy endpoint: " + request.getRequestURI(),
            request.getRequestURI()
        );
        
        return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiError> handleGenericError(
            Exception ex, 
            HttpServletRequest request) {
        
        // Check if this is a NoResourceFoundException (404 for missing endpoints)
        if (ex instanceof org.springframework.web.servlet.resource.NoResourceFoundException) {
            log.warn("Invalid endpoint accessed: {}", request.getRequestURI());
            
            ApiError error = new ApiError(
                HttpStatus.BAD_REQUEST,
                "Nieprawidłowy endpoint: " + request.getRequestURI(),
                request.getRequestURI()
            );
            
            return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
        }
        
        // Check message for other 404-related exceptions
        String errorMessage = ex.getMessage();
        if (errorMessage != null && 
            (errorMessage.contains("No handler found") || 
             errorMessage.contains("No mapping") ||
             errorMessage.contains("No static resource") ||
             errorMessage.contains("404"))) {
            
            log.warn("Invalid endpoint accessed: {}", request.getRequestURI());
            
            ApiError error = new ApiError(
                HttpStatus.BAD_REQUEST,
                "Nieprawidłowy endpoint: " + request.getRequestURI(),
                request.getRequestURI()
            );
            
            return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
        }
        
        // For debugging: log the actual exception details
        log.error("Unexpected error occurred. Exception type: {}, Message: {}", 
                  ex.getClass().getSimpleName(), ex.getMessage(), ex);
        
        ApiError error = new ApiError(
            HttpStatus.INTERNAL_SERVER_ERROR,
            "Wystąpił nieoczekiwany błąd serwera",
            request.getRequestURI()
        );
        
        return new ResponseEntity<>(error, HttpStatus.INTERNAL_SERVER_ERROR);
    }
}
