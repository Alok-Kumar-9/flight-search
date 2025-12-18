package com.demo.flight.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.demo.flight.domain.request.AirportRequest;
import com.demo.flight.domain.request.SeatRequest;
import com.demo.flight.domain.response.SeatResponse;
import com.demo.flight.entity.Airport;
import com.demo.flight.entity.Flight;
import com.demo.flight.entity.Schedule;
import com.demo.flight.entity.Seat;
import com.demo.flight.enums.SeatClass;
import com.demo.flight.service.AirportService;
import com.demo.flight.service.FlightService;
import com.demo.flight.service.ScheduleService;
import com.demo.flight.service.SeatService;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(AdminController.class)
class AdminControllerTest {

  @Autowired private MockMvc mockMvc;

  @Autowired private ObjectMapper objectMapper;

  @MockBean private AirportService airportService;
  @MockBean private FlightService flightService;
  @MockBean private ScheduleService scheduleService;
  @MockBean private SeatService seatService;

  private Airport airport;
  private Flight flight;
  private Schedule schedule;
  private Seat seat;

  @BeforeEach
  void setUp() {
    airport =
        Airport.builder()
            .id(1L)
            .identifier("DEL")
            .name("Delhi Airport")
            .city("Delhi")
            .country("India")
            .build();

    flight = Flight.builder().id(1L).identifier("6E123").airlineCompany("IndiGo").build();

    schedule = Schedule.builder().id(1L).build();

    seat = Seat.builder().id(1L).seatIdentifier("1A").seatClass(SeatClass.ECONOMY).build();
  }

  @Test
  void testCreateAirport_Success() throws Exception {
    AirportRequest request =
        AirportRequest.builder()
            .identifier("DEL")
            .name("Delhi Airport")
            .city("Delhi")
            .country("India")
            .build();

    when(airportService.createAirport(any(AirportRequest.class))).thenReturn(airport);

    mockMvc
        .perform(
            post("/api/admin/airports")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.status").value("SUCCESS"))
        .andExpect(jsonPath("$.data.identifier").value("DEL"));

    verify(airportService).createAirport(any(AirportRequest.class));
  }

  @Test
  void testGetAirportById_Success() throws Exception {
    when(airportService.getAirportById(1L)).thenReturn(airport);

    mockMvc
        .perform(get("/api/admin/airports/1"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.status").value("SUCCESS"))
        .andExpect(jsonPath("$.data.id").value(1));

    verify(airportService).getAirportById(1L);
  }

  @Test
  void testGetAllAirports_Success() throws Exception {
    when(airportService.getAllAirports()).thenReturn(List.of(airport));

    mockMvc
        .perform(get("/api/admin/airports"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.status").value("SUCCESS"))
        .andExpect(jsonPath("$.data").isArray());

    verify(airportService).getAllAirports();
  }

  @Test
  void testUpdateAirport_Success() throws Exception {
    AirportRequest request =
        AirportRequest.builder()
            .identifier("DEL")
            .name("Updated Name")
            .city("Delhi")
            .country("India")
            .build();

    when(airportService.updateAirport(eq(1L), any(AirportRequest.class))).thenReturn(airport);

    mockMvc
        .perform(
            put("/api/admin/airports/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.status").value("SUCCESS"));

    verify(airportService).updateAirport(eq(1L), any(AirportRequest.class));
  }

  @Test
  void testDeleteAirport_Success() throws Exception {
    doNothing().when(airportService).deleteAirport(1L);

    mockMvc
        .perform(delete("/api/admin/airports/1"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.status").value("SUCCESS"));

    verify(airportService).deleteAirport(1L);
  }

  @Test
  void testCreateSeat_Success() throws Exception {
    SeatRequest request =
        SeatRequest.builder()
            .scheduleId(1L)
            .seatClass(SeatClass.ECONOMY)
            .seatIdentifier("1A")
            .build();

    when(seatService.createSeat(any(SeatRequest.class))).thenReturn(new SeatResponse());

    mockMvc
        .perform(
            post("/api/admin/seats")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.status").value("SUCCESS"));

    verify(seatService).createSeat(any(SeatRequest.class));
  }

  @Test
  void testGetSeatById_Success() throws Exception {
    when(seatService.getSeatById(1L)).thenReturn(new SeatResponse());

    mockMvc
        .perform(get("/api/admin/seats/1"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.status").value("SUCCESS"));

    verify(seatService).getSeatById(1L);
  }
}
