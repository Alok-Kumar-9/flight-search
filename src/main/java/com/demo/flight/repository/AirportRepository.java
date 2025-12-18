package com.demo.flight.repository;

import com.demo.flight.entity.Airport;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * Repository interface for Airport entity operations.
 *
 * <p>Provides CRUD operations and custom query methods for airport data access.
 *
 * @author Flight System
 * @version 1.0
 */
@Repository
public interface AirportRepository extends JpaRepository<Airport, Long> {

  /**
   * Find airport by identifier (IATA/ICAO code).
   *
   * @param identifier Airport identifier code
   * @return Optional Airport entity
   */
  Optional<Airport> findByIdentifier(String identifier);

  /**
   * Find all active airports.
   *
   * @return List of active airports
   */
  List<Airport> findByIsActiveTrue();

  /**
   * Find airports by city name.
   *
   * @param city City name
   * @return List of airports in the city
   */
  List<Airport> findByCity(String city);

  /**
   * Find airports by identifier pattern (case-insensitive).
   *
   * @param identifierPattern Identifier pattern to search
   * @return List of matching airports
   */
  @Query("SELECT a FROM Airport a WHERE UPPER(a.identifier) LIKE UPPER(CONCAT('%', :pattern, '%'))")
  List<Airport> findByIdentifierContainingIgnoreCase(@Param("pattern") String identifierPattern);
}
