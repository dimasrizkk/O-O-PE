package com.nangorblast.powerup;

import com.nangorblast.player.Player;

public enum PowerUpType {
    BOMB_UP(Player::addBombCapacity),
    FIRE_UP(Player::addBlastRange),
    SPEED_UP(Player::addSpeedBonus),
    REMOTE_DETONATOR(Player::unlockRemote),
    HEART(Player::addLife);

    private final PowerUpEffect effect;

    private PowerUpType(PowerUpEffect effect) {
        this.effect = effect;
    }

    public void applyTo(Player p) {
        effect.apply(p);
    }
}