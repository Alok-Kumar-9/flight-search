package com.demo.flight.exception;

import com.demo.flight.constants.Constants;

/**
 * Base exception class for all flight system exceptions.
 *
 * @author Flight System
 * @version 1.0
 */
public class FlightSystemException extends RuntimeException {

  private final String errorCode;

  public FlightSystemException(String message) {
    super(message);
    this.errorCode = Constants.ERROR_CODE_FLIGHT_SYSTEM_ERROR;
  }

  public FlightSystemException(String message, String errorCode) {
    super(message);
    this.errorCode = errorCode;
  }

  public FlightSystemException(String message, Throwable cause) {
    super(message, cause);
    this.errorCode = Constants.ERROR_CODE_FLIGHT_SYSTEM_ERROR;
  }

  public FlightSystemException(String message, String errorCode, Throwable cause) {
    super(message, cause);
    this.errorCode = errorCode;
  }

  public String getErrorCode() {
    return errorCode;
  }
}
