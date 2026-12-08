package pl.schoolflow;

import android.content.Context;
import android.util.Log;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.time.ZonedDateTime;

final class OlawaBuses {
    private static BusSchedule timetable;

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
        try {
            BusSchedule schedule = load(context);
            ZonedDateTime now = ZonedDateTime.now(BusSchedule.WARSAW);
            return "PKP → PKS  " + schedule.next(BusSchedule.Direction.OUT, now)
                    + "\nPKS → PKP  " + schedule.next(BusSchedule.Direction.BACK, now);
        } catch (IOException error) {
            Log.e("SchoolFlow", "Could not read the Oława timetable", error);
            return "Rozkład autobusów niedostępny";
        }
    }
}
