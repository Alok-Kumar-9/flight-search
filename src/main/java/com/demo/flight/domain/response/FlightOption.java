package com.demo.flight.domain.response;

import com.demo.flight.enums.Currency;
import java.math.BigDecimal;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Individual flight option with details.
 *
 * <p>Represents a complete flight option (direct or multi-hop) with total price, duration, and
 * segment details.
 *
 * @author Flight System
 * @version 1.0
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FlightOption {
  /** Total price for all segments. */
  private BigDecimal totalPrice;

  /** Total duration in minutes. */
  private Long totalDurationMinutes;

  /** Number of hops (0 for direct, 1-3 for connecting flights). */
  private Integer numberOfHops;

  /** List of flight segments. */
  private List<FlightSegment> segments;

  /** Currency code. */
  private Currency currency;
}
