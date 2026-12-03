package com.nangorblast.common;

public abstract class Entity {
    protected Position position;

    protected Entity(Position position) {
        this.position = position;
    }

    public Position getPosition() {
        return position;
    }
}
