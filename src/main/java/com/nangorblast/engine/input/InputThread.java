package com.nangorblast.engine.input;

import com.googlecode.lanterna.input.KeyStroke;
import com.googlecode.lanterna.input.KeyType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.TimeUnit;

/**
 * Thread {@code input-thread}: membaca keyboard secara real-time selama PLAYING,
 * mengubah tombol menjadi {@link Command}, lalu memasukkannya ke antrean.
 * Thread ini tidak menyentuh state dunia sama sekali.
 *
 * <p>Dijalankan saat game loop berjalan dan dihentikan sebelum layar lain
 * (pause, game over) membaca keyboard, supaya tidak ada dua pembaca tombol.
 */
public class InputThread {

    public static final String THREAD_NAME = "input-thread";

    private static final Logger log = LoggerFactory.getLogger(InputThread.class);
    private static final long IDLE_MILLIS = 5;

    /** Sumber tombol tanpa menunggu, misal {@code screen::pollKey}. */
    @FunctionalInterface
    public interface KeySource {
        KeyStroke poll() throws IOException;
    }

    private final KeySource keys;
    private final KeyBindings bindings;
    private final BlockingQueue<Command> queue;
    private volatile boolean running;
    private Thread thread;

    public InputThread(KeySource keys, KeyBindings bindings, BlockingQueue<Command> queue) {
        this.keys = keys;
        this.bindings = bindings;
        this.queue = queue;
    }

    public synchronized void start() {
        if (thread != null) {
            return;
        }
        running = true;
        thread = new Thread(this::readLoop, THREAD_NAME);
        thread.setDaemon(true);
        thread.start();
    }

    /** Menghentikan thread dan menunggu sampai benar-benar berhenti. */
    public synchronized void stop() {
        if (thread == null) {
            return;
        }
        running = false;
        thread.interrupt();
        try {
            thread.join(1000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        thread = null;
    }

    private void readLoop() {
        log.debug("Input thread mulai");
        while (running) {
            try {
                KeyStroke key = keys.poll();
                if (key == null) {
                    TimeUnit.MILLISECONDS.sleep(IDLE_MILLIS);
                    continue;
                }
                if (key.getKeyType() == KeyType.EOF) {
                    // Jendela terminal ditutup: anggap pause supaya loop berhenti dengan rapi.
                    queue.offer(new PauseCommand());
                    break;
                }
                bindings.commandFor(key).ifPresent(queue::offer);
            } catch (InterruptedException e) {
                break;
            } catch (IOException e) {
                log.error("Gagal membaca keyboard", e);
                queue.offer(new PauseCommand());
                break;
            }
        }
        log.debug("Input thread berhenti");
    }
}
