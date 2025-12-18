package com.demo.flight.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Flight entity representing a flight identifier and airline information.
 *
 * <p>This entity stores flight details including flight identifier, airline company, provider
 * information, and series. It serves as a master data entity that is referenced by schedules.
 *
 * @author Flight System
 * @version 1.0
 */
@Entity
@Table(
    name = "flights",
    indexes = {
      @Index(name = "idx_flight_identifier", columnList = "identifier", unique = true),
      @Index(name = "idx_flight_airline", columnList = "airline_company")
    })
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Flight {

  /** Unique identifier for the flight record. */
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  /** Flight identifier (e.g., "6E123", "AI456"). Must be unique across all flights. */
  @Column(name = "identifier", nullable = false, unique = true, length = 20)
  private String identifier;

  /** Airline company name (e.g., "IndiGo", "Air India"). */
  @Column(name = "airline_company", nullable = false, length = 100)
  private String airlineCompany;

  /** Provider or booking platform (e.g., "Direct", "MakeMyTrip", "Goibibo"). */
  @Column(name = "provider", length = 100)
  private String provider;

  /** Flight series or type (e.g., "Domestic", "International"). */
  @Column(name = "series", length = 50)
  private String series;

  /** Aircraft type or model. */
  @Column(name = "aircraft_type", length = 50)
  private String aircraftType;

  /** Whether the flight is active and operational. */
  @Column(name = "is_active", nullable = false)
  @Builder.Default
  private Boolean isActive = true;
}
