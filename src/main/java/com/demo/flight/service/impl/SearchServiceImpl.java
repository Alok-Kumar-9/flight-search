package com.demo.flight.service.impl;

import com.demo.flight.domain.request.SearchRequest;
import com.demo.flight.domain.response.FlightOption;
import com.demo.flight.domain.response.FlightSearchResponse;
import com.demo.flight.service.SearchService;
import com.demo.flight.service.search.SearchProcessor;
import com.demo.flight.service.search.SearchProcessorFactory;
import java.util.Comparator;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * Service implementation for flight search operations.
 *
 * <p>Delegates search operations to appropriate search processor using factory pattern.
 *
 * @author Flight System
 * @version 1.0
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class SearchServiceImpl implements SearchService {

  private final SearchProcessorFactory searchProcessorFactory;

  @Override
  public FlightSearchResponse searchFlights(SearchRequest request) {
    log.info("Searching flights with request: {}", request);

    // Get the configured search processor from factory
    // Business logic to choose processor can be efficiently added here along with fallback options
    SearchProcessor processor = searchProcessorFactory.getProcessor();

    log.info("Using search processor: {}", processor.getSourceType());

    // Delegate to the processor
    FlightSearchResponse response = processor.search(request);

    // Flight Sorting logic can be kept here
    List<FlightOption> allOptions = response.getFlights();
    allOptions.sort(Comparator.comparing(FlightOption::getTotalPrice));
    response.setFlights(allOptions);

    return response;
  }
}
