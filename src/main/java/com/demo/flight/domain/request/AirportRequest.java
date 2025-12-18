package com.demo.flight.domain.request;

import jakarta.validation.constraints.NotBlank;
import java.math.BigDecimal;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request DTO for creating or updating an airport.
 *
 * @author Flight System
 * @version 1.0
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AirportRequest {

  @NotBlank(message = "Airport identifier is required")
  private String identifier;

  @NotBlank(message = "Airport name is required")
  private String name;

  @NotBlank(message = "City is required")
  private String city;

  @NotBlank(message = "Country is required")
  private String country;

  private BigDecimal latitude;
  private BigDecimal longitude;
  private String timezone;
  private Boolean isActive;
}
