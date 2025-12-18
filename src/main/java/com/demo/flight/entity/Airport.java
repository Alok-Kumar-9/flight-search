package com.demo.flight.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Airport entity representing airport information in the system.
 *
 * <p>This entity stores airport details including identifier, name, location coordinates, and other
 * relevant information for flight scheduling and search operations.
 *
 * @author Flight System
 * @version 1.0
 */
@Entity
@Table(
    name = "airports",
    indexes = {
      @Index(name = "idx_airport_identifier", columnList = "identifier", unique = true),
      @Index(name = "idx_airport_name", columnList = "name")
    })
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Airport {

  /** Unique identifier for the airport. */
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  /** Airport IATA/ICAO code (e.g., "PAT", "BOM", "BLR"). Must be unique across all airports. */
  @Column(name = "identifier", nullable = false, unique = true, length = 10)
  private String identifier;

  /** Full name of the airport. */
  @Column(name = "name", nullable = false, length = 200)
  private String name;

  /** City where the airport is located. */
  @Column(name = "city", nullable = false, length = 100)
  private String city;

  /** Country where the airport is located. */
  @Column(name = "country", nullable = false, length = 100)
  private String country;

  /** Latitude coordinate of the airport location. */
  @Column(name = "latitude", precision = 10, scale = 7)
  private BigDecimal latitude;

  /** Longitude coordinate of the airport location. */
  @Column(name = "longitude", precision = 10, scale = 7)
  private BigDecimal longitude;

  /** Timezone of the airport (e.g., "Asia/Kolkata"). */
  @Column(name = "timezone", length = 50)
  private String timezone;

  /** Whether the airport is active and operational. */
  @Column(name = "is_active", nullable = false)
  @Builder.Default
  private Boolean isActive = true;
}
