package com.demo.flight.exception;

import com.demo.flight.constants.Constants;

/**
 * Exception thrown when a requested resource is not found.
 *
 * @author Flight System
 * @version 1.0
 */
public class ResourceNotFoundException extends FlightSystemException {

  public ResourceNotFoundException(String message) {
    super(message, Constants.ERROR_CODE_RESOURCE_NOT_FOUND);
  }

  public ResourceNotFoundException(String resourceType, String identifier) {
    super(
        String.format(Constants.TEMPLATE_RESOURCE_NOT_FOUND, resourceType, identifier),
        Constants.ERROR_CODE_RESOURCE_NOT_FOUND);
  }
}
