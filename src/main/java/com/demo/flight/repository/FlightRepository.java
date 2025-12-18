package com.demo.flight.repository;

import com.demo.flight.entity.Flight;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * Repository interface for Flight entity operations.
 *
 * <p>Provides CRUD operations and custom query methods for flight data access.
 *
 * @author Flight System
 * @version 1.0
 */
@Repository
public interface FlightRepository extends JpaRepository<Flight, Long> {

  /**
   * Find flight by identifier.
   *
   * @param identifier Flight identifier (e.g., "6E123")
   * @return Optional Flight entity
   */
  Optional<Flight> findByIdentifier(String identifier);

  /**
   * Find all active flights.
   *
   * @return List of active flights
   */
  List<Flight> findByIsActiveTrue();

  /**
   * Find flights by airline company.
   *
   * @param airlineCompany Airline company name
   * @return List of flights for the airline
   */
  List<Flight> findByAirlineCompany(String airlineCompany);

  /**
   * Find flights by identifier pattern (case-insensitive).
   *
   * @param identifierPattern Identifier pattern to search
   * @return List of matching flights
   */
  @Query("SELECT f FROM Flight f WHERE UPPER(f.identifier) LIKE UPPER(CONCAT('%', :pattern, '%'))")
  List<Flight> findByIdentifierContainingIgnoreCase(@Param("pattern") String identifierPattern);
}
