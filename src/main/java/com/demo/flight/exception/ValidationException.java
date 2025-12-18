package com.demo.flight.exception;

import com.demo.flight.constants.Constants;

/**
 * Exception thrown when validation fails.
 *
 * @author Flight System
 * @version 1.0
 */
public class ValidationException extends FlightSystemException {

  public ValidationException(String message) {
    super(message, Constants.ERROR_CODE_VALIDATION_ERROR);
  }

  public ValidationException(String message, Throwable cause) {
    super(message, Constants.ERROR_CODE_VALIDATION_ERROR, cause);
  }
}
