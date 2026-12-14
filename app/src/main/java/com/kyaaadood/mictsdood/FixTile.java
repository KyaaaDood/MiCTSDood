package com.kyaaadood.mictsdood;

import android.service.quicksettings.*;
import android.widget.Toast;

public class FixTile extends TileService {
    @Override public void onClick() {
        new Thread(() -> {
            boolean ok = Fixer.fix(this);
            getMainExecutor().execute(() -> Toast.makeText(this,
                ok ? R.string.fixed : R.string.tile_no_perm, Toast.LENGTH_SHORT).show());
        }).start();
    }
}
