package com.demo.flight.enums;

/**
 * Generic status enumeration for use across the application.
 *
 * <p>Defines common status values that can be used in API responses, entity states, or any other
 * context where a status indicator is needed.
 *
 * @author Flight System
 * @version 1.0
 */
public enum Status {
  /** Indicates a successful operation or state. */
  SUCCESS,

  /** Indicates an error or failure state. */
  ERROR,

  /** Indicates a pending or in-progress state. */
  PENDING,

  /** Indicates a completed state. */
  COMPLETED,

  /** Indicates a cancelled state. */
  CANCELLED
}
