package com.nangorblast.engine;

/** Observer perubahan {@link GameState}. */
@FunctionalInterface
public interface GameStateListener {

    void onStateChanged(GameState from, GameState to);
}
