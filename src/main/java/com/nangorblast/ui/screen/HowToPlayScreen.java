package com.nangorblast.ui.screen;

import com.nangorblast.engine.GameConfig;
import com.nangorblast.engine.input.GameAction;
import com.nangorblast.ui.ScreenManager;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/** Petunjuk permainan, tujuan, dan daftar kontrol (F09.1.1). */
public class HowToPlayScreen implements UiScreen<Void> {

    private final GameConfig config;

    public HowToPlayScreen(GameConfig config) {
        this.config = config;
    }

    @Override
    public Void show(ScreenManager screen) throws IOException {
        screen.showAndWait(buildLines(), "Tekan tombol apa saja untuk kembali ke menu.");
        return null;
    }

    public List<String> buildLines() {
        List<String> lines = new ArrayList<>();
        lines.add("# CARA BERMAIN");
        lines.add("");
        lines.add("# Tujuan");
        lines.add("  Kalahkan 5 Normal Enemy dan boss Hades, lalu capai pintu keluar (X)");
        lines.add("  sebelum waktu " + config.timerSeconds() + " detik habis. Nyawa awal 3, maksimum 5.");
        lines.add("");
        lines.add("# Kontrol");
        for (GameAction action : GameAction.values()) {
            lines.add("  " + config.keyFor(action) + "  " + action.description());
        }
        lines.add("");
        lines.add("# Bomb");
        lines.add("  Normal (o)  meledak 3 detik, jangkauan = blast range");
        lines.add("  Pumped (O)  meledak 4,5 detik, jangkauan +2, menghancurkan Reinforced Block");
        lines.add("  Remote (@)  diledakkan manual, butuh Power-Up Remote Detonator");
        lines.add("");
        lines.add("# Red Mountain");
        lines.add("  Lava (H): DORMANT 3 detik -> WARNING 1 detik -> ERUPTING.");
        lines.add("  Berdiri di lava saat ERUPTING = kehilangan 1 nyawa.");
        lines.add("  Hades rentan sesaat setelah Heavy Punch dan Spin Attack.");
        return lines;
    }
}
