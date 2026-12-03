package com.nangorblast.powerup;

import com.nangorblast.common.Entity;
import com.nangorblast.common.Position;
import com.nangorblast.common.RenderLayer;
import com.nangorblast.common.Renderable;
import com.nangorblast.player.Player;

public class PowerUp extends Entity implements Renderable {
    private PowerUpType type;
    private boolean active = true;

    public PowerUp(Position position, PowerUpType type) {
        super(position);
        this.type = type;
    }

    public void collectBy(Player p) {
        if (active){
            type.applyTo(p);
            active = false;
        }
    }

    public boolean isActive() {
        return active;
    }

    public PowerUpType getType() {
        return type;
    }

    @Override
    public char getSymbol() {
        return switch(type){
            case BOMB_UP -> 'B';
            case FIRE_UP -> 'F';
            case SPEED_UP -> 'S';
            case REMOTE_DETONATOR -> 'R';
            case HEART -> 'H';
        };
    }

    @Override
    public RenderLayer getLayer() {
        return RenderLayer.POWER_UP;
    }
}