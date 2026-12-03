// TODO: tambahkan package/import (Position, Renderable, RenderLayer) sesuai repo
package com.nangorblast.powerup;

import com.nangorblast.common.Entity;
import com.nangorblast.common.Position;
import com.nangorblast.common.RenderLayer;
import com.nangorblast.common.Renderable;
import com.nangorblast.player.Player;

/**
 * PowerUp
 *
 * Item bonus yang muncul saat Destructible Block pecah (peluang 30%). Diambil dengan cara berjalan ke tilenya
 * (Player.move() memanggil BombManager.collectPowerUpAt). Ledakan TIDAK menghancurkan power-up.
 * Efeknya permanen dan tetap ada walau player mati lalu respawn.
 */
public class PowerUp extends Entity implements Renderable {
    private PowerUpType type;
    private boolean active = true;

    /**
     * @param position tile tempat power-up berada
     * @param type     jenis power-up
     */
    public PowerUp(Position position, PowerUpType type) {
        // TODO: panggil super(position), lalu simpan type
        super(position);
        this.type = type;
    }

    /**
     * collectBy
     *
     * Constraint: hanya bisa diambil sekali. Jika sudah tidak aktif, tidak melakukan apa-apa.
     *
     * @param p Player yang mengambil
     */
    public void collectBy(Player p) {
        // TODO: jika active: type.applyTo(p), lalu active = false
        if (active){
            type.applyTo(p);
            active = false;
        }
    }

    /**
     * @return true jika belum diambil (BombManager membuang yang tidak aktif)
     */
    public boolean isActive() {
        // TODO: kembalikan active
        return active;
    }

    /**
     * @return jenis power-up
     */
    public PowerUpType getType() {
        // TODO: kembalikan type
        return type;
    }

    /**
     * getSymbol (dari Renderable)
     *
     * @return karakter sesuai jenis power-up (boleh satu huruf per jenis; cocokkan dengan SymbolTheme Dimas)
     */
    @Override
    public char getSymbol() {
        // TODO: kembalikan karakter berdasarkan type
        return switch(type){
            case BOMB_UP -> 'B';
            case FIRE_UP -> 'F';
            case SPEED_UP -> 'S';
            case REMOTE_DETONATOR -> 'R';
            case HEART -> 'H';
        };
    }

    /**
     * getLayer (dari Renderable)
     *
     * @return RenderLayer.POWER_UP
     */
    @Override
    public RenderLayer getLayer() {
        // TODO: kembalikan RenderLayer.POWER_UP
        return RenderLayer.POWER_UP;
    }
}