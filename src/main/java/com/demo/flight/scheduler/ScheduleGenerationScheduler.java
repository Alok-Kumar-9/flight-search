package com.demo.flight.scheduler;

import com.demo.flight.service.ScheduleService;
import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * Scheduler for generating future flight schedules.
 *
 * <p>Runs every minute to check for schedules that arrived in the last hour and generates new
 * schedules for today + 6 months.
 *
 * @author Flight System
 * @version 1.0
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class ScheduleGenerationScheduler {

  private final ScheduleService scheduleService;

  /**
   * Generate future schedules for completed flights.
   *
   * <p>Runs every minute (cron: 0 * * * * ?). Finds all schedules that arrived in the last hour and
   * generates new schedules for today + 6 months based on their frequency.
   */
  @Scheduled(cron = "0 * * * * ?") // Every minute
  public void generateFutureSchedules() {
    try {
      log.debug("Running schedule generation cron job");
      LocalDateTime now = LocalDateTime.now();
      LocalDateTime oneHourAgo = now.minusHours(1);

      scheduleService.generateFutureSchedules(oneHourAgo, now);
    } catch (Exception e) {
      log.error("Error in schedule generation cron job", e);
      // Don't throw exception to prevent scheduler from stopping
    }
  }
}
