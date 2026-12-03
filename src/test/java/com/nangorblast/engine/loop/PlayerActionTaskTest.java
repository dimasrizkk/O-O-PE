package com.nangorblast.engine.loop;

import com.nangorblast.engine.GameContext;
import com.nangorblast.engine.GameState;
import com.nangorblast.engine.input.Command;
import com.nangorblast.engine.input.PauseCommand;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PlayerActionTaskTest {

    private final GameContext ctx = new GameContext();
    private final BlockingQueue<Command> queue = new LinkedBlockingQueue<>();
    private final PlayerActionTask task = new PlayerActionTask(queue);
    private final List<String> executed = new ArrayList<>();

    @Test
    void executesQueuedCommandsInOrder() {
        ctx.getStateManager().transitionTo(GameState.PLAYING);
        queue.add(c -> executed.add("satu"));
        queue.add(c -> executed.add("dua"));

        task.runFrame(0.05, ctx);

        assertEquals(List.of("satu", "dua"), executed);
        assertTrue(queue.isEmpty());
    }

    @Test
    void commandsAfterPauseAreDropped() {
        ctx.getStateManager().transitionTo(GameState.PLAYING);
        queue.add(new PauseCommand());
        queue.add(c -> executed.add("setelah pause"));

        task.runFrame(0.05, ctx);

        assertEquals(GameState.PAUSED, ctx.getGameState());
        assertTrue(executed.isEmpty());
        assertTrue(queue.isEmpty());
    }
}
