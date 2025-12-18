package com.demo.flight.service.search;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * Factory class for managing search processors.
 *
 * <p>Maintains a registry of search processors and provides the appropriate processor based on
 * configuration. Uses factory pattern to decouple search service from specific search
 * implementations.
 *
 * @author Flight System
 * @version 1.0
 */
@Component
@Slf4j
public class SearchProcessorFactory {

  @Value("${flight.search.processor.source:MYSQL}")
  private String defaultSearchSource;

  private final Map<String, SearchProcessor> processorRegistry = new HashMap<>();

  /** Initialize the processor registry. */
  public void register(SearchProcessor searchProcessor) {
    processorRegistry.put(searchProcessor.getSourceType(), searchProcessor);
  }

  /**
   * Get the search processor for the configured source.
   *
   * @return Search processor instance
   * @throws IllegalArgumentException if source is not supported
   */
  public SearchProcessor getProcessor() {
    return getProcessor(defaultSearchSource);
  }

  /**
   * Get a specific search processor by source type.
   *
   * @param sourceType Source type (MYSQL, ELASTICSEARCH, etc.)
   * @return Search processor instance
   * @throws IllegalArgumentException if source type is not supported
   */
  public SearchProcessor getProcessor(String sourceType) {
    SearchProcessor processor = processorRegistry.get(sourceType.toUpperCase());
    if (processor == null) {
      throw new IllegalArgumentException(
          String.format("Search processor for source '%s' is not available", sourceType));
    }
    return processor;
  }

  /**
   * Get all available search processor source types.
   *
   * @return List of available source types
   */
  public List<String> getAvailableSources() {
    return List.copyOf(processorRegistry.keySet());
  }
}
