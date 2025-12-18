package com.demo.flight.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.demo.flight.domain.request.SearchRequest;
import com.demo.flight.domain.response.FlightOption;
import com.demo.flight.domain.response.FlightSearchResponse;
import com.demo.flight.enums.Currency;
import com.demo.flight.service.SearchService;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(SearchController.class)
class SearchControllerTest {

  @Autowired private MockMvc mockMvc;

  @Autowired private ObjectMapper objectMapper;

  @MockBean private SearchService searchService;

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

    FlightOption flightOption =
        FlightOption.builder()
            .totalPrice(new BigDecimal("5000"))
            .totalDurationMinutes(120L)
            .numberOfHops(0)
            .currency(Currency.INR)
            .segments(new ArrayList<>())
            .build();

    searchResponse =
        FlightSearchResponse.builder().flights(List.of(flightOption)).totalOptions(1).build();
  }

  @Test
  void testSearchFlights_Success() throws Exception {
    when(searchService.searchFlights(any(SearchRequest.class))).thenReturn(searchResponse);

    mockMvc
        .perform(
            post("/api/search/flights")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(searchRequest)))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.status").value("SUCCESS"))
        .andExpect(jsonPath("$.data.totalOptions").value(1));

    verify(searchService).searchFlights(any(SearchRequest.class));
  }

  @Test
  void testSearchFlights_NoResults() throws Exception {
    FlightSearchResponse emptyResponse =
        FlightSearchResponse.builder().flights(new ArrayList<>()).totalOptions(0).build();

    when(searchService.searchFlights(any(SearchRequest.class))).thenReturn(emptyResponse);

    mockMvc
        .perform(
            post("/api/search/flights")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(searchRequest)))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.status").value("SUCCESS"))
        .andExpect(jsonPath("$.data.totalOptions").value(0));
  }

  @Test
  void testSearchFlights_WithDirectOnly() throws Exception {
    searchRequest.setDirectOnly(true);
    when(searchService.searchFlights(any(SearchRequest.class))).thenReturn(searchResponse);

    mockMvc
        .perform(
            post("/api/search/flights")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(searchRequest)))
        .andExpect(status().isOk());

    verify(searchService).searchFlights(any(SearchRequest.class));
  }
}
