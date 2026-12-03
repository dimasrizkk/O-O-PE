package com.nangorblast.ui.gui;

import com.nangorblast.engine.GameSnapshot;
import com.nangorblast.exception.RenderException;
import com.nangorblast.ui.Renderer;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;
import javax.swing.WindowConstants;
import java.awt.Frame;
import java.awt.GraphicsDevice;
import java.awt.event.KeyListener;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.lang.reflect.InvocationTargetException;

/**
 * Renderer versi GUI (Swing). Implement {@link Renderer} yang sama kayak
 * LanternaRenderer, jadi engine bisa pake yang mana aja tanpa diubah.
 *
 * render() boleh dipanggil dari thread game loop, gambarnya sendiri
 * tetap dikerjain di thread Swing (EDT).
 */
public class SwingRenderer implements Renderer, AutoCloseable {

    private JFrame frame;
    private GamePanel panel;
    // true selama lagi ganti mode fullscreen, biar dispose() sementara ga dianggap nutup game
    private volatile boolean switchingMode;

    public SwingRenderer(String title, int mapCols, int mapRows) {
        onEdt(() -> {
            panel = new GamePanel(mapCols, mapRows);
            frame = new JFrame(title);
            frame.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
            frame.setResizable(true);
            frame.setContentPane(panel);
            frame.pack();
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }

    @Override
    public void render(GameSnapshot snapshot) {
        panel.setSnapshot(snapshot);
        // repaint aman dipanggil dari thread mana aja
        panel.repaint();
    }

    @Override
    public void setStatusMessage(String message) {
        panel.setStatus(message);
    }

    /** Input keyboard dari jendela GUI, nanti disambungin ke input game loop. */
    public void addKeyListener(KeyListener listener) {
        SwingUtilities.invokeLater(() -> frame.addKeyListener(listener));
    }

    /** Dipanggil sekali pas jendela ditutup (klik X atau dispose). */
    public void onClose(Runnable action) {
        SwingUtilities.invokeLater(() -> frame.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent e) {
                if (!switchingMode) {
                    action.run();
                }
            }
        }));
    }

    /** Masuk/keluar fullscreen. Kalau OS-nya ga support, jendelanya di-maximize aja. */
    public void toggleFullscreen() {
        SwingUtilities.invokeLater(() -> {
            GraphicsDevice device = frame.getGraphicsConfiguration().getDevice();
            if (!device.isFullScreenSupported()) {
                boolean maximized = (frame.getExtendedState() & Frame.MAXIMIZED_BOTH) != 0;
                frame.setExtendedState(maximized ? Frame.NORMAL : Frame.MAXIMIZED_BOTH);
                return;
            }
            boolean goFull = device.getFullScreenWindow() != frame;
            // setUndecorated cuma bisa dipanggil pas jendelanya ga tampil
            switchingMode = true;
            try {
                if (!goFull) {
                    device.setFullScreenWindow(null);
                }
                frame.dispose();
                frame.setUndecorated(goFull);
                if (goFull) {
                    device.setFullScreenWindow(frame);
                } else {
                    frame.pack();
                    frame.setLocationRelativeTo(null);
                    frame.setVisible(true);
                }
            } finally {
                // event windowClosed dari dispose() datengnya belakangan lewat antrian EDT,
                // jadi flag-nya baru direset setelah event itu lewat
                SwingUtilities.invokeLater(() -> switchingMode = false);
            }
            frame.requestFocus();
        });
    }

    @Override
    public void close() {
        SwingUtilities.invokeLater(() -> frame.dispose());
    }

    private static void onEdt(Runnable action) {
        if (SwingUtilities.isEventDispatchThread()) {
            action.run();
            return;
        }
        try {
            SwingUtilities.invokeAndWait(action);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RenderException("Jendela GUI batal dibuka", e);
        } catch (InvocationTargetException e) {
            throw new RenderException("Jendela GUI gagal dibuka", e.getCause());
        }
    }
}
