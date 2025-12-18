package com.demo.flight.service.search;

import com.demo.flight.domain.request.SearchRequest;
import com.demo.flight.domain.response.FlightSearchResponse;
import jakarta.annotation.PostConstruct;

/**
 * Abstract base class for search processors.
 *
 * <p>Defines the contract for different search implementations (MySQL, Elasticsearch, etc.). Each
 * search processor implements the search logic for a specific data source.
 *
 * @author Flight System
 * @version 1.0
 */
public abstract class SearchProcessor {

  private final SearchProcessorFactory searchProcessorFactory;

  protected SearchProcessor(SearchProcessorFactory searchProcessorFactory) {
    this.searchProcessorFactory = searchProcessorFactory;
  }

  @PostConstruct
  public void init() {
    searchProcessorFactory.register(this);
  }

  /**
   * Search for flights using this processor's implementation.
   *
   * @param request Search request with criteria
   * @return Flight search response with sorted options
   */
  public abstract FlightSearchResponse search(SearchRequest request);

  /**
   * Get the source type for this processor (e.g., "MYSQL", "ELASTICSEARCH").
   *
   * @return Source type identifier
   */
  public abstract String getSourceType();
}
