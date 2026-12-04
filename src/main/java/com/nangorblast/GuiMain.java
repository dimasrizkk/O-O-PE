package com.nangorblast;

import com.googlecode.lanterna.input.KeyStroke;
import com.googlecode.lanterna.input.KeyType;
import com.nangorblast.enemy.DifficultyStrategy;
import com.nangorblast.engine.GameConfig;
import com.nangorblast.engine.GameContext;
import com.nangorblast.engine.GameState;
import com.nangorblast.engine.input.Command;
import com.nangorblast.engine.input.GameAction;
import com.nangorblast.engine.input.InputThread;
import com.nangorblast.engine.input.KeyBindings;
import com.nangorblast.engine.loop.BombMapTask;
import com.nangorblast.engine.loop.EnemyTask;
import com.nangorblast.engine.loop.GameClock;
import com.nangorblast.engine.loop.GameLoop;
import com.nangorblast.engine.loop.PlayerActionTask;
import com.nangorblast.engine.rules.GameInitializer;
import com.nangorblast.engine.rules.GameOverChecker;
import com.nangorblast.exception.GameException;
import com.nangorblast.map.GameMap;
import com.nangorblast.ui.gui.SwingRenderer;
import com.nangorblast.ui.screen.HowToPlayScreen;
import com.nangorblast.ui.screen.MainMenuScreen;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.swing.JOptionPane;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.Queue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;

/**
 * Versi GUI dari Nangor Blast. Game loop, aturan main, sama key bindingnya
 * sama persis kayak versi CLI (GameEngine), bedanya cuma tombol dibaca dari
 * jendela Swing dan tampilannya digambar SwingRenderer.
 */
public final class GuiMain {

    private static final Logger log = LoggerFactory.getLogger(GuiMain.class);

    private final GameConfig config;
    private final SwingRenderer renderer;
    private final GameContext context = new GameContext();
    private final GameInitializer initializer;
    private final KeyBindings keyBindings;
    private final Queue<KeyStroke> keys = new ConcurrentLinkedQueue<>();

