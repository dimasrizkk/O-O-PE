package com.nangorblast.ui.gui;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.LineUnavailableException;
import java.util.EnumMap;
import java.util.Map;
import java.util.Random;

/**
 * Efek suara gaya 8 bit. Semua bunyinya dibikin dari gelombang kotak sama noise
 * pas program jalan, jadi ga perlu file audio. Kalau laptopnya ga punya
 * output suara, game tetap jalan cuma tanpa bunyi.
 */
public final class SoundFx {

    public enum Sfx { MENU, SELECT, PLACE, BOOM, HURT, ERUPT, WIN, LOSE, CHARGE, SLAM }

    /** Backsound yang muter terus. */
    public enum Music { MENU, GAME }

    private static final Logger log = LoggerFactory.getLogger(SoundFx.class);
    private static final float RATE = 22050f;
    private static final double VOLUME = 0.25;

    private static final double MUSIC_VOLUME = 0.11;

    private final Map<Sfx, Clip> clips = new EnumMap<>(Sfx.class);
    private final Map<Music, Clip> tracks = new EnumMap<>(Music.class);
    private volatile boolean muted;
    private Music current;

    SoundFx() {
        try {
            AudioFormat format = new AudioFormat(RATE, 16, 1, true, false);
            for (Sfx sfx : Sfx.values()) {
                byte[] pcm = toPcm(generate(sfx), VOLUME);
                Clip clip = AudioSystem.getClip();
                clip.open(format, pcm, 0, pcm.length);
                clips.put(sfx, clip);
            }
            for (Music music : Music.values()) {
                byte[] pcm = toPcm(compose(music), MUSIC_VOLUME);
                Clip clip = AudioSystem.getClip();
                clip.open(format, pcm, 0, pcm.length);
                tracks.put(music, clip);
            }
        } catch (LineUnavailableException | IllegalArgumentException | SecurityException e) {
            log.warn("Suara dimatiin, output audio ga tersedia: {}", e.getMessage());
            clips.clear();
            tracks.clear();
        }
    }

    void play(Sfx sfx) {
        Clip clip = clips.get(sfx);
        if (clip == null || muted) {
            return;
        }
        clip.stop();
        clip.setFramePosition(0);
        clip.start();
    }

    /** Ganti backsound. Kalau yang diminta udah muter, dibiarin aja biar ga ngulang dari awal. */
    synchronized void playMusic(Music music) {
        if (music == current) {
            return;
        }
        stopMusic();
        current = music;
        Clip clip = tracks.get(music);
        if (clip != null && !muted) {
            clip.setFramePosition(0);
            clip.loop(Clip.LOOP_CONTINUOUSLY);
        }
    }

    synchronized void stopMusic() {
        if (current != null && tracks.get(current) != null) {
            tracks.get(current).stop();
        }
        current = null;
    }

    synchronized boolean toggleMute() {
        muted = !muted;
        Clip clip = current == null ? null : tracks.get(current);
        if (clip != null) {
            if (muted) {
                clip.stop();
            } else {
                clip.loop(Clip.LOOP_CONTINUOUSLY);
            }
        }
        return muted;
    }

    private static double[] generate(Sfx sfx) {
        return switch (sfx) {
            case MENU -> tone(new double[] {880}, 0.04);
            case SELECT -> tone(new double[] {660, 990}, 0.06);
            case PLACE -> tone(new double[] {220, 180}, 0.05);
            case BOOM -> noise(0.45, 0.6);
            case HURT -> sweep(700, 180, 0.22);
            case ERUPT -> noise(0.7, 0.15);
            case WIN -> tone(new double[] {523, 659, 784, 1047}, 0.12);
            case LOSE -> tone(new double[] {392, 330, 262, 196}, 0.16);
            case CHARGE -> rise(180, 900, 0.45);
            case SLAM -> slam();
        };
    }

    // nada naik, kayak Hades lagi ngumpulin tenaga
    private static double[] rise(double f1, double f2, double seconds) {
        int len = (int) (RATE * seconds);
        double[] out = new double[len];
        double phase = 0;
        for (int i = 0; i < len; i++) {
            double k = (double) i / len;
            phase = (phase + (f1 + (f2 - f1) * k * k) / RATE) % 1.0;
            double wobble = 0.7 + 0.3 * Math.sin(i / RATE * 2 * Math.PI * 18);
            out[i] = (phase < 0.5 ? 1 : -1) * wobble * (0.4 + 0.6 * k);
        }
        return out;
    }

    // dentuman berat: noise pelan dicampur nada rendah yang turun
    private static double[] slam() {
        int len = (int) (RATE * 0.6);
        double[] out = new double[len];
        Random random = new Random(11);
        double last = 0;
        double phase = 0;
        for (int i = 0; i < len; i++) {
            double k = (double) i / len;
            last += (random.nextDouble() * 2 - 1 - last) * 0.25;
            phase = (phase + (110 - 70 * k) / RATE) % 1.0;
            double low = phase < 0.5 ? 1 : -1;
            out[i] = (last * 1.4 + low * 0.6) * Math.pow(1 - k, 1.5);
        }
        return out;
    }

