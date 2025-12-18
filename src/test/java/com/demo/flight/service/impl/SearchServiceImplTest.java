package com.demo.flight.service.impl;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.demo.flight.domain.request.SearchRequest;
import com.demo.flight.domain.response.FlightSearchResponse;
import com.demo.flight.service.search.SearchProcessor;
import com.demo.flight.service.search.SearchProcessorFactory;
import java.time.LocalDate;
import java.util.ArrayList;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class SearchServiceImplTest {

  @Mock private SearchProcessorFactory searchProcessorFactory;
  @Mock private SearchProcessor searchProcessor;

  @InjectMocks private SearchServiceImpl searchService;

  private SearchRequest searchRequest;
  private FlightSearchResponse searchResponse;

  @BeforeEach
  void setUp() {
    searchRequest =
        SearchRequest.builder()
            .source("DEL")
            .destination("BOM")
            .departureDate(LocalDate.now().plusDays(1))
            .numberOfSeats(2)
            .directOnly(false)
            .build();

    searchResponse =
        FlightSearchResponse.builder().flights(new ArrayList<>()).totalOptions(0).build();
  }

  @Test
  void testSearchFlights_Success() {
    when(searchProcessorFactory.getProcessor()).thenReturn(searchProcessor);
    when(searchProcessor.search(searchRequest)).thenReturn(searchResponse);

    FlightSearchResponse result = searchService.searchFlights(searchRequest);

    assertNotNull(result);
    verify(searchProcessorFactory).getProcessor();
    verify(searchProcessor).search(searchRequest);
  }

  @Test
  void testSearchFlights_WithDirectOnly() {
    searchRequest.setDirectOnly(true);
    when(searchProcessorFactory.getProcessor()).thenReturn(searchProcessor);
    when(searchProcessor.search(searchRequest)).thenReturn(searchResponse);

    FlightSearchResponse result = searchService.searchFlights(searchRequest);

    assertNotNull(result);
    verify(searchProcessor).search(searchRequest);
  }
}
