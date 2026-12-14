package com.kyaaadood.mictsdood;

import android.content.*;

public class BootReceiver extends BroadcastReceiver {
    @Override public void onReceive(Context c, Intent i) {
        if (Fixer.prefs(c).getBoolean("boot", true)) Fixer.schedule(c, Fixer.BOOT);
        if (Fixer.prefs(c).getBoolean("daily", false)) Fixer.schedule(c, Fixer.DAILY);
    }
}
