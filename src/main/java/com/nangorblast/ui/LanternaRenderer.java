package com.nangorblast.ui;

import com.googlecode.lanterna.SGR;
import com.googlecode.lanterna.TextColor.ANSI;
import com.googlecode.lanterna.graphics.TextGraphics;
import com.nangorblast.common.RenderLayer;
import com.nangorblast.engine.GameSnapshot;
import com.nangorblast.engine.GameSnapshot.RenderItem;
import com.nangorblast.exception.RenderException;

import java.io.IOException;
import java.util.Comparator;

/**
 * Renderer terminal berbasis Lanterna. Setiap tile digambar selebar 2 kolom
 * agar grid terlihat proporsional.
 */
public class LanternaRenderer implements Renderer {

    private static final int ORIGIN_X = 2;
    private static final int ORIGIN_Y = 3;
    private static final int CELL_WIDTH = 2;
    private static final int HUD_GAP = 4;

    private final ScreenManager screen;
    private final HudRenderer hudRenderer = new HudRenderer();
    private final String title;
    private volatile String statusMessage = "";

    public LanternaRenderer(ScreenManager screen, String title) {
        this.screen = screen;
        this.title = title;
    }

    @Override
    public void render(GameSnapshot snapshot) {
        screen.clear();
        TextGraphics tg = screen.graphics();

        tg.setForegroundColor(ANSI.YELLOW_BRIGHT);
        tg.enableModifiers(SGR.BOLD);
        tg.putString(ORIGIN_X, 1, title);
        tg.disableModifiers(SGR.BOLD);

        for (int y = 0; y < snapshot.height(); y++) {
            for (int x = 0; x < snapshot.width(); x++) {
                drawCell(tg, x, y, snapshot.tileAt(x, y));
            }
        }
        snapshot.items().stream()
                .sorted(Comparator.comparing(RenderItem::layer))
                .forEach(item -> {
                    if (item.layer() == RenderLayer.BOSS_ATTACK) {
                        drawBossAttackCell(tg, item.position().x(), item.position().y());
                    } else {
                        drawCell(tg, item.position().x(), item.position().y(), item.symbol());
                    }
                });

        int hudX = ORIGIN_X + snapshot.width() * CELL_WIDTH + HUD_GAP;
        hudRenderer.draw(tg, hudX, ORIGIN_Y, snapshot.hud());

        String message = statusMessage;
        if (!message.isEmpty()) {
            tg.setBackgroundColor(ANSI.BLACK);
            tg.setForegroundColor(ANSI.WHITE_BRIGHT);
            int messageRow = ORIGIN_Y + Math.max(snapshot.height(), HudRenderer.HEIGHT) + 1;
            tg.putString(ORIGIN_X, messageRow, message);
        }

        try {
            screen.refresh();
        } catch (IOException e) {
            throw new RenderException("Gagal menggambar layar", e);
        }
    }

    @Override
    public void setStatusMessage(String message) {
        statusMessage = message == null ? "" : message;
    }

    private void drawBossAttackCell(TextGraphics tg, int x, int y) {
        tg.setForegroundColor(ANSI.YELLOW_BRIGHT);
        tg.setBackgroundColor(ANSI.RED_BRIGHT);
        int column = ORIGIN_X + x * CELL_WIDTH;
        int row = ORIGIN_Y + y;
        tg.setCharacter(column, row, ' ');
        tg.setCharacter(column + 1, row, ' ');
    }

    private void drawCell(TextGraphics tg, int x, int y, char symbol) {
        SymbolTheme.Style style = SymbolTheme.styleFor(symbol);
        tg.setForegroundColor(style.foreground());
        tg.setBackgroundColor(style.background());
        if (style.bold()) {
            tg.enableModifiers(SGR.BOLD);
        }
        int column = ORIGIN_X + x * CELL_WIDTH;
        int row = ORIGIN_Y + y;
        tg.setCharacter(column, row, symbol);
        tg.setCharacter(column + 1, row, ' ');
        tg.disableModifiers(SGR.BOLD);
    }
}