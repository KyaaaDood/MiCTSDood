package com.kyaaadood.mictsdood;

import android.app.job.*;

public class FixJob extends JobService {
    @Override public boolean onStartJob(JobParameters p) {
        new Thread(() -> { Fixer.fix(this); jobFinished(p, false); }).start();
        return true;
    }
    @Override public boolean onStopJob(JobParameters p) { return true; }
}
