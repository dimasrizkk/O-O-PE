package model.map;

import model.Position;

public class LavaTile extends Tile {
    private volatile LavaState state = LavaState.DORMANT;

    public LavaTile(Position position) {
        super(position);
    }

    public LavaState getState() { return state; }
    public void setState(LavaState state) { this.state = state; }

    public boolean isDangerous() {
        return state == LavaState.ERUPTING;
    }

    @Override public boolean isWalkable() { return true; }
    @Override public boolean blocksExplosion() { return false; }

    @Override
    public char getSymbol() {
        return switch (state) {
            case DORMANT -> 'H';
            case WARNING -> '!';
            case ERUPTING -> '^';
        };
    }
}
