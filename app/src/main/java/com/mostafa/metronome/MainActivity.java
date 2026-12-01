package com.mostafa.metronome;

import android.app.Activity;
import android.graphics.Color;
import android.media.AudioManager;
import android.media.ToneGenerator;
import android.os.Bundle;
import android.os.Handler;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import java.util.Locale;

public class MainActivity extends Activity {
    final boolean ar = Locale.getDefault().getLanguage().equals("ar");
    final Handler h = new Handler();
    ToneGenerator tone;
    TextView bpmText, beat;
    Button toggle;
    SeekBar bar;
    int bpm = 100;
    boolean running;
    boolean flash;
    long lastTap;

    String t(String en, String a) { return ar ? a : en; }
    int dp(int v) { return (int) (v * getResources().getDisplayMetrics().density + 0.5f); }

    final Runnable tick = new Runnable() {
        public void run() {
            if (!running) return;
            try { tone.startTone(ToneGenerator.TONE_PROP_BEEP, 60); } catch (Exception e) { }
            flash = !flash;
            beat.setBackgroundColor(flash ? Color.parseColor("#FFB300") : Color.parseColor("#29B6F6"));
            h.postDelayed(this, 60000L / bpm);
        }
    };

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setTitle(t("Metronome", "مترونوم"));
        try { tone = new ToneGenerator(AudioManager.STREAM_MUSIC, 100); } catch (Exception e) { tone = null; }
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(16), dp(16), dp(16), dp(16));
        root.setGravity(Gravity.CENTER_HORIZONTAL);
        bpmText = new TextView(this);
        bpmText.setTextSize(48);
        bpmText.setGravity(Gravity.CENTER);
        root.addView(bpmText, new LinearLayout.LayoutParams(-1, -2));
        beat = new TextView(this);
        beat.setBackgroundColor(Color.LTGRAY);
        root.addView(beat, new LinearLayout.LayoutParams(-1, 0, 1));
        bar = new SeekBar(this);
        bar.setMax(180);
        bar.setProgress(bpm - 40);
        bar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            public void onProgressChanged(SeekBar s, int p, boolean u) { bpm = p + 40; show(); }
            public void onStartTrackingTouch(SeekBar s) { }
            public void onStopTrackingTouch(SeekBar s) { }
        });
        root.addView(bar, new LinearLayout.LayoutParams(-1, -2));
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        Button minus = new Button(this);
        minus.setText("-1");
        minus.setOnClickListener(new View.OnClickListener() { public void onClick(View v) { setBpm(bpm - 1); } });
        row.addView(minus, new LinearLayout.LayoutParams(0, -2, 1));
        Button tap = new Button(this);
        tap.setText(t("Tap tempo", "حدد بالضغط"));
        tap.setOnClickListener(new View.OnClickListener() { public void onClick(View v) { tapTempo(); } });
        row.addView(tap, new LinearLayout.LayoutParams(0, -2, 2));
        Button plus = new Button(this);
        plus.setText("+1");
        plus.setOnClickListener(new View.OnClickListener() { public void onClick(View v) { setBpm(bpm + 1); } });
        row.addView(plus, new LinearLayout.LayoutParams(0, -2, 1));
        root.addView(row, new LinearLayout.LayoutParams(-1, -2));
        toggle = new Button(this);
        toggle.setText(t("Start", "ابدأ"));
        toggle.setOnClickListener(new View.OnClickListener() { public void onClick(View v) { if (running) stop(); else start(); } });
        root.addView(toggle, new LinearLayout.LayoutParams(-1, dp(64)));
        setContentView(root);
        show();
    }

    void show() { bpmText.setText(bpm + " BPM"); }

    void setBpm(int v) {
        bpm = Math.max(40, Math.min(220, v));
        bar.setProgress(bpm - 40);
        show();
    }

    void tapTempo() {
        long now = System.currentTimeMillis();
        long d = now - lastTap;
        lastTap = now;
        if (d > 250 && d < 1800) setBpm((int) (60000L / d));
    }

    void start() {
        running = true;
        toggle.setText(t("Stop", "وقف"));
        h.post(tick);
    }

    void stop() {
        running = false;
        h.removeCallbacks(tick);
        toggle.setText(t("Start", "ابدأ"));
        beat.setBackgroundColor(Color.LTGRAY);
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (running) stop();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (tone != null) tone.release();
    }
}
