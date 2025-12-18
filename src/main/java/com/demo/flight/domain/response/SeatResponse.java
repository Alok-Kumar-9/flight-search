package com.demo.flight.domain.response;

import lombok.Data;

@Data
public class SeatResponse {
  private Long id;
  private String seatIdentifier;
  private String seatClass;
  private Boolean isReserved;
  private Long scheduleId;
}
