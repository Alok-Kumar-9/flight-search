package com.demo.flight.utils;

import com.demo.flight.exception.ValidationException;

/**
 * Common utility methods used across the application.
 *
 * @author Flight System
 * @version 1.0
 */
public final class CommonUtils {

  /** Private constructor to prevent instantiation of utility class. */
  private CommonUtils() {
    throw new UnsupportedOperationException("Utility class cannot be instantiated");
  }

  /**
   * Validate that an ID is not null and is positive.
   *
   * @param id The ID to validate
   * @param entityName The name of the entity for error messages
   * @throws ValidationException if ID is null or not positive
   */
  public static void validateId(Long id, String entityName) {
    if (id == null) {
      throw new ValidationException(String.format("%s ID cannot be null", entityName));
    }
    if (id <= 0) {
      throw new ValidationException(
          String.format("%s ID must be a positive number, but got: %d", entityName, id));
    }
  }
}
