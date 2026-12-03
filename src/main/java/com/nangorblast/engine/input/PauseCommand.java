package com.nangorblast.engine.input;

import com.nangorblast.engine.GameContext;
import com.nangorblast.engine.GameState;

/**
 * Pause (F09.5): PLAYING -&gt; PAUSED. Game loop melihat perubahan state ini,
 * berhenti mengirim frame, dan membekukan clock.
 */
public record PauseCommand() implements Command {

    @Override
    public void execute(GameContext ctx) {
        if (ctx.getStateManager().is(GameState.PLAYING)) {
            ctx.getStateManager().transitionTo(GameState.PAUSED);
        }
    }
}
