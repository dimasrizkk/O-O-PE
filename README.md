# O-O-PE — Nangor Blast
Tugas Besar IF2010 Object Oriented Programming Kelompok P, Tipe Level Map C (Red Mountain).

Nangor Blast adalah permainan bergaya Bomberman berbasis CLI. Pemain mengendalikan
Deeper untuk mengalahkan seluruh Normal Enemy dan boss **Hades**, lalu mencapai
pintu keluar sebelum waktu 300 detik habis, sambil menghindari erupsi Lava Tile.

## Kebutuhan

- JDK 21
- (Opsional) GNU Make — untuk perintah `make`. Di Windows: `winget install ezwinports.make`
- Gradle **tidak** perlu di-install; repository menyertakan Gradle Wrapper.

Library (diunduh otomatis oleh Gradle): Lanterna 3.1.2, SLF4J 2.0, Logback 1.5, JUnit 5.

## Kompilasi dan Menjalankan

Dengan Make:

```sh
make build   # compile + test + buat fat jar
make run     # jalankan permainan
make test    # jalankan unit test
make clean   # hapus hasil build
```

Tanpa Make:

```sh
./gradlew build                                  # Windows: gradlew.bat build
java -jar build/libs/nangor-blast-0.1.0-all.jar
```

> Jalankan dari terminal (Windows Terminal / PowerShell / bash), bukan lewat `gradlew run`.
> Di Windows, Lanterna dapat membuka jendela terminal sendiri — ini normal.

Log permainan ditulis ke `logs/nangor-blast.log` (bukan ke layar).

## Kontrol

| Tombol | Aksi |
|---|---|
| W / A / S / D | Bergerak atas / kiri / bawah / kanan |
| B | Pasang bomb |
| N | Pilih Normal Bomb |
| E | Pilih Pumped Bomb |
| Q | Detonate Remote Bomb |
| P | Pause |

Key binding dapat diubah di `config/game.properties`.

## Struktur Repository

```
src/main/java/com/nangorblast/
  common/    kontrak bersama: Position, Direction, Tickable, Renderable
  engine/    GameEngine, GameContext, GameState, GameConfig, game loop & thread
  ui/        ScreenManager (Lanterna), Renderer, menu & layar lain
  exception/ hierarki GameException
config/      game.properties, maps/red_mountain.txt
doc/         dokumen (PDF)
```

## Pembagian Tugas

| Nama / NIM | Peran | Tanggung jawab |
|---|---|---|
| TODO | Engine & Game Flow (integrator) | Game loop & thread, GameState, menu, pause/restart, timer, score, render terminal, build, README, logging |
| TODO | TODO | TODO |
| TODO | TODO | TODO |
| TODO | TODO | TODO |

## Daftar Fitur

| Kode | Fitur | Status |
|---|---|---|
| — | Build Gradle, Makefile, logging SLF4J | Selesai |
| F00 | Inisialisasi permainan, validasi map, restart | Belum |
| F01 | Player | Belum |
| F02 | Bomb (Normal, Pumped, Remote) | Belum |
| F03 | Explosion | Belum |
| F04 | Block | Belum |
| F05 | Enemy (Normal + Boss Hades) | Belum |
| F06 | Power-Up | Belum |
| F07 | Map Red Mountain + Lava Tile | Belum |
| F08 | Score | Belum |
| F09 | Game Flow (menu, state, game process, game over, pause) | Sebagian: menu utama, How to Play, GameState |
