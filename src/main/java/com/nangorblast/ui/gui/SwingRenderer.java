package com.nangorblast.ui.gui;

import com.nangorblast.common.RenderLayer;
import com.nangorblast.engine.GameSnapshot;
import com.nangorblast.exception.RenderException;
import com.nangorblast.ui.Renderer;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.WindowConstants;
import java.awt.Frame;
import java.awt.GraphicsDevice;
import java.awt.event.KeyListener;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.lang.reflect.InvocationTargetException;
import java.util.List;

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
    private final SoundFx sound = new SoundFx();
    // dipake buat nebak kejadian dari dua snapshot berurutan (bomb baru, ledakan, kena damage)
    private GameSnapshot lastSnapshot;
    private int lastMenuSelected = -1;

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
            // biar animasi latar tetap jalan walau game lagi ga ngirim frame (menu, pause)
            new Timer(60, e -> panel.repaint()).start();
        });
    }

    @Override
    public void render(GameSnapshot snapshot) {
        playEventSounds(lastSnapshot, snapshot);
        lastSnapshot = snapshot;
        panel.setSnapshot(snapshot);
        // repaint aman dipanggil dari thread mana aja
        panel.repaint();
    }

    @Override
    public void setStatusMessage(String message) {
        panel.setStatus(message);
        panel.repaint();
    }

    /** Balik ke tampilan map game. */
    public void showGame() {
        lastSnapshot = null;
        lastMenuSelected = -1;
        sound.playMusic(SoundFx.Music.GAME);
        panel.showGame();
        panel.repaint();
    }

    /** Menu utama, selected itu index pilihan yang lagi disorot. */
    public void showMenu(List<String> options, int selected) {
        if (lastMenuSelected >= 0 && selected != lastMenuSelected) {
            sound.play(SoundFx.Sfx.MENU);
        }
        lastMenuSelected = selected;
        sound.playMusic(SoundFx.Music.MENU);
        panel.showMenu(options, selected);
        panel.repaint();
    }

    /** Halaman teks satu layar, baris yang diawali "# " jadi judul. */
    public void showPage(List<String> lines) {
        panel.showPage(lines);
        panel.repaint();
    }

    /** Tulisan gede di tengah map, misal PAUSE atau MENANG. title null buat ngilangin. */
    public void setBanner(String title, String subtitle) {
        if ("MENANG".equals(title)) {
            sound.stopMusic();
            sound.play(SoundFx.Sfx.WIN);
        } else if ("KALAH".equals(title)) {
            sound.stopMusic();
            sound.play(SoundFx.Sfx.LOSE);
        }
        panel.setBanner(title, subtitle);
        panel.repaint();
    }

    /** Bunyi konfirmasi, misal pas milih menu. */
    public void playSelect() {
        sound.play(SoundFx.Sfx.SELECT);
    }

    /** Nyalain/matiin suara, hasilnya true kalau sekarang lagi mute. */
    public boolean toggleMute() {
        return sound.toggleMute();
    }

    private void playEventSounds(GameSnapshot before, GameSnapshot now) {
        if (before == null) {
            return;
        }
        if (now.hud().lives() < before.hud().lives()) {
            sound.play(SoundFx.Sfx.HURT);
        }
        if (count(now, RenderLayer.EXPLOSION) > count(before, RenderLayer.EXPLOSION)) {
            sound.play(SoundFx.Sfx.BOOM);
        } else if (count(now, RenderLayer.BOMB) > count(before, RenderLayer.BOMB)) {
            sound.play(SoundFx.Sfx.PLACE);
        }
        if (countTiles(now, '^') > 0 && countTiles(before, '^') == 0) {
            sound.play(SoundFx.Sfx.ERUPT);
        }
        // kotak warning Hades muncul = lagi ngincer, ilang = jurusnya keluar
        long warnBefore = count(before, RenderLayer.WARNING);
        long warnNow = count(now, RenderLayer.WARNING);
        if (warnNow > 0 && warnBefore == 0) {
            sound.play(SoundFx.Sfx.CHARGE);
        } else if (warnNow == 0 && warnBefore > 0) {
            sound.play(SoundFx.Sfx.SLAM);
        }
    }

    private static long count(GameSnapshot snap, RenderLayer layer) {
        return snap.items().stream().filter(item -> item.layer() == layer).count();
    }

    private static int countTiles(GameSnapshot snap, char symbol) {
        int n = 0;
        for (int y = 0; y < snap.height(); y++) {
            for (int x = 0; x < snap.width(); x++) {
                if (snap.tileAt(x, y) == symbol) {
                    n++;
                }
            }
        }
        return n;
    }

    /** Input keyboard dari jendela GUI, diterusin ke InputThread lewat GuiMain. */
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

    /** Masuk/keluar fullscreen. Kalau OSnya ga support, jendelanya dimaximize aja. */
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
                // jadi flagnya baru direset setelah event itu lewat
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
