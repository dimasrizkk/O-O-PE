package com.nangorblast.common;

/**
 * Koordinat tile pada grid map (0-based). x = kolom, y = baris.
 * Immutable, jadi aman dibagikan antar-thread.
 */
public record Position(int x, int y) {

    public Position translate(Direction direction) {
        return translate(direction, 1);
    }

    public Position translate(Direction direction, int steps) {
        return new Position(x + direction.dx() * steps, y + direction.dy() * steps);
    }

    public int manhattan(Position other) {
        return Math.abs(x - other.x) + Math.abs(y - other.y);
    }

    public boolean isInside(int width, int height) {
        return x >= 0 && x < width && y >= 0 && y < height;
    }
}
