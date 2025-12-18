package com.demo.flight.controller;

import com.demo.flight.domain.request.SearchRequest;
import com.demo.flight.domain.response.ApiResponse;
import com.demo.flight.domain.response.FlightSearchResponse;
import com.demo.flight.service.SearchService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Search Controller for flight search operations.
 *
 * <p>Provides flight search functionality with support for direct and multi-hop flights. Results
 * are sorted by price (cheapest first).
 *
 * @author Flight System
 * @version 1.0
 */
@RestController
@RequestMapping("/api/search")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Search", description = "Flight search APIs for users")
public class SearchController {

  private final SearchService searchService;

  /**
   * Search for flights.
   *
   * <p>Searches for flights from source to destination on the given date. Supports direct flights
   * and multi-hop flights (up to 3 hops). Results are sorted by total price (cheapest first).
   *
   * @param request Search request with source, destination, date, seats, and filters
   * @return Flight search response with sorted flight options
   */
  @PostMapping("/flights")
  @Operation(
      summary = "Search flights",
      description =
          "Search for flights from source to destination. "
              + "Supports direct flights and multi-hop flights (up to 3 hops). "
              + "Results are sorted by price (cheapest first).")
  public ResponseEntity<ApiResponse<FlightSearchResponse>> searchFlights(
      @Valid @RequestBody SearchRequest request) {
    log.info("Flight search request: {}", request);
    FlightSearchResponse response = searchService.searchFlights(request);
    return ResponseEntity.ok(
        ApiResponse.success(
            response, String.format("Found %d flight options", response.getTotalOptions())));
  }
}
