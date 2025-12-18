package com.demo.flight.domain.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Individual flight segment in a multi-hop journey.
 *
 * <p>Represents a single flight segment with departure/arrival details, duration, price, and
 * available seats.
 *
 * @author Flight System
 * @version 1.0
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FlightSegment {
  /** Flight identifier. */
  private String flightId;

  /** Airline company name. */
  private String airline;

  /** Source airport identifier. */
  private String source;

  /** Destination airport identifier. */
  private String destination;

  /** Departure time. */
  private LocalDateTime departureTime;

  /** Arrival time. */
  private LocalDateTime arrivalTime;

  /** Duration in minutes. */
  private Long durationMinutes;

  /** Price for this segment. */
  private BigDecimal price;

  /** Number of available seats. */
  private Integer availableSeats;
}
