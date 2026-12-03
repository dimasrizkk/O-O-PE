package com.nangorblast;

import com.nangorblast.common.Position;
import com.nangorblast.common.RenderLayer;
import com.nangorblast.engine.GameConfig;
import com.nangorblast.engine.GameSnapshot;
import com.nangorblast.engine.GameSnapshot.RenderItem;
import com.nangorblast.exception.GameException;
import com.nangorblast.map.GameMap;
import com.nangorblast.map.MapLoader;
import com.nangorblast.map.MapValidator;
import com.nangorblast.ui.gui.SwingRenderer;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.List;

/**
 * Jalanin tampilan GUI. Sekarang masih mode preview map: lava jalan
 * siklusnya, timer turun, karakter muncul di titik spawn.
 * Nanti tinggal diganti pake game loop asli begitu GameEngine udah siap.
 *
 * Kontrol: F fullscreen, P pause, R restart, Esc keluar.
 */
public final class GuiMain {

    private static final String HINT = "Preview map  |  F fullscreen  |  P pause  |  R restart  |  Esc keluar";

    private final GameConfig config;
    private final GameMap map;
    private final SwingRenderer renderer;
    private double remaining;
    private boolean paused;

    private GuiMain(GameConfig config, GameMap map) {
        this.config = config;
        this.map = map;
        this.remaining = config.timerSeconds();
        this.renderer = new SwingRenderer("Nangor Blast - Red Mountain", GameMap.WIDTH, GameMap.HEIGHT);
        renderer.setStatusMessage(HINT);
    }

    public static void main(String[] args) {
        GameConfig config;
        GameMap map;
        try {
            config = GameConfig.load(GameConfig.DEFAULT_PATH);
            map = new MapLoader().load(config.mapFile());
            new MapValidator().validate(map);
        } catch (GameException | IllegalArgumentException e) {
            // config atau map rusak: kasih tau lewat dialog, ga usah buka game
            JOptionPane.showMessageDialog(null, e.getMessage(),
                    "Nangor Blast tidak dapat dimulai", JOptionPane.ERROR_MESSAGE);
            System.exit(1);
            return;
        }
        SwingUtilities.invokeLater(() -> new GuiMain(config, map).start());
    }

    private void start() {
        int frameMillis = config.frameMillis();
        Timer loop = new Timer(frameMillis, e -> tick(frameMillis / 1000.0));
        renderer.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                switch (e.getKeyCode()) {
                    case KeyEvent.VK_ESCAPE -> renderer.close();
                    case KeyEvent.VK_F -> renderer.toggleFullscreen();
                    case KeyEvent.VK_P -> togglePause();
                    case KeyEvent.VK_R -> restart();
                    default -> { }
                }
            }
        });
        renderer.onClose(() -> {
            loop.stop();
            System.exit(0);
        });
        renderer.render(snapshot());
        loop.start();
    }

    private void tick(double dt) {
        if (!paused && remaining > 0) {
            map.updateLava(dt);
            remaining = Math.max(0, remaining - dt);
        }
        renderer.render(snapshot());
    }

    private void togglePause() {
        paused = !paused;
        renderer.setStatusMessage(paused ? "PAUSED  |  tekan P buat lanjut" : HINT);
    }

    private void restart() {
        map.reset();
        remaining = config.timerSeconds();
        paused = false;
        renderer.setStatusMessage(HINT);
    }

    private GameSnapshot snapshot() {
        String[] rows = map.render().split("\n");
        char[][] tiles = new char[GameMap.HEIGHT][];
        for (int y = 0; y < GameMap.HEIGHT; y++) {
            tiles[y] = rows[y].toCharArray();
        }

        // player, enemy, sama boss belum ada objeknya di main, jadi sementara
        // ditaruh di titik spawn dari file map
        List<RenderItem> items = new ArrayList<>();
        addMarkers(items, 'E', RenderLayer.ENEMY);
        addMarkers(items, 'B', RenderLayer.ENEMY);
        addMarkers(items, 'P', RenderLayer.PLAYER);

        GameSnapshot.Hud hud = new GameSnapshot.Hud(3, 0, (int) Math.ceil(remaining),
                "Normal", 0, 1, 1, "Hades 8/8");
        return new GameSnapshot(GameMap.WIDTH, GameMap.HEIGHT, tiles, items, hud);
    }

    private void addMarkers(List<RenderItem> items, char symbol, RenderLayer layer) {
        for (Position p : map.getMarkers(symbol)) {
            items.add(new RenderItem(p, symbol, layer));
        }
    }
}
