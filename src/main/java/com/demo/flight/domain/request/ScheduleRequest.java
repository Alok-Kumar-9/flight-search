package com.demo.flight.domain.request;

import com.demo.flight.enums.ScheduleFrequency;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request DTO for creating schedules.
 *
 * <p>Admin can create multiple schedule segments for a flight in a single request. Each segment
 * represents a route (source to destination) with specific times.
 *
 * @author Flight System
 * @version 1.0
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ScheduleRequest {

  @NotBlank(message = "Flight ID is required")
  private String flightId;

  @NotEmpty(message = "At least one schedule segment is required")
  @Valid
  private List<ScheduleSegment> schedules;

  @NotNull(message = "Frequency is required")
  private ScheduleFrequency frequency;
}
