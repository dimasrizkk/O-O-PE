package com.nangorblast.powerup;

import com.nangorblast.player.Player;

/**
 * PowerUpType (enum)
 *
 * Lima jenis power-up. Tiap jenis membawa PowerUpEffect-nya sendiri lewat konstruktor enum.
 * Penulisan "Player::addLife" adalah method reference: singkatan dari "p -> p.addLife()",
 * artinya "saat efek diterapkan ke p, panggil p.addLife()".
 */
public enum PowerUpType {
    BOMB_UP(Player::addBombCapacity),
    FIRE_UP(Player::addBlastRange),
    SPEED_UP(Player::addSpeedBonus),
    REMOTE_DETONATOR(Player::unlockRemote),
    HEART(Player::addLife);

    private final PowerUpEffect effect;

    /**
     * @param effect efek yang dijalankan saat power-up jenis ini diambil
     */
    private PowerUpType(PowerUpEffect effect) {
        // TODO: simpan effect ke field effect
        this.effect = effect;
    }

    /**
     * applyTo
     *
     * @param p Player yang menerima efek
     */
    public void applyTo(Player p) {
        // TODO: panggil effect.apply(p)
        effect.apply(p);
    }
}