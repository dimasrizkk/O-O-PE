package com.nangorblast.engine.loop;

import com.nangorblast.engine.GameContext;
import com.nangorblast.engine.GameState;
import com.nangorblast.engine.input.Command;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.BlockingQueue;

/**
 * Cabang Player Action pada flowchart F09.3: menjalankan semua
 * {@link Command} yang dikumpulkan {@code InputThread} sejak frame sebelumnya.
 */
public class PlayerActionTask implements FrameTask {

    public static final String THREAD_NAME = "player-action";

    private final BlockingQueue<Command> queue;

    public PlayerActionTask(BlockingQueue<Command> queue) {
        this.queue = queue;
    }

    @Override
    public String threadName() {
        return THREAD_NAME;
    }

    @Override
    public void runFrame(double dtSeconds, GameContext ctx) {
        List<Command> commands = new ArrayList<>();
        queue.drainTo(commands);
        ctx.withLock(() -> {
            // Animasi pose kick (B02) tetap berjalan walau frame ini tidak ada tombol.
            ctx.tickKickPose(dtSeconds);
            for (Command command : commands) {
                // Tombol setelah pause di frame yang sama diabaikan.
                if (!ctx.getStateManager().is(GameState.PLAYING)) {
                    return;
                }
                command.execute(ctx);
            }
        });
    }
}
