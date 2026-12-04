package com.nangorblast.common;

/**
 * Urutan gambar pada satu tile: layer yang lebih belakang di enum
 * digambar di atas layer sebelumnya.
 */
public enum RenderLayer {
    TILE,
    BLOCK,
    POWER_UP,
    BOMB,
    BOSS_ATTACK,
    ENEMY,
    PLAYER,
    EXPLOSION,
    WARNING
}