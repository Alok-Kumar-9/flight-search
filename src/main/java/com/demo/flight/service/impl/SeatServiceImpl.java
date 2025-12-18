package com.demo.flight.service.impl;

import static com.demo.flight.utils.CommonUtils.validateId;

import com.demo.flight.constants.Constants;
import com.demo.flight.domain.request.SeatRequest;
import com.demo.flight.domain.response.SeatResponse;
import com.demo.flight.entity.Schedule;
import com.demo.flight.entity.Seat;
import com.demo.flight.exception.ResourceNotFoundException;
import com.demo.flight.exception.ValidationException;
import com.demo.flight.repository.ScheduleRepository;
import com.demo.flight.repository.SeatRepository;
import com.demo.flight.service.SeatService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service implementation for Seat entity operations.
 *
 * @author Flight System
 * @version 1.0
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class SeatServiceImpl implements SeatService {

  private final SeatRepository seatRepository;
  private final ScheduleRepository scheduleRepository;

  @Override
  public SeatResponse createSeat(SeatRequest request) {
    log.info(
        "Creating seat: {} for schedule: {}", request.getSeatIdentifier(), request.getScheduleId());

    // Validate schedule exists
    Schedule schedule =
        scheduleRepository
            .findById(request.getScheduleId())
            .orElseThrow(
                () ->
                    new ResourceNotFoundException(
                        Constants.ENTITY_SCHEDULE, String.valueOf(request.getScheduleId())));

    // Check if seat with same identifier already exists for this schedule
    List<Seat> existingSeats = seatRepository.findByScheduleId(request.getScheduleId());
    boolean seatExists =
        existingSeats.stream()
            .anyMatch(
                seat -> seat.getSeatIdentifier().equalsIgnoreCase(request.getSeatIdentifier()));

    if (seatExists) {
      throw new ValidationException(
          String.format(
              "Seat with identifier '%s' already exists for schedule ID %d",
              request.getSeatIdentifier(), request.getScheduleId()));
    }

    Seat seat =
        Seat.builder()
            .schedule(schedule)
            .seatClass(request.getSeatClass())
            .seatIdentifier(request.getSeatIdentifier().toUpperCase())
            .isReserved(request.getIsReserved() != null ? request.getIsReserved() : false)
            .build();

    Seat savedSeat = seatRepository.save(seat);
    return createSeatResponse(savedSeat);
  }

  @Override
  @Transactional(readOnly = true)
  public SeatResponse getSeatById(Long id) {
    validateId(id, Constants.ENTITY_SEAT);
    Seat seat =
        seatRepository
            .findById(id)
            .orElseThrow(
                () -> new ResourceNotFoundException(Constants.ENTITY_SEAT, String.valueOf(id)));
    return createSeatResponse(seat);
  }

  @Override
  @Transactional(readOnly = true)
  public List<SeatResponse> getSeatsByScheduleId(Long scheduleId) {
    validateId(scheduleId, Constants.ENTITY_SCHEDULE);
    List<Seat> seats = seatRepository.findByScheduleId(scheduleId);
    return seats.stream().map(this::createSeatResponse).toList();
  }

  @Override
  @Transactional(readOnly = true)
  public List<SeatResponse> getAllSeats() {
    List<Seat> seats = seatRepository.findAll();
    return seats.stream().map(this::createSeatResponse).toList();
  }

  @Override
  public SeatResponse updateSeat(Long id, SeatRequest request) {
    log.info("Updating seat with id: {}", id);
    validateId(id, Constants.ENTITY_SEAT);

    Seat seat =
        seatRepository
            .findById(id)
            .orElseThrow(
                () -> new ResourceNotFoundException(Constants.ENTITY_SEAT, String.valueOf(id)));

    // If schedule is being changed, validate new schedule exists
    if (!seat.getSchedule().getId().equals(request.getScheduleId())) {
      Schedule schedule =
          scheduleRepository
              .findById(request.getScheduleId())
              .orElseThrow(
                  () ->
                      new ResourceNotFoundException(
                          Constants.ENTITY_SCHEDULE, String.valueOf(request.getScheduleId())));
      seat.setSchedule(schedule);
    }

    // Check if seat identifier is being changed and if new identifier already exists
    if (!seat.getSeatIdentifier().equalsIgnoreCase(request.getSeatIdentifier())) {
      List<Seat> existingSeats = seatRepository.findByScheduleId(request.getScheduleId());
      boolean seatExists =
          existingSeats.stream()
              .anyMatch(
                  s ->
                      s.getSeatIdentifier().equalsIgnoreCase(request.getSeatIdentifier())
                          && !s.getId().equals(id));
      if (seatExists) {
        throw new ValidationException(
            String.format(
                "Seat with identifier '%s' already exists for schedule ID %d",
                request.getSeatIdentifier(), request.getScheduleId()));
      }
    }

    seat.setSeatClass(request.getSeatClass());
    seat.setSeatIdentifier(request.getSeatIdentifier().toUpperCase());
    if (request.getIsReserved() != null) {
      seat.setIsReserved(request.getIsReserved());
    }

    Seat savedSeat = seatRepository.save(seat);
    return createSeatResponse(savedSeat);
  }

  @Override
  public void deleteSeat(Long id) {
    log.info("Deleting seat with id: {}", id);
    validateId(id, Constants.ENTITY_SEAT);
    Seat seat =
        seatRepository
            .findById(id)
            .orElseThrow(
                () -> new ResourceNotFoundException(Constants.ENTITY_SEAT, String.valueOf(id)));
    seatRepository.delete(seat);
  }

  private SeatResponse createSeatResponse(Seat seat) {
    SeatResponse response = new SeatResponse();
    response.setId(seat.getId());
    response.setSeatIdentifier(seat.getSeatIdentifier());
    response.setSeatClass(seat.getSeatClass().name());
    response.setIsReserved(seat.getIsReserved());
    response.setScheduleId(seat.getSchedule().getId());

    return response;
  }
}
