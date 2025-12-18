package com.demo.flight.service.impl;

import static com.demo.flight.utils.CommonUtils.validateId;

import com.demo.flight.constants.Constants;
import com.demo.flight.domain.request.FlightRequest;
import com.demo.flight.entity.Flight;
import com.demo.flight.exception.ResourceNotFoundException;
import com.demo.flight.exception.ValidationException;
import com.demo.flight.repository.FlightRepository;
import com.demo.flight.service.FlightService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service implementation for Flight entity operations.
 *
 * @author Flight System
 * @version 1.0
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class FlightServiceImpl implements FlightService {

  private final FlightRepository flightRepository;

  @Override
  public Flight createFlight(FlightRequest request) {
    log.info("Creating flight with identifier: {}", request.getIdentifier());

    // Check if flight with same identifier already exists
    if (flightRepository.findByIdentifier(request.getIdentifier()).isPresent()) {
      throw new ValidationException(
          String.format(Constants.TEMPLATE_FLIGHT_ALREADY_EXISTS, request.getIdentifier()));
    }

    Flight flight =
        Flight.builder()
            .identifier(request.getIdentifier().toUpperCase())
            .airlineCompany(request.getAirlineCompany())
            .provider(request.getProvider())
            .series(request.getSeries())
            .aircraftType(request.getAircraftType())
            .isActive(request.getIsActive() != null ? request.getIsActive() : true)
            .build();

    return flightRepository.save(flight);
  }

  @Override
  @Transactional(readOnly = true)
  public Flight getFlightById(Long id) {
    validateId(id, Constants.ENTITY_FLIGHT);
    return flightRepository
        .findById(id)
        .orElseThrow(
            () -> new ResourceNotFoundException(Constants.ENTITY_FLIGHT, String.valueOf(id)));
  }

  @Override
  @Transactional(readOnly = true)
  public Flight getFlightByIdentifier(String identifier) {
    return flightRepository
        .findByIdentifier(identifier.toUpperCase())
        .orElseThrow(() -> new ResourceNotFoundException(Constants.ENTITY_FLIGHT, identifier));
  }

  @Override
  @Transactional(readOnly = true)
  public List<Flight> getAllFlights() {
    return flightRepository.findAll();
  }

  @Override
  @Transactional(readOnly = true)
  public List<Flight> getActiveFlights() {
    return flightRepository.findByIsActiveTrue();
  }

  @Override
  public Flight updateFlight(Long id, FlightRequest request) {
    log.info("Updating flight with id: {}", id);
    validateId(id, Constants.ENTITY_FLIGHT);

    Flight flight = getFlightById(id);

    // Check if identifier is being changed and if new identifier already exists
    if (!flight.getIdentifier().equals(request.getIdentifier().toUpperCase())) {
      if (flightRepository.findByIdentifier(request.getIdentifier().toUpperCase()).isPresent()) {
        throw new ValidationException(
            String.format(Constants.TEMPLATE_FLIGHT_ALREADY_EXISTS, request.getIdentifier()));
      }
    }

    flight.setIdentifier(request.getIdentifier().toUpperCase());
    flight.setAirlineCompany(request.getAirlineCompany());
    flight.setProvider(request.getProvider());
    flight.setSeries(request.getSeries());
    flight.setAircraftType(request.getAircraftType());
    if (request.getIsActive() != null) {
      flight.setIsActive(request.getIsActive());
    }

    return flightRepository.save(flight);
  }

  @Override
  public void deleteFlight(Long id) {
    log.info("Deleting flight with id: {}", id);
    validateId(id, Constants.ENTITY_FLIGHT);
    Flight flight = getFlightById(id);
    flight.setIsActive(false);
    flightRepository.save(flight);
  }
}
