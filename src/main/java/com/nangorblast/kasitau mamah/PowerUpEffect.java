package com.nangorblast.powerup;

import com.nangorblast.player.Player;
/**
 * PowerUpEffect (interface, pola Strategy)
 *
 * Satu efek power-up = satu implementasi. Dengan ini PowerUp tidak perlu if/switch panjang
 * untuk menentukan "apa yang terjadi jika diambil".
 */
public interface PowerUpEffect {
    /**
     * @param p Player yang mengambil power-up
     */
    void apply(Player p);
}