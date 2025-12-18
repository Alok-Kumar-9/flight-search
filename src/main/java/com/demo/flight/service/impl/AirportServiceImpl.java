package com.demo.flight.service.impl;

import static com.demo.flight.utils.CommonUtils.validateId;

import com.demo.flight.constants.Constants;
import com.demo.flight.domain.request.AirportRequest;
import com.demo.flight.entity.Airport;
import com.demo.flight.exception.ResourceNotFoundException;
import com.demo.flight.exception.ValidationException;
import com.demo.flight.repository.AirportRepository;
import com.demo.flight.service.AirportService;
import java.util.List;
import java.util.Objects;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service implementation for Airport entity operations.
 *
 * @author Flight System
 * @version 1.0
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class AirportServiceImpl implements AirportService {

  private final AirportRepository airportRepository;

  @Override
  public Airport createAirport(AirportRequest request) {
    log.info("Creating airport with identifier: {}", request.getIdentifier());

    // Check if airport with same identifier already exists
    // As optimization, airports can be cached as their data changes infrequently
    if (airportRepository.findByIdentifier(request.getIdentifier()).isPresent()) {
      throw new ValidationException(
          String.format(Constants.TEMPLATE_AIRPORT_ALREADY_EXISTS, request.getIdentifier()));
    }

    Airport airport =
        Airport.builder()
            .identifier(request.getIdentifier().toUpperCase())
            .name(request.getName())
            .city(request.getCity())
            .country(request.getCountry())
            .latitude(request.getLatitude())
            .longitude(request.getLongitude())
            .timezone(request.getTimezone())
            .isActive(request.getIsActive() != null ? request.getIsActive() : true)
            .build();

    Airport savedAirport = airportRepository.save(airport);
    return Objects.requireNonNull(savedAirport, Constants.MESSAGE_FAILED_TO_SAVE_AIRPORT);
  }

  @Override
  @Transactional(readOnly = true)
  public Airport getAirportById(Long id) {
    validateId(id, Constants.ENTITY_AIRPORT);
    // As optimization, airports can be cached as their data changes infrequently
    return airportRepository
        .findById(id)
        .orElseThrow(
            () -> new ResourceNotFoundException(Constants.ENTITY_AIRPORT, String.valueOf(id)));
  }

  @Override
  @Transactional(readOnly = true)
  public Airport getAirportByIdentifier(String identifier) {
    // As optimization, airports can be cached as their data changes infrequently
    return airportRepository
        .findByIdentifier(identifier.toUpperCase())
        .orElseThrow(() -> new ResourceNotFoundException(Constants.ENTITY_AIRPORT, identifier));
  }

  @Override
  @Transactional(readOnly = true)
  public List<Airport> getAllAirports() {
    return airportRepository.findAll();
  }

  @Override
  @Transactional(readOnly = true)
  public List<Airport> getActiveAirports() {
    return airportRepository.findByIsActiveTrue();
  }

  @Override
  public Airport updateAirport(Long id, AirportRequest request) {
    log.info("Updating airport with id: {}", id);
    validateId(id, Constants.ENTITY_AIRPORT);

    Airport airport = getAirportById(id);

    // Check if identifier is being changed and if new identifier already exists
    if (!airport.getIdentifier().equals(request.getIdentifier().toUpperCase())) {
      if (airportRepository.findByIdentifier(request.getIdentifier().toUpperCase()).isPresent()) {
        throw new ValidationException(
            String.format(Constants.TEMPLATE_AIRPORT_ALREADY_EXISTS, request.getIdentifier()));
      }
    }

    airport.setIdentifier(request.getIdentifier().toUpperCase());
    airport.setName(request.getName());
    airport.setCity(request.getCity());
    airport.setCountry(request.getCountry());
    airport.setLatitude(request.getLatitude());
    airport.setLongitude(request.getLongitude());
    airport.setTimezone(request.getTimezone());
    if (request.getIsActive() != null) {
      airport.setIsActive(request.getIsActive());
    }

    Airport savedAirport = airportRepository.save(airport);
    return Objects.requireNonNull(savedAirport, Constants.MESSAGE_FAILED_TO_SAVE_AIRPORT);
  }

  @Override
  public void deleteAirport(Long id) {
    log.info("Deleting airport with id: {}", id);
    validateId(id, Constants.ENTITY_AIRPORT);
    Airport airport = getAirportById(id);
    airport.setIsActive(false);
    airportRepository.save(airport);
  }
}
