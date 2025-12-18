package com.demo.flight.domain.request;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request DTO for creating or updating a flight.
 *
 * @author Flight System
 * @version 1.0
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FlightRequest {

  @NotBlank(message = "Flight identifier is required")
  private String identifier;

  @NotBlank(message = "Airline company is required")
  private String airlineCompany;

  private String provider;
  private String series;
  private String aircraftType;
  private Boolean isActive;
}
