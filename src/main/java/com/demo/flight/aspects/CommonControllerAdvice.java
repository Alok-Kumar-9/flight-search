package com.demo.flight.aspects;

import com.demo.flight.constants.Constants;
import com.demo.flight.domain.response.ApiResponse;
import com.demo.flight.enums.Status;
import com.demo.flight.exception.FlightSystemException;
import com.demo.flight.exception.ResourceNotFoundException;
import com.demo.flight.exception.ValidationException;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * Global exception handler for all controllers.
 *
 * <p>Provides centralized exception handling and consistent error response format across all REST
 * endpoints.
 *
 * @author Flight System
 * @version 1.0
 */
@RestControllerAdvice
@Slf4j
public class CommonControllerAdvice {

  /** Handle resource not found exceptions. */
  @ExceptionHandler(ResourceNotFoundException.class)
  public ResponseEntity<ApiResponse<Map<String, String>>> handleResourceNotFoundException(
      ResourceNotFoundException ex) {
    log.error("Resource not found: {}", ex.getMessage());
    Map<String, String> errorDetails = new HashMap<>();
    errorDetails.put("errorCode", ex.getErrorCode());
    errorDetails.put("message", ex.getMessage());

    ApiResponse<Map<String, String>> response =
        ApiResponse.<Map<String, String>>builder()
            .status(Status.ERROR)
            .message(ex.getMessage())
            .data(errorDetails)
            .timestamp(LocalDateTime.now())
            .build();

    return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
  }

  /** Handle validation exceptions. */
  @ExceptionHandler(ValidationException.class)
  public ResponseEntity<ApiResponse<Map<String, String>>> handleValidationException(
      ValidationException ex) {
    log.error("Validation error: {}", ex.getMessage());
    Map<String, String> errorDetails = new HashMap<>();
    errorDetails.put("errorCode", ex.getErrorCode());
    errorDetails.put("message", ex.getMessage());

    ApiResponse<Map<String, String>> response =
        ApiResponse.<Map<String, String>>builder()
            .status(Status.ERROR)
            .message(ex.getMessage())
            .data(errorDetails)
            .timestamp(LocalDateTime.now())
            .build();

    return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
  }

  /** Handle method argument validation errors (from @Valid annotations). */
  @ExceptionHandler(MethodArgumentNotValidException.class)
  public ResponseEntity<ApiResponse<Map<String, String>>> handleMethodArgumentNotValidException(
      MethodArgumentNotValidException ex) {
    log.error("Validation error: {}", ex.getMessage());
    Map<String, String> errors = new HashMap<>();
    ex.getBindingResult()
        .getAllErrors()
        .forEach(
            error -> {
              String fieldName = ((FieldError) error).getField();
              String errorMessage = error.getDefaultMessage();
              errors.put(fieldName, errorMessage);
            });

    Map<String, String> errorDetails = new HashMap<>();
    errorDetails.put("errorCode", Constants.ERROR_CODE_VALIDATION_ERROR);
    errorDetails.put("validationErrors", errors.toString());

    ApiResponse<Map<String, String>> response =
        ApiResponse.<Map<String, String>>builder()
            .status(Status.ERROR)
            .message(Constants.MESSAGE_VALIDATION_FAILED)
            .data(errorDetails)
            .timestamp(LocalDateTime.now())
            .build();

    return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
  }

  /**
   * Handle constraint violation exceptions (from @Validated on path variables and request params).
   */
  @ExceptionHandler(ConstraintViolationException.class)
  public ResponseEntity<ApiResponse<Map<String, String>>> handleConstraintViolationException(
      ConstraintViolationException ex) {
    log.error("Constraint violation: {}", ex.getMessage());
    Map<String, String> errors =
        ex.getConstraintViolations().stream()
            .collect(
                Collectors.toMap(
                    violation ->
                        violation
                            .getPropertyPath()
                            .toString()
                            .split("\\.")[
                            violation.getPropertyPath().toString().split("\\.").length - 1],
                    ConstraintViolation::getMessage));

    Map<String, String> errorDetails = new HashMap<>();
    errorDetails.put("errorCode", Constants.ERROR_CODE_VALIDATION_ERROR);
    errorDetails.put("validationErrors", errors.toString());

    ApiResponse<Map<String, String>> response =
        ApiResponse.<Map<String, String>>builder()
            .status(Status.ERROR)
            .message(Constants.MESSAGE_VALIDATION_FAILED)
            .data(errorDetails)
            .timestamp(LocalDateTime.now())
            .build();

    return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
  }

  /** Handle generic flight system exceptions. */
  @ExceptionHandler(FlightSystemException.class)
  public ResponseEntity<ApiResponse<Map<String, String>>> handleFlightSystemException(
      FlightSystemException ex) {
    log.error("Flight system error: {}", ex.getMessage(), ex);
    Map<String, String> errorDetails = new HashMap<>();
    errorDetails.put("errorCode", ex.getErrorCode());
    errorDetails.put("message", ex.getMessage());

    ApiResponse<Map<String, String>> response =
        ApiResponse.<Map<String, String>>builder()
            .status(Status.ERROR)
            .message(ex.getMessage())
            .data(errorDetails)
            .timestamp(LocalDateTime.now())
            .build();

    return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
  }

  /** Handle all other unhandled exceptions. */
  @ExceptionHandler(Exception.class)
  public ResponseEntity<ApiResponse<Map<String, String>>> handleGenericException(Exception ex) {
    log.error("Unexpected error: {}", ex.getMessage(), ex);
    Map<String, String> errorDetails = new HashMap<>();
    errorDetails.put("errorCode", Constants.ERROR_CODE_INTERNAL_SERVER_ERROR);
    errorDetails.put("message", "An unexpected error occurred");

    ApiResponse<Map<String, String>> response =
        ApiResponse.<Map<String, String>>builder()
            .status(Status.ERROR)
            .message(Constants.MESSAGE_UNEXPECTED_ERROR)
            .data(errorDetails)
            .timestamp(LocalDateTime.now())
            .build();

    return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
  }
}
