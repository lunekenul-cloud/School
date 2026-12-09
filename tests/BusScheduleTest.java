package pl.schoolflow;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.ZonedDateTime;

import static pl.schoolflow.BusSchedule.Direction.BACK;
import static pl.schoolflow.BusSchedule.Direction.OUT;

public final class BusScheduleTest {
    private static void equal(Object expected, Object actual) {
        if (!expected.equals(actual)) throw new AssertionError("Expected " + expected + ", got " + actual);
    }

    private static ZonedDateTime time(String local) {
        return ZonedDateTime.parse(local + "+01:00[Europe/Warsaw]");
    }

    public static void main(String[] args) throws Exception {
        Path path = Path.of("app/src/main/assets/olawa-buses.csv");
        try (var rows = Files.lines(path)) {
            equal(242L, rows.filter(s -> !s.isBlank() && !s.startsWith("#")).count());
        }
        try (var reader = Files.newBufferedReader(path)) {
            BusSchedule s = BusSchedule.read(reader);
            equal("07:43 → 07:49 · 1 · za 2 min", s.next(OUT, time("2026-12-08T07:41")));
            equal("07:43 → 07:49 · 1 · za 0 min", s.next(OUT, time("2026-12-08T07:43:30")));
            equal("08:16 → 08:23 · 10", s.next(OUT, time("2026-12-08T08:16"), false));
            equal("08:18 → 08:39 · 13", s.next(OUT, time("2026-12-08T08:17"), false));
            equal("08:19 → 08:25 · 1", s.next(OUT, time("2026-12-08T08:19"), false));
            equal("08:29 → 08:35 · 1", s.next(BACK, time("2026-12-08T08:18"), false));
            equal("08:18 → 08:39 · 13 · za 1 min", s.next(OUT, time("2026-12-08T08:17")));
            equal("08:19 → 08:25 · 1 · za 0 min", s.next(OUT, time("2026-12-08T08:19")));
            equal("05:02 → 05:08 · 0 · za 2 min", s.next(OUT, time("2026-12-08T05:00")));
            equal("20:30 → 20:35 · 10 · D.A. · za 1 min", s.next(OUT, time("2026-12-08T20:29")));
            equal("04:52 → 04:58 · 1 · za 52 min", s.next(OUT, time("2026-12-12T04:00")));
            equal("05:31 → 05:37 · 1 · za 91 min", s.next(BACK, time("2026-12-13T04:00")));
            equal("12.12 04:52 → 04:58 · 1", s.next(OUT, time("2026-12-11T23:59")));
            equal("26.12 04:52 → 04:58 · 1", s.next(OUT, time("2026-12-25T06:00")));
            equal("24.12 04:52 → 04:58 · 1", s.next(OUT, time("2026-12-23T23:59")));
            equal("02.01 04:52 → 04:58 · 1", s.next(OUT, time("2027-01-01T04:00")));
        }
        equal(true, BusSchedule.runs("D", LocalDate.of(2026, 12, 31)));
        equal(false, BusSchedule.runs("Dn", LocalDate.of(2026, 12, 31)));
        equal(true, BusSchedule.runs("Cb", LocalDate.of(2026, 12, 24)));
        equal(false, BusSchedule.runs("Cbn", LocalDate.of(2026, 12, 24)));
        equal(false, BusSchedule.runs("Cb", LocalDate.of(2027, 3, 28)));
        equal(true, BusSchedule.runs("Cb", LocalDate.of(2027, 3, 29)));
        equal(false, BusSchedule.runs("Cbn", LocalDate.of(2027, 3, 27)));
        equal(true, BusSchedule.runs("Cb", LocalDate.of(2027, 5, 27)));
        System.out.println("Oława bus schedule tests passed");
    }
}
