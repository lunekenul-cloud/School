package pl.schoolflow;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.Reader;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

final class BusSchedule {
    static final ZoneId WARSAW = ZoneId.of("Europe/Warsaw");
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd.MM");
    enum Direction { OUT, BACK }

    static final class Trip {
        final Direction direction;
        final int line;
        final String service;
        final String busStationStop;
        final LocalTime departure;
        final LocalTime arrival;

        Trip(String[] fields) {
            direction = Direction.valueOf(fields[0]);
            line = Integer.parseInt(fields[1]);
            service = fields[2];
            busStationStop = fields[3];
            departure = LocalTime.parse(fields[4]);
            arrival = LocalTime.parse(fields[5]);
            if (!service.matches("[DC]b?n?") || !busStationStop.matches("18|DA")
                    || !arrival.isAfter(departure)) throw new IllegalArgumentException();
        }
    }

    private final List<Trip> trips;

    private BusSchedule(List<Trip> trips) {
        this.trips = trips;
    }

    static BusSchedule read(Reader source) throws IOException {
        List<Trip> trips = new ArrayList<>();
        BufferedReader reader = new BufferedReader(source);
        String row;
        int line = 0;
        while ((row = reader.readLine()) != null) {
            line++;
            if (row.isEmpty() || row.startsWith("#")) continue;
            try {
                String[] fields = row.split(",", -1);
                if (fields.length != 6) throw new IllegalArgumentException();
                trips.add(new Trip(fields));
            } catch (RuntimeException error) {
                throw new IOException("Invalid Oława timetable row " + line, error);
            }
        }
        trips.sort(Comparator.comparing((Trip t) -> t.departure)
                .thenComparing(t -> t.arrival).thenComparingInt(t -> t.line));
        return new BusSchedule(trips);
    }

    String next(Direction direction, ZonedDateTime time) {
        return next(direction, time, true);
    }

    String next(Direction direction, ZonedDateTime time, boolean showCountdown) {
        ZonedDateTime now = time.withZoneSameInstant(WARSAW).truncatedTo(ChronoUnit.MINUTES);
        LocalDate today = now.toLocalDate();
        for (int day = 0; day <= 7; day++) {
            LocalDate date = today.plusDays(day);
            LocalDate easter = easterSunday(date.getYear());
            for (Trip trip : trips) {
                if (trip.direction != direction || !runs(trip.service, date, easter)
                        || (day == 0 && trip.departure.isBefore(now.toLocalTime()))) continue;
                String prefix = day == 0 ? "" : DATE.format(date) + " ";
                ZonedDateTime departure = date.atTime(trip.departure).atZone(WARSAW);
                String countdown = showCountdown && day == 0
                        ? " · za " + Duration.between(now, departure).toMinutes() + " min" : "";
                return prefix + trip.departure + " → " + trip.arrival + " · " + trip.line
                        + ("DA".equals(trip.busStationStop) ? " · D.A." : "") + countdown;
            }
        }
        return "—";
    }

    static boolean runs(String service, LocalDate date) {
        return runs(service, date, easterSunday(date.getYear()));
    }

    private static boolean runs(String service, LocalDate date, LocalDate easter) {
        int md = date.getMonthValue() * 100 + date.getDayOfMonth();
        int dow = date.getDayOfWeek().getValue();
        boolean holiday = md == 101 || md == 106 || md == 501 || md == 503
                || md == 815 || md == 1101 || md == 1111 || md == 1225 || md == 1226
                || (md == 1224 && date.getYear() >= 2025) || date.equals(easter)
                || date.equals(easter.plusDays(1)) || date.equals(easter.plusDays(49))
                || date.equals(easter.plusDays(60));
        if ((service.charAt(0) == 'C') != (dow >= 6 || holiday)) return false;
        if (service.contains("b") && (md == 101 || md == 1225 || date.equals(easter))) return false;
        return !service.contains("n")
                || (md != 1224 && md != 1231 && !date.equals(easter.minusDays(1)));
    }

    // Gregorian computus.
    private static LocalDate easterSunday(int year) {
        int a = year % 19, b = year / 100, c = year % 100;
        int d = b / 4, e = b % 4, f = (b + 8) / 25, g = (b - f + 1) / 3;
        int h = (19 * a + b - d - g + 15) % 30, i = c / 4, k = c % 4;
        int l = (32 + 2 * e + 2 * i - h - k) % 7, m = (a + 11 * h + 22 * l) / 451;
        int value = h + l - 7 * m + 114;
        return LocalDate.of(year, value / 31, value % 31 + 1);
    }
}
