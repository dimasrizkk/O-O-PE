package com.nangorblast.enemy;

import com.nangorblast.common.Damageable;
import com.nangorblast.common.Direction;
import com.nangorblast.common.Position;
import com.nangorblast.common.RenderLayer;
import com.nangorblast.common.Renderable;
import com.nangorblast.common.Tickable;
import com.nangorblast.engine.GameContext;
import com.nangorblast.map.GameMap;

public abstract class Enemy implements Renderable, Tickable, Damageable {
    protected Position position;
    protected int health;
    protected double speed;
    protected final int scoreValue;
    protected boolean active;
    protected double moveAccumulator;

    protected Enemy(Position position, int health, double speed, int scoreValue) {
        this.position = position;
        this.health = health;
        this.speed = speed;
        this.scoreValue = scoreValue;
        this.active = true;
        this.moveAccumulator = 0.0;
    }

    public abstract void takeDamage(int amount);

    public boolean isAlive() {
        return active && health > 0;
    }

    protected boolean canMoveTo(Position target, GameMap map) {
        if (map == null || target == null) {
            return false;
        }
        return map.isWalkable(target);
    }

    protected boolean tryStep(Direction dir, GameMap map) {
        if (dir == null) {
            return false;
        }
        Position next = position.translate(dir);
        if (canMoveTo(next, map)) {
            this.position = next;
            return true;
        }
        return false;
    }

    @Override
    public Position getPosition() {
        return position;
    }

    public void setPosition(Position position) {
        this.position = position;
    }

    public int getHealth() {
        return health;
    }

    public double getSpeed() {
        return speed;
    }

    public int getScoreValue() {
        return scoreValue;
    }

    public boolean isActive() {
        return active;
    }

    @Override
    public RenderLayer getLayer() {
        return RenderLayer.ENEMY;
    }
}