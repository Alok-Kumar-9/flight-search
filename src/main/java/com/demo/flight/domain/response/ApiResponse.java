package com.demo.flight.domain.response;

import com.demo.flight.constants.Constants;
import com.demo.flight.enums.Status;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Standard API response wrapper for all endpoints.
 *
 * <p>Provides consistent response structure across all APIs with status, message, data, and
 * timestamp fields.
 *
 * @author Flight System
 * @version 1.0
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ApiResponse<T> {

  /** Response status (SUCCESS, ERROR, etc.) */
  private Status status;

  /** Response message */
  private String message;

  /** Response data payload */
  private T data;

  /** Timestamp of the response */
  @Builder.Default private LocalDateTime timestamp = LocalDateTime.now();

  /** Create a success response. */
  public static <T> ApiResponse<T> success(T data) {
    return ApiResponse.<T>builder()
        .status(Status.SUCCESS)
        .message(Constants.MESSAGE_OPERATION_COMPLETED_SUCCESSFULLY)
        .data(data)
        .timestamp(LocalDateTime.now())
        .build();
  }

  /** Create a success response with custom message. */
  public static <T> ApiResponse<T> success(T data, String message) {
    return ApiResponse.<T>builder()
        .status(Status.SUCCESS)
        .message(message)
        .data(data)
        .timestamp(LocalDateTime.now())
        .build();
  }

  /** Create an error response. */
  public static <T> ApiResponse<T> error(String message) {
    return ApiResponse.<T>builder()
        .status(Status.ERROR)
        .message(message)
        .timestamp(LocalDateTime.now())
        .build();
  }
}
