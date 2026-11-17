package com.nangorblast.map.lava;

import com.nangorblast.map.LavaState;

/** Satu fase dalam siklus Lava (pola State). */
public interface LavaPhase {
    LavaState type();
    double duration();
    LavaPhase next();
    char symbol();
    boolean isDangerous();
}
