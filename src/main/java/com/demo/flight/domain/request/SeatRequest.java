package com.demo.flight.domain.request;

import com.demo.flight.enums.SeatClass;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request DTO for creating or updating a seat.
 *
 * @author Flight System
 * @version 1.0
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SeatRequest {

  @NotNull(message = "Schedule ID is required")
  private Long scheduleId;

  @NotNull(message = "Seat class is required")
  private SeatClass seatClass;

  @NotBlank(message = "Seat identifier is required")
  private String seatIdentifier;

  private Boolean isReserved;
}
