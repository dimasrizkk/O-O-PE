package com.nangorblast.ui.screen;

import com.nangorblast.ui.ScreenManager;

import java.io.IOException;

/**
 * Satu layar non-gameplay (menu, petunjuk, pause, game over).
 *
 * @param <R> hasil yang dikembalikan layar, misal pilihan menu; {@link Void} jika tidak ada
 */
@FunctionalInterface
public interface UiScreen<R> {

    R show(ScreenManager screen) throws IOException;
}
