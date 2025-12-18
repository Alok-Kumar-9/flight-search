package com.demo.flight.service.search;

import com.demo.flight.constants.Constants;
import com.demo.flight.domain.request.SearchRequest;
import com.demo.flight.domain.response.FlightOption;
import com.demo.flight.domain.response.FlightSearchResponse;
import com.demo.flight.domain.response.FlightSegment;
import com.demo.flight.entity.Airport;
import com.demo.flight.entity.Schedule;
import com.demo.flight.repository.AirportRepository;
import com.demo.flight.repository.ScheduleRepository;
import com.demo.flight.repository.SeatRepository;
import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * MySQL-based search processor implementation.
 *
 * <p>Implements flight search using MySQL database with runtime joins. Supports direct flights and
 * multi-hop flights (up to 3 hops). Uses iterative approach to find connecting flights.
 *
 * @author Flight System
 * @version 1.0
 */
@Component
@Slf4j
public class MySqlSearchProcessor extends SearchProcessor {

  private final ScheduleRepository scheduleRepository;
  private final AirportRepository airportRepository;
  private final SeatRepository seatRepository;

  @Value("${flight.search.hops.max:3}")
  private int maxHops;

  @Value("${flight.search.connection.min:60}")
  private int minimumConnectionTimeMinutes;

  @Value("${flight.search.connection.max:480}")
  private int maximumConnectionTimeMinutes;

  @Autowired
  public MySqlSearchProcessor(
      SearchProcessorFactory searchProcessorFactory,
      ScheduleRepository scheduleRepository,
      AirportRepository airportRepository,
      SeatRepository seatRepository) {
    super(searchProcessorFactory);
    this.scheduleRepository = scheduleRepository;
    this.airportRepository = airportRepository;
    this.seatRepository = seatRepository;
  }

  @Override
  public FlightSearchResponse search(SearchRequest request) {
    log.info(
        "Searching flights from {} to {} on {} with {} seats",
        request.getSource(),
        request.getDestination(),
        request.getDepartureDate(),
        request.getNumberOfSeats());

    // Validate airports
    Airport sourceAirport =
        airportRepository
            .findByIdentifier(request.getSource())
            .orElseThrow(
                () ->
                    new com.demo.flight.exception.ResourceNotFoundException(
                        Constants.ENTITY_AIRPORT, request.getSource()));
    Airport destAirport =
        airportRepository
            .findByIdentifier(request.getDestination())
            .orElseThrow(
                () ->
                    new com.demo.flight.exception.ResourceNotFoundException(
                        Constants.ENTITY_AIRPORT, request.getDestination()));

    // Calculate date range (start and end of day)
    LocalDateTime startOfDay = request.getDepartureDate().atStartOfDay();
    LocalDateTime endOfDay = request.getDepartureDate().atTime(LocalTime.MAX);

    List<FlightOption> allOptions = new ArrayList<>();

    // Search for direct flights
    List<Schedule> directFlights =
        scheduleRepository.findByRouteAndDateRange(
            sourceAirport.getId(), destAirport.getId(), startOfDay, endOfDay);

    for (Schedule schedule : directFlights) {
      if (hasAvailableSeats(schedule.getId(), request.getNumberOfSeats())) {
        allOptions.add(createFlightOption(List.of(schedule)));
      }
    }

    // If directOnly is false or not specified, search for multi-hop flights
    if (request.getDirectOnly() == null || !request.getDirectOnly()) {
      // Search for n-hop flights (1 connection)
      for (int i = 1; i <= maxHops; i++) {
        allOptions.addAll(
            findMultiHopFlights(
                sourceAirport.getId(),
                destAirport.getId(),
                startOfDay,
                endOfDay,
                request.getNumberOfSeats(),
                i));
      }
    }

    return FlightSearchResponse.builder()
        .flights(allOptions)
        .totalOptions(allOptions.size())
        .build();
  }

  public List<FlightOption> findMultiHopFlights(
      Long sourceId,
      Long destId,
      LocalDateTime startOfDay,
      LocalDateTime endOfDay,
      Integer numberOfSeats,
      int numberOfHops) {

    List<FlightOption> options = new ArrayList<>();

    // Logic Translation:
    // 1 hop = 2 segments (Source -> Int -> Dest)
    // 2 hops = 3 segments (Source -> Int1 -> Int2 -> Dest)
    int targetSegmentCount = numberOfHops + 1;

    // Start the recursive search
    searchFlightsRecursive(
        sourceId,
        destId,
        startOfDay,
        endOfDay,
        targetSegmentCount,
        new ArrayList<>(),
        options,
        numberOfSeats);

    return options;
  }

