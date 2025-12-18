package com.demo.flight.entity;

import com.demo.flight.enums.SeatClass;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Seat entity representing individual seats in a flight schedule.
 *
 * <p>This entity stores seat information including schedule reference, seat class, seat identifier,
 * and reservation status. Multiple seats belong to one schedule.
 *
 * @author Flight System
 * @version 1.0
 */
@Entity
@Table(
    name = "seats",
    indexes = {
      @Index(name = "idx_seat_schedule", columnList = "schedule_id"),
      @Index(name = "idx_seat_class", columnList = "seat_class"),
      @Index(name = "idx_seat_reserved", columnList = "is_reserved"),
      @Index(name = "idx_seat_schedule_class", columnList = "schedule_id,seat_class,is_reserved")
    },
    uniqueConstraints = {
      @UniqueConstraint(
          name = "uk_seat_schedule_identifier",
          columnNames = {"schedule_id", "seat_identifier"})
    })
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Seat {

  /** Unique identifier for the seat record. */
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  /** Reference to the schedule entity. Many seats belong to one schedule. */
  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(
      name = "schedule_id",
      nullable = false,
      foreignKey = @ForeignKey(name = "fk_seat_schedule"))
  private Schedule schedule;

  /** Seat class (e.g., "ECONOMY", "BUSINESS", "FIRST"). */
  @Column(name = "seat_class", nullable = false, length = 20)
  @Enumerated(EnumType.STRING)
  private SeatClass seatClass;

  /** Seat identifier (e.g., "1A", "12B", "25C"). Must be unique within a schedule. */
  @Column(name = "seat_identifier", nullable = false, length = 10)
  private String seatIdentifier;

  /** Whether the seat is currently reserved/booked. */
  @Column(name = "is_reserved", nullable = false)
  @Builder.Default
  private Boolean isReserved = false;
}
