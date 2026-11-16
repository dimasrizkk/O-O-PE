package com.nangorblast.common;

/**
 * Objek yang dapat ditampilkan renderer. Renderer hanya bergantung pada
 * interface ini, bukan pada kelas konkret (Player, Enemy, Bomb, ...).
 */
public interface Renderable {

    Position getPosition();

    /** Simbol satu karakter sesuai legenda F07.2, misal 'P', 'E', 'B', '*'. */
    char getSymbol();

    RenderLayer getLayer();
}
