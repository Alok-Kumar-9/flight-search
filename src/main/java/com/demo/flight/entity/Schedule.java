package com.demo.flight.entity;

import com.demo.flight.enums.Currency;
import com.demo.flight.enums.ScheduleFrequency;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Schedule entity representing flight schedules with specific departure and arrival times.
 *
 * <p>This entity stores schedule information including flight, source/destination airports,
 * departure/arrival times, frequency, and base price. The table is partitioned by departure_time on
 * a daily basis for performance optimization.
 *
 * <p>Unique constraint ensures no duplicate schedules for the same flight, route, and time.
 *
 * @author Flight System
 * @version 1.0
 */
// This will be a partitioned table based on departure_time on a daily basis
@Entity
@Table(
    name = "schedules",
    indexes = {
      @Index(name = "idx_schedule_departure", columnList = "departure_time"),
      @Index(name = "idx_schedule_arrival", columnList = "arrival_time"),
      @Index(
          name = "idx_schedule_source_dest",
          columnList = "source_airport_id,destination_airport_id"),
      @Index(name = "idx_schedule_flight", columnList = "flight_id"),
      @Index(
          name = "idx_schedule_departure_date",
          columnList = "departure_time,source_airport_id,destination_airport_id")
    },
    uniqueConstraints = {
      @UniqueConstraint(
          name = "uk_schedule_flight_route_time",
          columnNames = {
            "flight_id",
            "source_airport_id",
            "destination_airport_id",
            "departure_time",
            "arrival_time"
          })
    })
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Schedule {

  /** Unique identifier for the schedule record. */
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  /** Reference to the flight entity. Many schedules can belong to one flight. */
  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(
      name = "flight_id",
      nullable = false,
      foreignKey = @ForeignKey(name = "fk_schedule_flight"))
  private Flight flight;

  /** Source airport for this schedule. Many schedules can originate from one airport. */
  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(
      name = "source_airport_id",
      nullable = false,
      foreignKey = @ForeignKey(name = "fk_schedule_source"))
  private Airport sourceAirport;

  /** Destination airport for this schedule. Many schedules can arrive at one airport. */
  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(
      name = "destination_airport_id",
      nullable = false,
      foreignKey = @ForeignKey(name = "fk_schedule_dest"))
  private Airport destinationAirport;

  /** Scheduled departure date and time. Used for table partitioning on daily basis. */
  @Column(name = "departure_time", nullable = false)
  private LocalDateTime departureTime;

  /** Scheduled arrival date and time. */
  @Column(name = "arrival_time", nullable = false)
  private LocalDateTime arrivalTime;

  /**
   * Frequency of the schedule (DAILY, WEEKLY, MONTHLY, YEARLY). Used to generate future schedules.
   */
  @Column(name = "frequency", nullable = false, length = 20)
  @Enumerated(EnumType.STRING)
  private ScheduleFrequency frequency;

  /** Base price for this schedule in the base currency. */
  @Column(name = "base_price", nullable = false, precision = 10, scale = 2)
  private BigDecimal basePrice;

  /** Currency code (e.g., INR, USD). */
  @Column(name = "currency", nullable = false, length = 3)
  @Enumerated(EnumType.STRING)
  @Builder.Default
  private Currency currency = Currency.INR;

  /** Whether this schedule is active and available for booking. */
  @Column(name = "is_active", nullable = false)
  @Builder.Default
  private Boolean isActive = true;
}
