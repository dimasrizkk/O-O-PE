package com.nangorblast.ui;

import com.nangorblast.engine.GameSnapshot;

/**
 * Tampilan permainan. Engine hanya bergantung pada interface ini (DIP),
 * sehingga renderer terminal dapat diganti GUI tanpa mengubah engine.
 */
public interface Renderer {

    /**
     * Menggambar satu frame (PRINT MAP pada flowchart F09.3).
     *
     * @throws com.nangorblast.exception.RenderException jika gagal menggambar
     */
    void render(GameSnapshot snapshot);

    /** Pesan satu baris di bawah map untuk frame berikutnya; null atau "" untuk menghapus. */
    void setStatusMessage(String message);
}
