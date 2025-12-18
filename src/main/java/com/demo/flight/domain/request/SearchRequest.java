package com.demo.flight.domain.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request DTO for flight search operations.
 *
 * @author Flight System
 * @version 1.0
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SearchRequest {

  @NotBlank(message = "Source airport identifier is required")
  private String source;

  @NotBlank(message = "Destination airport identifier is required")
  private String destination;

  @NotNull(message = "Departure date is required")
  private LocalDate departureDate;

  @NotNull(message = "Number of seats is required")
  @Min(value = 1, message = "Number of seats must be at least 1")
  private Integer numberOfSeats;

  /**
   * Optional filter to show only direct flights. If true, only direct flights (no hops) will be
   * returned.
   */
  private Boolean directOnly;
}
