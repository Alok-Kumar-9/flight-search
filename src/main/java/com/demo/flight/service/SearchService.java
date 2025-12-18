package com.demo.flight.service;

import com.demo.flight.domain.request.SearchRequest;
import com.demo.flight.domain.response.FlightSearchResponse;

/**
 * Service interface for flight search operations.
 *
 * <p>Defines contract for searching flights with support for direct and multi-hop flights. Uses
 * factory pattern to delegate to appropriate search processor.
 *
 * @author Flight System
 * @version 1.0
 */
public interface SearchService {

  /**
   * Search for flights based on search criteria.
   *
   * <p>Searches for flights from source to destination on the given date. Supports direct flights
   * and multi-hop flights (up to 3 hops). Results are sorted by total price (cheapest first).
   *
   * @param request Search request with source, destination, date, seats, and filters
   * @return Flight search response with sorted flight options
   */
  FlightSearchResponse searchFlights(SearchRequest request);
}
