package com.example.todo.urgency;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import org.junit.jupiter.api.Test;

class UrgencyEvaluatorTest {
  private static final ZoneId TOKYO = ZoneId.of("Asia/Tokyo");

  @Test
  void evaluate_overdue() {
    Instant now = ZonedDateTime.of(2026, 2, 10, 12, 0, 0, 0, TOKYO).toInstant();
    UrgencyEvaluator evaluator = evaluator(now);
    UrgencyResult result = evaluator.evaluate("2026-02-10T11:59:59+09:00", now);
    assertThat(result.getUrgency()).isEqualTo(Urgency.OVERDUE);
  }

  @Test
  void evaluate_within6h() {
    Instant now = ZonedDateTime.of(2026, 2, 10, 12, 0, 0, 0, TOKYO).toInstant();
    UrgencyEvaluator evaluator = evaluator(now);
    UrgencyResult result = evaluator.evaluate("2026-02-10T17:00:00+09:00", now);
    assertThat(result.getUrgency()).isEqualTo(Urgency.SOON_6H);
  }

  @Test
  void evaluate_within24h() {
    Instant now = ZonedDateTime.of(2026, 2, 10, 12, 0, 0, 0, TOKYO).toInstant();
    UrgencyEvaluator evaluator = evaluator(now);
    UrgencyResult result = evaluator.evaluate("2026-02-11T11:00:00+09:00", now);
    assertThat(result.getUrgency()).isEqualTo(Urgency.SOON_24H);
  }

  @Test
  void evaluate_within3d() {
    Instant now = ZonedDateTime.of(2026, 2, 10, 12, 0, 0, 0, TOKYO).toInstant();
    UrgencyEvaluator evaluator = evaluator(now);
    UrgencyResult result = evaluator.evaluate("2026-02-12T12:00:00+09:00", now);
    assertThat(result.getUrgency()).isEqualTo(Urgency.SOON_3D);
  }

  @Test
  void evaluate_within7d() {
    Instant now = ZonedDateTime.of(2026, 2, 10, 12, 0, 0, 0, TOKYO).toInstant();
    UrgencyEvaluator evaluator = evaluator(now);
    UrgencyResult result = evaluator.evaluate("2026-02-16T12:00:00+09:00", now);
    assertThat(result.getUrgency()).isEqualTo(Urgency.SOON_7D);
  }

  @Test
  void evaluate_laterThan7d() {
    Instant now = ZonedDateTime.of(2026, 2, 10, 12, 0, 0, 0, TOKYO).toInstant();
    UrgencyEvaluator evaluator = evaluator(now);
    UrgencyResult result = evaluator.evaluate("2026-02-18T12:00:00+09:00", now);
    assertThat(result.getUrgency()).isEqualTo(Urgency.LATER);
  }

  @Test
  void evaluate_nullDueDate() {
    Instant now = ZonedDateTime.of(2026, 2, 10, 12, 0, 0, 0, TOKYO).toInstant();
    UrgencyEvaluator evaluator = evaluator(now);
    UrgencyResult result = evaluator.evaluate(null, now);
    assertThat(result.getUrgency()).isEqualTo(Urgency.NONE);
  }

  @Test
  void evaluate_boundary6h_and_24h() {
    Instant now = ZonedDateTime.of(2026, 2, 10, 12, 0, 0, 0, TOKYO).toInstant();
    UrgencyEvaluator evaluator = evaluator(now);
    UrgencyResult sixH = evaluator.evaluate("2026-02-10T18:00:00+09:00", now);
    UrgencyResult twentyFourH = evaluator.evaluate("2026-02-11T12:00:00+09:00", now);
    assertThat(sixH.getUrgency()).isEqualTo(Urgency.SOON_6H);
    assertThat(twentyFourH.getUrgency()).isEqualTo(Urgency.SOON_24H);
  }

  @Test
  void evaluate_dateOnly_usesEndOfDay() {
    Instant now = ZonedDateTime.of(2026, 2, 10, 12, 0, 0, 0, TOKYO).toInstant();
    UrgencyEvaluator evaluator = evaluator(now);
    UrgencyResult result = evaluator.evaluate("2026-02-10", now);
    assertThat(result.getUrgency()).isEqualTo(Urgency.SOON_24H);
  }

  @Test
  void parse_dateOnly_usesTokyoZone() {
    Instant now = ZonedDateTime.of(2026, 2, 10, 12, 0, 0, 0, TOKYO).toInstant();
    Clock clock = Clock.fixed(now, TOKYO);
    DueDateParser parser = new DueDateParser(clock);
    ZonedDateTime parsed = parser.parseToZonedDateTime("2026-02-10");
    assertThat(parsed.getZone()).isEqualTo(TOKYO);
    assertThat(parsed.toLocalTime()).isEqualTo(java.time.LocalTime.of(23, 59, 59));
  }

  private UrgencyEvaluator evaluator(Instant now) {
    Clock clock = Clock.fixed(now, TOKYO);
    return new UrgencyEvaluator(new DueDateParser(clock), clock);
  }
}
