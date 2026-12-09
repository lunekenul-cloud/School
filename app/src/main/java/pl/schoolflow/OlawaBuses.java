package pl.schoolflow;

import android.content.Context;
import android.util.Log;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

final class OlawaBuses {
    private static BusSchedule timetable;
    private static final DateTimeFormatter CALCULATED_AT =
            DateTimeFormatter.ofPattern("dd.MM HH:mm", Locale.ROOT);

    private static synchronized BusSchedule load(Context context) throws IOException {
        if (timetable == null) {
            try (InputStreamReader reader = new InputStreamReader(
                    context.getAssets().open("olawa-buses.csv"), StandardCharsets.UTF_8)) {
                timetable = BusSchedule.read(reader);
            }
        }
        return timetable;
    }

    static String summary(Context context) {
        return summary(context, true);
    }

    static String widgetSummary(Context context) {
        return summary(context, false);
    }

    private static String summary(Context context, boolean liveCountdown) {
        try {
            BusSchedule schedule = load(context);
            ZonedDateTime now = ZonedDateTime.now(BusSchedule.WARSAW);
            String rows = "PKP → PKS  " + schedule.next(BusSchedule.Direction.OUT, now, liveCountdown)
                    + "\nPKS → PKP  " + schedule.next(BusSchedule.Direction.BACK, now, liveCountdown);
            return liveCountdown ? rows : rows + "\nSprawdzono: " + CALCULATED_AT.format(now);
        } catch (IOException error) {
            Log.e("SchoolFlow", "Could not read the Oława timetable", error);
            return "Rozkład autobusów niedostępny";
        }
    }
}
