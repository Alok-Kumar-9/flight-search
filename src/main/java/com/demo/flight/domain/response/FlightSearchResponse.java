package com.demo.flight.domain.response;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Response DTO for flight search results.
 *
 * <p>Contains flight options sorted by price, including direct and multi-hop flights.
 *
 * @author Flight System
 * @version 1.0
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FlightSearchResponse {

  /** List of flight options sorted by total price (cheapest first). */
  private List<FlightOption> flights;

  /** Total number of options found. */
  private Integer totalOptions;
}
