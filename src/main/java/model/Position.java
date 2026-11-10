package model;

public record Position(int row, int col) {
    public Position move(Direction d) {
        return new Position(row + d.dRow, col + d.dCol);
    }
}
