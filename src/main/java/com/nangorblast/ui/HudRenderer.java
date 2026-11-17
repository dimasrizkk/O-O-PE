package com.nangorblast.ui;

import com.googlecode.lanterna.TextColor.ANSI;
import com.googlecode.lanterna.graphics.TextGraphics;
import com.nangorblast.engine.GameSnapshot.Hud;

/** Menggambar panel informasi (nyawa, score, timer, bomb, boss) di samping map. */
public class HudRenderer {

    /** Jumlah baris yang dipakai panel HUD, termasuk legenda. */
    public static final int HEIGHT = 13;

    private static final int LOW_TIME_SECONDS = 30;

    public void draw(TextGraphics tg, int x, int y, Hud hud) {
        tg.setBackgroundColor(ANSI.BLACK);
        tg.setForegroundColor(ANSI.WHITE);

        tg.putString(x, y, "Nyawa  : " + hud.lives());
        tg.putString(x, y + 1, "Score  : " + hud.score());

        tg.setForegroundColor(hud.remainingSeconds() <= LOW_TIME_SECONDS ? ANSI.RED_BRIGHT : ANSI.WHITE);
        tg.putString(x, y + 2, "Waktu  : " + formatTime(hud.remainingSeconds()));
        tg.setForegroundColor(ANSI.WHITE);

        tg.putString(x, y + 4, "Bomb   : " + hud.selectedBomb());
        tg.putString(x, y + 5, "Aktif  : " + hud.activeBombs() + "/" + hud.bombCapacity());
        tg.putString(x, y + 6, "Range  : " + hud.blastRange());

        if (hud.bossStatus() != null) {
            tg.setForegroundColor(ANSI.MAGENTA_BRIGHT);
            tg.putString(x, y + 8, "Boss   : " + hud.bossStatus());
            tg.setForegroundColor(ANSI.WHITE);
        }

        tg.setForegroundColor(ANSI.BLACK_BRIGHT);
        tg.putString(x, y + 10, "P Player  E Enemy  B Boss");
        tg.putString(x, y + 11, "X Exit    H Lava   D/R Block");
        tg.putString(x, y + 12, "o Normal  O Pumped @ Remote");
    }

    static String formatTime(int totalSeconds) {
        int clamped = Math.max(0, totalSeconds);
        return String.format("%02d:%02d", clamped / 60, clamped % 60);
    }
}
