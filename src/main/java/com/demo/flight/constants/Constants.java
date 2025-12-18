package com.demo.flight.constants;

/**
 * Constants class containing all common string literals used throughout the application.
 *
 * <p>This class provides a centralized location for all string constants to improve maintainability
 * and reduce the risk of typos. All constants are public static final.
 *
 * @author Flight System
 * @version 1.0
 */
public final class Constants {

  /** Private constructor to prevent instantiation. */
  private Constants() {
    throw new UnsupportedOperationException("Constants class cannot be instantiated");
  }

  // ==================== Error Codes ====================

  /** Error code for general flight system errors. */
  public static final String ERROR_CODE_FLIGHT_SYSTEM_ERROR = "FLIGHT_SYSTEM_ERROR";

  /** Error code for resource not found errors. */
  public static final String ERROR_CODE_RESOURCE_NOT_FOUND = "RESOURCE_NOT_FOUND";

  /** Error code for validation errors. */
  public static final String ERROR_CODE_VALIDATION_ERROR = "VALIDATION_ERROR";

  /** Error code for internal server errors. */
  public static final String ERROR_CODE_INTERNAL_SERVER_ERROR = "INTERNAL_SERVER_ERROR";

  // ==================== Success Messages ====================

  /** Default success message for operations. */
  public static final String MESSAGE_OPERATION_COMPLETED_SUCCESSFULLY =
      "Operation completed successfully";

  /** Success message for airport creation. */
  public static final String MESSAGE_AIRPORT_CREATED_SUCCESSFULLY = "Airport created successfully";

  /** Success message for airport update. */
  public static final String MESSAGE_AIRPORT_UPDATED_SUCCESSFULLY = "Airport updated successfully";

  /** Success message for airport deletion. */
  public static final String MESSAGE_AIRPORT_DELETED_SUCCESSFULLY = "Airport deleted successfully";

  /** Success message for flight creation. */
  public static final String MESSAGE_FLIGHT_CREATED_SUCCESSFULLY = "Flight created successfully";

  /** Success message for flight update. */
  public static final String MESSAGE_FLIGHT_UPDATED_SUCCESSFULLY = "Flight updated successfully";

  /** Success message for flight deletion. */
  public static final String MESSAGE_FLIGHT_DELETED_SUCCESSFULLY = "Flight deleted successfully";

  /** Success message for schedule creation. */
  public static final String MESSAGE_SCHEDULE_CREATED_SUCCESSFULLY =
      "Schedules created successfully";

  /** Success message for schedule update. */
  public static final String MESSAGE_SCHEDULE_UPDATED_SUCCESSFULLY =
      "Schedule updated successfully";

  /** Success message for schedule deletion. */
  public static final String MESSAGE_SCHEDULE_DELETED_SUCCESSFULLY =
      "Schedule deleted successfully";

  /** Success message for seat creation. */
  public static final String MESSAGE_SEAT_CREATED_SUCCESSFULLY = "Seat created successfully";

  /** Success message for seat update. */
  public static final String MESSAGE_SEAT_UPDATED_SUCCESSFULLY = "Seat updated successfully";

  /** Success message for seat deletion. */
  public static final String MESSAGE_SEAT_DELETED_SUCCESSFULLY = "Seat deleted successfully";

  // ==================== Error Messages ====================

  /** Error message for unexpected errors. */
  public static final String MESSAGE_UNEXPECTED_ERROR =
      "An unexpected error occurred. Please try again later.";

  /** Error message for validation failures. */
  public static final String MESSAGE_VALIDATION_FAILED = "Validation failed";

  /** Error message for failed save operations. */
  public static final String MESSAGE_FAILED_TO_SAVE_AIRPORT = "Failed to save airport";

  /** Error message for failed save operations. */
  public static final String MESSAGE_FAILED_TO_SAVE_FLIGHT = "Failed to save flight";

  /** Error message for failed save operations. */
  public static final String MESSAGE_FAILED_TO_SAVE_SCHEDULE = "Failed to save schedule";

  /** Error message for failed save operations. */
  public static final String MESSAGE_FAILED_TO_SAVE_SEAT = "Failed to save seat";

  // ==================== Entity Names ====================

  /** Entity name for Airport. */
  public static final String ENTITY_AIRPORT = "Airport";

  /** Entity name for Flight. */
  public static final String ENTITY_FLIGHT = "Flight";

  /** Entity name for Schedule. */
  public static final String ENTITY_SCHEDULE = "Schedule";

  /** Entity name for Seat. */
  public static final String ENTITY_SEAT = "Seat";

  // ==================== Error Message Templates ====================

  /** Template for resource not found error. */
  public static final String TEMPLATE_RESOURCE_NOT_FOUND = "%s with identifier '%s' not found";

  /** Template for resource already exists error. */
  public static final String TEMPLATE_RESOURCE_ALREADY_EXISTS =
      "%s with identifier '%s' already exists";

  /** Template for airport already exists error. */
  public static final String TEMPLATE_AIRPORT_ALREADY_EXISTS =
      "Airport with identifier '%s' already exists";

  /** Template for flight already exists error. */
  public static final String TEMPLATE_FLIGHT_ALREADY_EXISTS =
      "Flight with identifier '%s' already exists";

  // ==================== Search Processor Types ====================

  /** Search processor type for MySQL. */
  public static final String SEARCH_PROCESSOR_MYSQL = "MYSQL";

  /** Search processor type for Elasticsearch. */
  public static final String SEARCH_PROCESSOR_ELASTICSEARCH = "ELASTICSEARCH";

  // ==================== API Paths ====================

  /** Base path for admin APIs. */
  public static final String API_PATH_ADMIN = "/api/admin";

  /** Base path for search APIs. */
  public static final String API_PATH_SEARCH = "/api/search";

  // ==================== Search Configuration ====================

  /** Default search processor source. */
  public static final String DEFAULT_SEARCH_PROCESSOR_SOURCE = SEARCH_PROCESSOR_MYSQL;
}
