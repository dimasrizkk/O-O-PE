package com.nangorblast.engine.input;

import com.googlecode.lanterna.input.KeyStroke;
import com.nangorblast.common.Direction;
import com.nangorblast.engine.GameConfig;
import org.junit.jupiter.api.Test;

import java.util.concurrent.BlockingQueue;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class InputThreadTest {

    @Test
    void keysBecomeQueuedCommands() throws InterruptedException {
        ConcurrentLinkedQueue<KeyStroke> pressed = new ConcurrentLinkedQueue<>();
        pressed.add(new KeyStroke('s', false, false));
        pressed.add(new KeyStroke('z', false, false)); // tidak dipakai, diabaikan
        pressed.add(new KeyStroke('b', false, false));
        BlockingQueue<Command> queue = new LinkedBlockingQueue<>();

        InputThread input = new InputThread(pressed::poll, new KeyBindings(GameConfig.defaults()), queue);
        input.start();
        try {
            assertEquals(new MoveCommand(Direction.DOWN), queue.poll(1, TimeUnit.SECONDS));
            assertEquals(new PlaceBombCommand(), queue.poll(1, TimeUnit.SECONDS));
        } finally {
            input.stop();
        }

        pressed.add(new KeyStroke('w', false, false));
        assertNull(queue.poll(50, TimeUnit.MILLISECONDS)); // sudah berhenti membaca
    }
}
