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

## Pembagian Tugas

| NIM | Nama | Fitur | Tugas |
|---|---|---|---|
| 18225011 | Azka Atha'Us Salam | F04, F07, F00 (validasi map) | - Membuat class diagram map, block, dan lava tile<br>- Mengimplementasikan hierarki Tile dan Block (Indestructible, Destructible) beserta TileFactory<br>- Membuat MapLoader dan MapValidator (cek jumlah spawn dan jalur dengan BFS)<br>- Mengimplementasikan siklus Lava Tile (Dormant, Warning, Erupting) dengan State pattern<br>- Menyiapkan map Red Mountain dan reset map saat restart<br>- Menggabungkan class diagram kelompok, menyusun buklet, dan merekap log activity |
| 18225013 | Ahmad Ibrahim Alhakim | F01, F02, F03, F06 | - Membuat class diagram player, bomb, explosion, dan power-up<br>- Mengimplementasikan Player (gerak, nyawa, respawn, pilih bomb)<br>- Mengimplementasikan Normal Bomb, Pumped Bomb, dan Remote Bomb beserta BombFactory<br>- Mengimplementasikan Explosion dan perhitungan area ledakan<br>- Mengimplementasikan Power-Up beserta efeknya ke Player |
| 18225055 | Dimas Nurizki Falah | F00, F08, F09 | - Membuat repository GitHub dan setup build (Gradle, Makefile, logging)<br>- Membuat class diagram engine dan rencana game loop<br>- Mengimplementasikan GameEngine, GameContext, game loop, dan thread<br>- Mengimplementasikan inisialisasi permainan, pause, dan restart<br>- Mengimplementasikan menu, render terminal (Lanterna), HUD, timer, dan score<br>- Mengintegrasikan bagian anggota lain dan menulis README |
| 18225057 | Tio Christian Doly Silitonga | F05 | - Membuat class diagram enemy dan boss Hades<br>- Mengimplementasikan Normal Enemy (patrol dan chase dengan BFS)<br>- Mengimplementasikan Boss Hades (dua fase, warning, cooldown, dan fase rentan)<br>- Mengimplementasikan pola serangan Boss (Heavy Punch, Spin, Beam, Ground Slam) |

## Daftar Fitur

| Kode | Fitur | Penanggung Jawab | Status |
|---|---|---|---|
| — | Build Gradle, Makefile, logging SLF4J | Dimas | Selesai |
| F00 | Inisialisasi permainan, validasi map, restart | Dimas (inisialisasi, restart), Azka (validasi map) | Sebagian |
| F01 | Player | Hakim | Belum |
| F02 | Bomb (Normal, Pumped, Remote) | Hakim | Belum |
| F03 | Explosion | Hakim | Belum |
| F04 | Block (Indestructible, Destructible) | Azka | Sebagian |
| F05 | Enemy (Normal Enemy dan Boss Hades) | Tio | Belum |
| F06 | Power-Up | Hakim | Belum |
| F07 | Map Red Mountain dan Lava Tile | Azka | Sebagian |
| F08 | Score | Dimas | Sebagian |
| F09 | Game Flow (menu, state, game process, game over, pause) | Dimas | Sebagian |
