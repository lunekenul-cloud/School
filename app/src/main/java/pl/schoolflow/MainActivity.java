package pl.schoolflow;

import android.app.Activity;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {
    private TextView buses;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable busRefresh = this::refreshBusesAndQueueNextMinute;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        ScrollView scroll = new ScrollView(this);
        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(24, 40, 24, 24);
        scroll.addView(content);
        if (android.os.Build.VERSION.SDK_INT >= 30) {
            scroll.setOnApplyWindowInsetsListener((view, insets) -> {
                android.graphics.Insets bars = insets.getInsets(
                        android.view.WindowInsets.Type.systemBars()
                        | android.view.WindowInsets.Type.displayCutout());
                view.setPadding(bars.left, bars.top, bars.right, bars.bottom);
                return insets;
            });
        }
        setContentView(scroll);

        TextView title = new TextView(this);
        title.setText("SchoolFlow");
        title.setTextSize(24);
        content.addView(title);

        TextView label = new TextView(this);
        label.setText("Najbliższe autobusy w Oławie · według rozkładu");
        content.addView(label);
        buses = new TextView(this);
        content.addView(buses);

        TextView lessonsLabel = new TextView(this);
        lessonsLabel.setText("Lekcje (ręcznie): numer;HH:mm;HH:mm;przedmiot;sala");
        content.addView(lessonsLabel);
        SharedPreferences prefs = getSharedPreferences("data", 0);
        EditText lessons = new EditText(this);
        lessons.setMinLines(3);
        lessons.setText(prefs.getString("lessons", ""));
        content.addView(lessons);

        Button save = new Button(this);
        save.setText("Zapisz lekcje i odśwież");
        content.addView(save);
        save.setOnClickListener(v -> {
            prefs.edit().putString("lessons", lessons.getText().toString()).apply();
            buses.setText(OlawaBuses.summary(this));
            SchoolWidget.refresh(this);
            Toast.makeText(this, "Zapisano", Toast.LENGTH_SHORT).show();
        });
    }

    @Override protected void onResume() {
        super.onResume();
        refreshBusesAndQueueNextMinute();
        SchoolWidget.refresh(this);
    }

    @Override protected void onPause() {
        handler.removeCallbacks(busRefresh);
        super.onPause();
    }

    private void refreshBusesAndQueueNextMinute() {
        handler.removeCallbacks(busRefresh);
        buses.setText(OlawaBuses.summary(this));
        long millis = System.currentTimeMillis();
        handler.postDelayed(busRefresh, 60_000L - Math.floorMod(millis, 60_000L));
    }
}
