package com.nangorblast.engine.rules;

import com.nangorblast.engine.GameContext;
import com.nangorblast.player.Player;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Aturan score F08. Poin enemy (Normal Enemy +100, Hades +500) ditambahkan
 * oleh enemy sendiri lewat {@link GameContext#addScore(int)} saat kalah. Kelas
 * ini menambahkan bonus akhir yang <b>hanya</b> diberikan saat WIN:
 * +100 per nyawa tersisa dan +10 per detik sisa timer.
 */
public class ScoreManager {

    private static final Logger log = LoggerFactory.getLogger(ScoreManager.class);

    public static final int BONUS_PER_LIFE = 100;
    public static final int BONUS_PER_SECOND = 10;

    /**
     * Menghitung bonus WIN tanpa mengubah score. Sisa waktu dibulatkan ke atas,
     * sama seperti angka yang tampil di HUD dan layar game over.
     */
    public int winBonus(GameContext ctx) {
        Player player = ctx.getPlayer();
        int lives = player == null ? 0 : player.getLives();
        int seconds = (int) Math.ceil(Math.max(0, ctx.getRemainingTime()));
        return lives * BONUS_PER_LIFE + seconds * BONUS_PER_SECOND;
    }

    /**
     * Menambahkan bonus WIN ke score. Dipanggil sekali, saat world lock
     * dipegang, tepat sebelum state berubah menjadi WIN.
     *
     * @return bonus yang ditambahkan
     */
    public int applyWinBonus(GameContext ctx) {
        int bonus = winBonus(ctx);
        ctx.addScore(bonus);
        log.info("Bonus WIN +{} (score akhir {})", bonus, ctx.getScore());
        return bonus;
    }
}
