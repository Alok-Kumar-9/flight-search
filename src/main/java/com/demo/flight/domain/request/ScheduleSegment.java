package com.demo.flight.domain.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Individual schedule segment representing a route.
 *
 * <p>Represents a single route segment (source to destination) with specific departure and arrival
 * times and base price.
 *
 * @author Flight System
 * @version 1.0
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ScheduleSegment {
  @NotBlank(message = "Source airport identifier is required")
  private String source;

  @NotBlank(message = "Destination airport identifier is required")
  private String destination;

  @NotBlank(message = "Departure time is required")
  private String departureTime; // Format: "18:00 IST" or "HH:mm"

  @NotBlank(message = "Arrival time is required")
  private String arrivalTime; // Format: "20:00 IST" or "HH:mm"

  @NotNull(message = "Base price is required")
  private BigDecimal basePrice;
}
