package com.demo.flight.service.impl;

import static com.demo.flight.utils.CommonUtils.validateId;

import com.demo.flight.constants.Constants;
import com.demo.flight.domain.request.ScheduleRequest;
import com.demo.flight.domain.request.ScheduleSegment;
import com.demo.flight.entity.Airport;
import com.demo.flight.entity.Flight;
import com.demo.flight.entity.Schedule;
import com.demo.flight.enums.Currency;
import com.demo.flight.enums.ScheduleFrequency;
import com.demo.flight.exception.ResourceNotFoundException;
import com.demo.flight.exception.ValidationException;
import com.demo.flight.repository.AirportRepository;
import com.demo.flight.repository.FlightRepository;
import com.demo.flight.repository.ScheduleRepository;
import com.demo.flight.service.ScheduleService;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service implementation for Schedule entity operations.
 *
 * <p>Handles schedule creation with automatic generation of schedules for 6 months ahead.
 * Implements cron job logic to generate future schedules.
 *
 * @author Flight System
 * @version 1.0
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class ScheduleServiceImpl implements ScheduleService {

  private final ScheduleRepository scheduleRepository;
  private final FlightRepository flightRepository;
  private final AirportRepository airportRepository;

  @Value("${flight.schedule.months-ahead:6}")
  private int monthsAhead;

  private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm");

  @Override
  public List<Schedule> createSchedules(ScheduleRequest request) {
    log.info(
        "Creating schedules for flight: {} with {} segments",
        request.getFlightId(),
        request.getSchedules().size());

    Flight flight =
        flightRepository
            .findByIdentifier(request.getFlightId())
            .orElseThrow(
                () ->
                    new ResourceNotFoundException(Constants.ENTITY_FLIGHT, request.getFlightId()));

    ScheduleFrequency frequency = request.getFrequency();
    LocalDate today = LocalDate.now();

    // monthsAhead can be put as a configurable parameter
    LocalDate endDate = today.plusMonths(monthsAhead);

    List<Schedule> schedulesToBeCreated = new ArrayList<>();

    // Process each schedule segment
    for (ScheduleSegment segment : request.getSchedules()) {
      Airport source =
          airportRepository
              .findByIdentifier(segment.getSource())
              .orElseThrow(
                  () ->
                      new ResourceNotFoundException(Constants.ENTITY_AIRPORT, segment.getSource()));
      Airport destination =
          airportRepository
              .findByIdentifier(segment.getDestination())
              .orElseThrow(
                  () ->
                      new ResourceNotFoundException(
                          Constants.ENTITY_AIRPORT, segment.getDestination()));

      LocalTime depTime = parseTime(segment.getDepartureTime());
      LocalTime arrTime = parseTime(segment.getArrivalTime());

      // Generate schedules for the next 6 months based on frequency
      LocalDate currentDate = today;
      while (!currentDate.isAfter(endDate)) {
        LocalDateTime departureDateTime = LocalDateTime.of(currentDate, depTime);
        LocalDateTime arrivalDateTime = calculateArrivalTime(currentDate, depTime, arrTime);

        // Check if schedule already exists
        if (scheduleRepository
            .findDuplicateSchedule(
                flight.getId(),
                source.getId(),
                destination.getId(),
                departureDateTime,
                arrivalDateTime)
            .isEmpty()) {

          Schedule schedule =
              Schedule.builder()
                  .flight(flight)
                  .sourceAirport(source)
                  .destinationAirport(destination)
                  .departureTime(departureDateTime)
                  .arrivalTime(arrivalDateTime)
                  .frequency(frequency)
                  .basePrice(segment.getBasePrice())
                  .currency(Currency.INR)
                  .isActive(true)
                  .build();

          schedulesToBeCreated.add(schedule);
        }

        // Move to next occurrence based on frequency
        currentDate = getNextDate(currentDate, frequency);
      }
    }

    // Using Batch save for efficiency
    List<Schedule> createdSchedules = scheduleRepository.saveAll(schedulesToBeCreated);

    log.info("Created {} schedules for flight: {}", createdSchedules.size(), request.getFlightId());
    return createdSchedules;
  }

  @Override
  @Transactional(readOnly = true)
  public Schedule getScheduleById(Long id) {
    validateId(id, Constants.ENTITY_SCHEDULE);
    return scheduleRepository
        .findById(id)
        .orElseThrow(
            () -> new ResourceNotFoundException(Constants.ENTITY_SCHEDULE, String.valueOf(id)));
  }

  @Override
  @Transactional(readOnly = true)
  public List<Schedule> getAllSchedules() {
    return scheduleRepository.findAll();
  }

  @Override
  public Schedule updateSchedule(Long id, ScheduleSegment request) {
    log.info("Updating schedule with id: {}", id);
    validateId(id, Constants.ENTITY_SCHEDULE);

    Schedule schedule = getScheduleById(id);
    Airport source =
        airportRepository
            .findByIdentifier(request.getSource())
            .orElseThrow(
                () -> new ResourceNotFoundException(Constants.ENTITY_AIRPORT, request.getSource()));
    Airport destination =
        airportRepository
            .findByIdentifier(request.getDestination())
            .orElseThrow(
                () ->
                    new ResourceNotFoundException(
                        Constants.ENTITY_AIRPORT, request.getDestination()));

    LocalTime depTime = parseTime(request.getDepartureTime());
    LocalTime arrTime = parseTime(request.getArrivalTime());
    LocalDate scheduleDate = schedule.getDepartureTime().toLocalDate();

    schedule.setSourceAirport(source);
    schedule.setDestinationAirport(destination);
    schedule.setDepartureTime(LocalDateTime.of(scheduleDate, depTime));
    schedule.setArrivalTime(calculateArrivalTime(scheduleDate, depTime, arrTime));
    schedule.setBasePrice(request.getBasePrice());

    return scheduleRepository.save(schedule);
  }

  @Override
  public void deleteSchedule(Long id) {
    log.info("Deleting schedule with id: {}", id);
    validateId(id, Constants.ENTITY_SCHEDULE);
    Schedule schedule = getScheduleById(id);
    schedule.setIsActive(false);
    scheduleRepository.save(schedule);
  }

  @Override
  public void generateFutureSchedules(LocalDateTime oneHourAgo, LocalDateTime now) {
    log.info(
        "Generating future schedules for schedules arrived between {} and {}", oneHourAgo, now);

    List<Schedule> completedSchedules =
        scheduleRepository.findSchedulesArrivedInLastHour(oneHourAgo, now);

    // Group by unique flight, source, destination, and frequency
    var groupedSchedules =
        completedSchedules.stream()
            .collect(
                Collectors.groupingBy(
                    s ->
                        s.getFlight().getId()
                            + "_"
                            + s.getSourceAirport().getId()
                            + "_"
                            + s.getDestinationAirport().getId()
                            + "_"
                            + s.getFrequency()));

    LocalDate today = LocalDate.now();
    LocalDate endDate = today.plusMonths(monthsAhead);

    for (var entry : groupedSchedules.entrySet()) {
      List<Schedule> schedules = entry.getValue();
      if (schedules.isEmpty()) continue;

      Schedule template = schedules.get(0);
      LocalTime depTime = template.getDepartureTime().toLocalTime();
      LocalTime arrTime = template.getArrivalTime().toLocalTime();

      // Generate schedule for today + 6 months
      LocalDate targetDate = endDate;
      LocalDateTime departureDateTime = LocalDateTime.of(targetDate, depTime);
      LocalDateTime arrivalDateTime = calculateArrivalTime(targetDate, depTime, arrTime);

      // Check if schedule already exists
      if (scheduleRepository
          .findDuplicateSchedule(
              template.getFlight().getId(),
              template.getSourceAirport().getId(),
              template.getDestinationAirport().getId(),
              departureDateTime,
              arrivalDateTime)
          .isEmpty()) {

        Schedule newSchedule =
            Schedule.builder()
                .flight(template.getFlight())
                .sourceAirport(template.getSourceAirport())
                .destinationAirport(template.getDestinationAirport())
                .departureTime(departureDateTime)
                .arrivalTime(arrivalDateTime)
                .frequency(template.getFrequency())
                .basePrice(template.getBasePrice())
                .currency(template.getCurrency())
                .isActive(true)
                .build();

        scheduleRepository.save(newSchedule);
        log.info(
            "Generated future schedule for flight {} from {} to {} on {}",
            template.getFlight().getIdentifier(),
            template.getSourceAirport().getIdentifier(),
            template.getDestinationAirport().getIdentifier(),
            targetDate);
      }
    }
  }

  /** Parse time string (e.g., "18:00" or "18:00 IST"). */
  private LocalTime parseTime(String timeStr) {
    try {
      // Remove timezone if present
      String timeOnly = timeStr.split(" ")[0];
      return LocalTime.parse(timeOnly, TIME_FORMATTER);
    } catch (DateTimeParseException e) {
      throw new ValidationException("Invalid time format: " + timeStr + ". Expected format: HH:mm");
    }
  }

  /** Calculate arrival time, handling next day if arrival is before departure. */
  private LocalDateTime calculateArrivalTime(LocalDate date, LocalTime depTime, LocalTime arrTime) {
    if (arrTime.isBefore(depTime) || arrTime.equals(depTime)) {
      // Arrival is next day
      return LocalDateTime.of(date.plusDays(1), arrTime);
    } else {
      return LocalDateTime.of(date, arrTime);
    }
  }

  /** Get next date based on frequency. */
  private LocalDate getNextDate(LocalDate currentDate, ScheduleFrequency frequency) {
    return switch (frequency) {
      case DAILY -> currentDate.plusDays(1);
      case WEEKLY -> currentDate.plusWeeks(1);
      case MONTHLY -> currentDate.plusMonths(1);
      case YEARLY -> currentDate.plusYears(1);
    };
  }
}
