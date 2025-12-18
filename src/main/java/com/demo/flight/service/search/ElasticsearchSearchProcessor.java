package com.demo.flight.service.search;

import com.demo.flight.constants.Constants;
import com.demo.flight.domain.request.SearchRequest;
import com.demo.flight.domain.response.FlightSearchResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * Elasticsearch-based search processor implementation (stub).
 *
 * <p>This is a placeholder implementation for future Elasticsearch integration. Currently not
 * implemented as per requirements - only MySQL processor is needed.
 *
 * @author Flight System
 * @version 1.0
 */
@Component
@Slf4j
public class ElasticsearchSearchProcessor extends SearchProcessor {

  @Autowired
  public ElasticsearchSearchProcessor(SearchProcessorFactory searchProcessorFactory) {
    super(searchProcessorFactory);
  }

  @Override
  public FlightSearchResponse search(SearchRequest request) {
    // TODO: Implement Elasticsearch-based search
    // This would use Elasticsearch queries for faster full-text search
    // and complex filtering capabilities
    throw new UnsupportedOperationException(
        "Elasticsearch search processor is not yet implemented");
  }

  @Override
  public String getSourceType() {
    return Constants.SEARCH_PROCESSOR_ELASTICSEARCH;
  }
}