  private void searchFlightsRecursive(
      Long currentSourceId,
      Long finalDestId,
      LocalDateTime minDepTime,
      LocalDateTime maxDepTime,
      int segmentsRemaining,
      List<Schedule> currentPath,
      List<FlightOption> results,
      Integer numberOfSeats) {

    // 1. Fetch potential flights for the current leg
    // Note: Assuming findBySourceAndDepartureTimeRange covers both date/time logic.
    // If the repo methods are strictly different, you can wrap them in a helper method.
    List<Schedule> availableFlights =
        scheduleRepository.findBySourceAndDepartureTimeRange(
            currentSourceId, minDepTime, maxDepTime);

    for (Schedule flight : availableFlights) {

      // 2. Base Case: Is this the last segment we need to fill?
      if (segmentsRemaining == 1) {
        // Check if this flight lands at the final destination
        if (flight.getDestinationAirport().getId().equals(finalDestId)) {

          // Construct the full potential path
          List<Schedule> fullPath = new ArrayList<>(currentPath);
          fullPath.add(flight);

          // Perform final seat validation (as per original logic)
          if (hasAvailableSeatsForAll(fullPath, numberOfSeats)) {
            results.add(createFlightOption(fullPath));
          }
        }
      }
      // 3. Recursive Step: We need more segments
      else {
        // Optimization: Don't land at the final destination prematurely
        // if we are forced to take more hops (optional, depends on business rules).
        if (!flight.getDestinationAirport().getId().equals(finalDestId)) {

          // Prepare next hop constraints
          Long nextSourceId = flight.getDestinationAirport().getId();
          LocalDateTime arrivalTime = flight.getArrivalTime();

          LocalDateTime nextMinTime = arrivalTime.plusMinutes(minimumConnectionTimeMinutes);
          LocalDateTime nextMaxTime = arrivalTime.plusMinutes(maximumConnectionTimeMinutes);

          // Add current flight to path (Backtracking setup)
          currentPath.add(flight);

          // Recurse
          searchFlightsRecursive(
              nextSourceId,
              finalDestId,
              nextMinTime,
              nextMaxTime,
              segmentsRemaining - 1,
              currentPath,
              results,
              numberOfSeats);

          // Remove current flight from path (Backtracking cleanup)
          currentPath.remove(currentPath.size() - 1);
        }
      }
    }
  }

  /** Check if a schedule has enough available seats. */
  private boolean hasAvailableSeats(Long scheduleId, Integer requiredSeats) {
    Long availableCount = seatRepository.countAvailableSeatsByScheduleId(scheduleId);
    return availableCount >= requiredSeats;
  }

  /** Check if all schedules in a multi-hop journey have enough available seats. */
  private boolean hasAvailableSeatsForAll(List<Schedule> schedules, Integer requiredSeats) {
    List<Long> scheduleIds = schedules.stream().map(Schedule::getId).toList();

    // Check each schedule individually
    for (Long scheduleId : scheduleIds) {
      if (!hasAvailableSeats(scheduleId, requiredSeats)) {
        return false;
      }
    }
    return true;
  }

  /** Create a FlightOption from a list of schedules. */
  private FlightOption createFlightOption(List<Schedule> schedules) {

    BigDecimal totalPrice =
        schedules.stream().map(Schedule::getBasePrice).reduce(BigDecimal.ZERO, BigDecimal::add);

    LocalDateTime firstDeparture = schedules.get(0).getDepartureTime();
    LocalDateTime lastArrival = schedules.get(schedules.size() - 1).getArrivalTime();
    long totalDurationMinutes = Duration.between(firstDeparture, lastArrival).toMinutes();

    List<FlightSegment> segments =
        schedules.stream()
            .map(
                schedule -> {
                  long segmentDuration =
                      Duration.between(schedule.getDepartureTime(), schedule.getArrivalTime())
                          .toMinutes();
                  Long availableSeats =
                      seatRepository.countAvailableSeatsByScheduleId(schedule.getId());

                  return FlightSegment.builder()
                      .flightId(schedule.getFlight().getIdentifier())
                      .airline(schedule.getFlight().getAirlineCompany())
                      .source(schedule.getSourceAirport().getIdentifier())
                      .destination(schedule.getDestinationAirport().getIdentifier())
                      .departureTime(schedule.getDepartureTime())
                      .arrivalTime(schedule.getArrivalTime())
                      .durationMinutes(segmentDuration)
                      .price(schedule.getBasePrice())
                      .availableSeats(availableSeats.intValue())
                      .build();
                })
            .collect(Collectors.toList());

    return FlightOption.builder()
        .totalPrice(totalPrice)
        .totalDurationMinutes(totalDurationMinutes)
        .numberOfHops(schedules.size() - 1)
        .segments(segments)
        .currency(schedules.get(0).getCurrency())
        .build();
  }

  @Override
  public String getSourceType() {
    return Constants.SEARCH_PROCESSOR_MYSQL;
  }
}
