package com.kyaaadood.mictsdood;

import android.app.job.*;
import android.content.*;
import android.provider.Settings;
import java.text.DateFormat;
import java.util.Date;

final class Fixer {
    static final String GOOGLE = "com.google.android.googlequicksearchbox/com.google.android.voiceinteraction.GsaVoiceInteractionService";
    static final int BOOT = 1, DAILY = 2;

    static SharedPreferences prefs(Context c) { return c.getSharedPreferences("p", 0); }

    static boolean allowed(Context c) {
        return c.checkSelfPermission("android.permission.WRITE_SECURE_SETTINGS") == 0;
    }

    private static void set(Context c, String value) {
        Settings.Secure.putString(c.getContentResolver(), "assistant", value);
        Settings.Secure.putString(c.getContentResolver(), "voice_interaction_service", value);
    }

    /** Bloquea ~2 s: llamar fuera del hilo principal. */
    static synchronized boolean fix(Context c) {
        if (!allowed(c)) return false;
        try {
            try { set(c, "none"); Thread.sleep(2000); }
            finally { set(c, GOOGLE); }
            prefs(c).edit().putString("last", DateFormat.getDateTimeInstance().format(new Date())).apply();
            return true;
        } catch (Exception e) { return false; }
    }

    static void schedule(Context c, int id) {
        JobInfo.Builder b = new JobInfo.Builder(id, new ComponentName(c, FixJob.class));
        if (id == BOOT) b.setMinimumLatency(30_000).setOverrideDeadline(60_000);
        else b.setPeriodic(24 * 60 * 60 * 1000L).setPersisted(true);
        c.getSystemService(JobScheduler.class).schedule(b.build());
    }
}