    private GuiMain(GameConfig config) {
        this.config = config;
        this.initializer = new GameInitializer(config.mapFile(), config.timerSeconds());
        this.keyBindings = new KeyBindings(config);
        this.renderer = new SwingRenderer("Nangor Blast - Red Mountain", GameMap.WIDTH, GameMap.HEIGHT);
        renderer.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                onKey(e);
            }
        });
        renderer.onClose(() -> System.exit(0));
    }

    public static void main(String[] args) {
        GameConfig config;
        try {
            config = GameConfig.load(GameConfig.DEFAULT_PATH);
        } catch (GameException e) {
            JOptionPane.showMessageDialog(null, e.getMessage(),
                    "Nangor Blast tidak dapat dimulai", JOptionPane.ERROR_MESSAGE);
            System.exit(1);
            return;
        }
        GuiMain gui = new GuiMain(config);
        Thread game = new Thread(gui::run, "gui-game");
        game.start();
    }

    private void onKey(KeyEvent e) {
        if (e.getKeyCode() == KeyEvent.VK_F) {
            renderer.toggleFullscreen();
            return;
        }
        if (e.getKeyCode() == KeyEvent.VK_M) {
            renderer.toggleMute();
            return;
        }
        if (e.getKeyCode() == KeyEvent.VK_ESCAPE) {
            keys.offer(new KeyStroke(KeyType.Escape));
        } else if (e.getKeyCode() == KeyEvent.VK_ENTER) {
            keys.offer(new KeyStroke(KeyType.Enter));
        } else if (e.getKeyCode() == KeyEvent.VK_UP) {
            keys.offer(new KeyStroke(KeyType.ArrowUp));
        } else if (e.getKeyCode() == KeyEvent.VK_DOWN) {
            keys.offer(new KeyStroke(KeyType.ArrowDown));
        } else if (e.getKeyChar() != KeyEvent.CHAR_UNDEFINED && Character.isLetterOrDigit(e.getKeyChar())) {
            keys.offer(new KeyStroke(e.getKeyChar(), false, false));
        }
    }

    private void run() {
        while (true) {
            switch (mainMenu()) {
                case START -> startGame();
                case HOW_TO_PLAY -> howToPlay();
                case EXIT -> {
                    renderer.close();
                    return;
                }
            }
        }
    }

    private MainMenuScreen.Choice mainMenu() {
        MainMenuScreen.Choice[] choices = MainMenuScreen.Choice.values();
        int totalOptions = choices.length + 1; // +1 untuk tombol DIFFICULTY di urutan ke-4
        int selected = 0;
        renderer.setBanner(null, null);
        renderer.setStatusMessage("W/S atau panah buat milih | Enter pilih | bisa tekan 1, 2, 3, 4 | M suara");

        while (true) {
            DifficultyStrategy.Level currentDiff = (DifficultyStrategy.Level) context.getDifficulty();
            List<String> labels = new ArrayList<>(totalOptions);
            for (MainMenuScreen.Choice choice : choices) {
                labels.add(choice.label());
            }
            labels.add("LEVEL: " + currentDiff.name());

            renderer.showMenu(labels, selected);
            KeyStroke key = waitKey();
            switch (key.getKeyType()) {
                case Enter -> {
                    renderer.playSelect();
                    if (selected < choices.length) {
                        return choices[selected];
                    }
                    context.setDifficulty(currentDiff.next());
                }
                case ArrowUp -> selected = (selected + totalOptions - 1) % totalOptions;
                case ArrowDown -> selected = (selected + 1) % totalOptions;
                case Character -> {
                    char c = Character.toUpperCase(key.getCharacter());
                    if (c == 'W') {
                        selected = (selected + totalOptions - 1) % totalOptions;
                    } else if (c == 'S') {
                        selected = (selected + 1) % totalOptions;
                    } else if (c == '4') {
                        selected = choices.length;
                        context.setDifficulty(currentDiff.next());
                        renderer.playSelect();
                    }
                    for (MainMenuScreen.Choice choice : choices) {
                        if (choice.key() == c) {
                            renderer.playSelect();
                            return choice;
                        }
                    }
                }
                default -> { }
            }
        }
    }

    private void howToPlay() {
        renderer.showPage(new HowToPlayScreen(config).buildLines());
        renderer.setStatusMessage("Tekan tombol apa saja buat balik ke menu");
        waitKey();
    }

    private void startGame() {
        while (true) {
            try {
                initializer.initialize(context);
            } catch (GameException e) {
                log.error("Inisialisasi gagal", e);
                JOptionPane.showMessageDialog(null, e.getMessage(),
                        "Permainan tidak dapat dimulai", JOptionPane.ERROR_MESSAGE);
                return;
            }
            renderer.showGame();
            GameState end = playUntilGameOver();
            if (end == null || !askPlayAgain(end)) {
                return;
            }
        }
    }

    private GameState playUntilGameOver() {
        BlockingQueue<Command> commands = new LinkedBlockingQueue<>();
        InputThread input = new InputThread(keys::poll, keyBindings, commands);
        char pauseKey = config.keyFor(GameAction.PAUSE);

        try (GameLoop loop = new GameLoop(context, renderer, new GameOverChecker(), new GameClock(),
                config.frameMillis(),
                List.of(new EnemyTask(), new PlayerActionTask(commands), new BombMapTask()))) {
            while (true) {
                renderer.setBanner(null, null);
                renderer.setStatusMessage("WASD gerak | B bomb | N/E ganti bomb | Q ledakin remote | "
                        + config.keyFor(GameAction.KICK) + "+WASD tendang | "
                        + pauseKey + " pause | F fullscreen | M suara");
                keys.clear();
                commands.clear();
                input.start();
                GameState state;
                try {
                    state = loop.run();
                } finally {
                    input.stop();
                    commands.clear();
                }
                if (state.isGameOver()) {
                    return state;
                }
                if (!handlePause(pauseKey)) {
                    return null;
                }
            }
        }
    }

    private boolean handlePause(char pauseKey) {
        renderer.setBanner("PAUSE", pauseKey + " LANJUT   R RESTART   ESC KE MENU");
        renderer.setStatusMessage("Permainan dijeda");
        while (true) {
            KeyStroke key = waitKey();
            if (key.getKeyType() == KeyType.Escape) {
                context.getStateManager().transitionTo(GameState.MENU);
                return false;
            }
            if (key.getKeyType() != KeyType.Character) {
                continue;
            }
            char c = Character.toUpperCase(key.getCharacter());
            if (c == Character.toUpperCase(pauseKey)) {
                context.getStateManager().transitionTo(GameState.PLAYING);
                return true;
            }
            if (c == 'R') {
                initializer.restart(context);
                return true;
            }
        }
    }

    private boolean askPlayAgain(GameState end) {
        int score = context.withLockGet(context::getScore);
        int seconds = context.withLockGet(() -> (int) Math.ceil(context.getRemainingTime()));
        log.info("Permainan selesai: {}, skor {}", end, score);
        renderer.setBanner(end == GameState.WIN ? "MENANG" : "KALAH",
                "SKOR " + score + "   SISA " + seconds + " DETIK");
        renderer.setStatusMessage("Enter main lagi | Esc balik ke menu");
        context.getStateManager().transitionTo(GameState.MENU);
        while (true) {
            KeyStroke key = waitKey();
            if (key.getKeyType() == KeyType.Escape) {
                return false;
            }
            if (key.getKeyType() == KeyType.Enter) {
                return true;
            }
        }
    }

    private KeyStroke waitKey() {
        keys.clear();
        while (true) {
            KeyStroke key = keys.poll();
            if (key != null) {
                return key;
            }   
            try {
                TimeUnit.MILLISECONDS.sleep(20);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return new KeyStroke(KeyType.Escape);
            }
        }
    }
}