    // tiap angka itu nada MIDI per ketukan, 0 artinya diem
    private static final int[] GAME_MELODY = {
            69, 0, 72, 0, 76, 0, 74, 72,   72, 0, 69, 0, 65, 0, 69, 0,
            67, 0, 71, 0, 74, 0, 72, 71,   68, 0, 71, 0, 76, 0, 0, 0,
            81, 0, 79, 76, 79, 0, 76, 72,  77, 0, 76, 72, 69, 0, 72, 0,
            74, 0, 72, 71, 67, 0, 71, 74,  76, 0, 0, 75, 76, 0, 0, 0
    };
    // akar akor per bar: Am F G E, diulang dua kali
    private static final int[] GAME_ROOTS = {45, 41, 43, 40, 45, 41, 43, 40};
    private static final int[] MENU_ROOTS = {45, 41, 48, 43, 45, 41, 40, 40};

    private static double[] compose(Music music) {
        boolean game = music == Music.GAME;
        double step = game ? 60.0 / 140 / 2 : 60.0 / 92 / 2;
        int[] roots = game ? GAME_ROOTS : MENU_ROOTS;
        int steps = roots.length * 8;
        int perStep = (int) (RATE * step);
        double[] out = new double[steps * perStep];
        Random random = new Random(3);
        for (int s = 0; s < steps; s++) {
            int root = roots[s / 8];
            int beat = s % 8;
            int bass;
            int lead;
            if (game) {
                // bass oktaf yang nyetak terus biar tegang
                int[] pattern = {0, 12, 0, 12, 7, 12, 5, 12};
                bass = root + pattern[beat];
                lead = GAME_MELODY[s];
            } else {
                // arpeggio pelan: akar, kuint, oktaf, terts
                int[] arp = {0, 7, 12, 15, 12, 7, 0, 7};
                if (root == 41 || root == 48 || root == 43 || root == 40) {
                    arp = new int[] {0, 7, 12, 16, 12, 7, 0, 7};
                }
                bass = beat % 4 == 0 ? root : 0;
                lead = root + 24 + arp[beat];
            }
            for (int i = 0; i < perStep; i++) {
                double time = (double) i / RATE;
                double env = Math.exp(-i / (perStep * (game ? 0.45 : 0.9)));
                double v = 0;
                if (bass > 0) {
                    v += triangle(midiToFreq(bass), time) * 0.55;
                }
                if (lead > 0) {
                    double wave = game ? square(midiToFreq(lead), time) : triangle(midiToFreq(lead), time);
                    v += wave * env * (game ? 0.35 : 0.5);
                }
                // hi hat tipis di ketukan ganjil, cuma buat lagu game
                if (game && beat % 2 == 1 && i < perStep / 6) {
                    v += (random.nextDouble() * 2 - 1) * 0.15 * (1 - (double) i / (perStep / 6.0));
                }
                out[s * perStep + i] = v;
            }
        }
        return out;
    }

    private static double midiToFreq(int note) {
        return 440 * Math.pow(2, (note - 69) / 12.0);
    }

    private static double square(double freq, double time) {
        return (time * freq) % 1.0 < 0.5 ? 1 : -1;
    }

    private static double triangle(double freq, double time) {
        double p = (time * freq) % 1.0;
        return p < 0.5 ? p * 4 - 1 : 3 - p * 4;
    }

    // beberapa nada kotak berurutan, tiap nada panjangnya noteSeconds
    private static double[] tone(double[] freqs, double noteSeconds) {
        int perNote = (int) (RATE * noteSeconds);
        double[] out = new double[perNote * freqs.length];
        for (int n = 0; n < freqs.length; n++) {
            for (int i = 0; i < perNote; i++) {
                double phase = (i * freqs[n] / RATE) % 1.0;
                double fade = 1.0 - (double) i / perNote * 0.6;
                out[n * perNote + i] = (phase < 0.5 ? 1 : -1) * fade;
            }
        }
        return out;
    }

    // nada kotak yang turun dari f1 ke f2
    private static double[] sweep(double f1, double f2, double seconds) {
        int len = (int) (RATE * seconds);
        double[] out = new double[len];
        double phase = 0;
        for (int i = 0; i < len; i++) {
            double k = (double) i / len;
            phase = (phase + (f1 + (f2 - f1) * k) / RATE) % 1.0;
            out[i] = (phase < 0.5 ? 1 : -1) * (1 - k);
        }
        return out;
    }

    // ledakan/gemuruh: noise yang makin pelan, smooth makin gede makin berat bunyinya
    private static double[] noise(double seconds, double sharpness) {
        int len = (int) (RATE * seconds);
        double[] out = new double[len];
        Random random = new Random(7);
        double last = 0;
        for (int i = 0; i < len; i++) {
            double k = (double) i / len;
            last += (random.nextDouble() * 2 - 1 - last) * sharpness;
            out[i] = last * Math.pow(1 - k, 2) * 1.6;
        }
        return out;
    }

    // gelombang [-1, 1] jadi PCM 16 bit little endian
    private static byte[] toPcm(double[] wave, double volume) {
        byte[] out = new byte[wave.length * 2];
        for (int i = 0; i < wave.length; i++) {
            short v = (short) Math.round(Math.max(-1, Math.min(1, wave[i])) * volume * Short.MAX_VALUE);
            out[2 * i] = (byte) v;
            out[2 * i + 1] = (byte) (v >> 8);
        }
        return out;
    }
}
