package com.nangorblast.engine.rules;

import com.nangorblast.common.Tickable;
import com.nangorblast.engine.GameContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Waktu permainan yang berjalan mundur (F09.4). Di-tick oleh bomb-map-loop,
 * jadi saat PAUSED timer ikut berhenti. Kalau sudah 0, {@link GameOverChecker}
 * menyatakan LOSE.
 */
public class GameTimer implements Tickable {

    private static final Logger log = LoggerFactory.getLogger(GameTimer.class);

    private int lastLoggedSecond = -1;

    @Override
    public void update(double dtSeconds, GameContext ctx) {
        double remaining = Math.max(0, ctx.getRemainingTime() - dtSeconds);
        ctx.setRemainingTime(remaining);

        int seconds = (int) Math.ceil(remaining);
        if (seconds != lastLoggedSecond && seconds % 10 == 0) {
            log.debug("Sisa waktu {} detik", seconds);
        }
        lastLoggedSecond = seconds;
    }
}
