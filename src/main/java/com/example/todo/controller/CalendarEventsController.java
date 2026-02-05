package com.example.todo.controller;

import com.example.todo.calendar.CalendarEventResponse;
import com.example.todo.calendar.CalendarEventService;
import com.example.todo.security.CustomUserPrincipal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.format.DateTimeParseException;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/calendar")
public class CalendarEventsController {
  private final CalendarEventService calendarEventService;

  public CalendarEventsController(CalendarEventService calendarEventService) {
    this.calendarEventService = calendarEventService;
  }

  @GetMapping("/events")
  public List<CalendarEventResponse> events(
      @RequestParam("from") String from,
      @RequestParam("to") String to,
      @AuthenticationPrincipal CustomUserPrincipal principal,
      Authentication authentication) {
    OffsetDateTime fromDateTime = parseOffsetDateTime(from, "from");
    OffsetDateTime toDateTime = parseOffsetDateTime(to, "to");
    if (!fromDateTime.isBefore(toDateTime)) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "from must be before to");
    }
    LocalDate fromDate = fromDateTime.toLocalDate();
    LocalDate toDate = toDateTime.toLocalDate();
    if (!fromDate.isBefore(toDate)) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "from/to range is empty");
    }
    Long scopeUserId = resolveScopeUserId(principal, authentication);
    return calendarEventService.findEvents(scopeUserId, fromDate, toDate);
  }

  private OffsetDateTime parseOffsetDateTime(String value, String label) {
    try {
      return OffsetDateTime.parse(value);
    } catch (DateTimeParseException ex) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, label + " must be ISO-8601 offset datetime");
    }
  }

  private Long resolveScopeUserId(CustomUserPrincipal principal, Authentication authentication) {
    if (isAdmin(authentication)) {
      return null;
    }
    if (principal == null || principal.getId() == null) {
      throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
    }
    return principal.getId();
  }

  private boolean isAdmin(Authentication authentication) {
    if (authentication == null) {
      return false;
    }
    return authentication.getAuthorities().stream()
        .anyMatch(auth -> "ROLE_ADMIN".equals(auth.getAuthority()));
  }
}
