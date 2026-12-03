// TODO: tambahkan package/import (Position, Direction, RenderLayer, GameContext, Tickable, Renderable) sesuai repo

/**
 * Player
 *
 * Pemain yang dikendalikan lewat keyboard. Player TIDAK membaca keyboard sendiri: thread input
 * milik Dimas yang memanggil move(), placeBomb(), selectBomb(), dan detonate().
 * Semua method dipanggil di dalam ctx.withLock(...) milik Dimas, jadi tidak perlu synchronized.
 * Game loop memanggil update() tiap tick untuk menjalankan timer (cooldown gerak dan kebal).
 */
public class Player extends Entity implements Damageable, Tickable, Renderable {
    private static final int MAX_LIVES = 5;
    private static final int MAX_BOMB_CAPACITY = 3;
    private static final int MAX_BLAST_RANGE = 5;
    private static final double MAX_SPEED_BONUS = 1.0;      // +100% dari kecepatan awal
    private static final double INVULNERABLE_DURATION = 1.5; // detik kebal setelah respawn
    private static final double BASE_SPEED = 4.0;            // tile/detik, ANGKA SEMENTARA: sesuaikan jawaban asisten soal satuan speed

    private int lives = 3;
    private int bombCapacity = 1;
    private int activeBombs = 0;
    private int blastRange = 1;
    private double speed = BASE_SPEED;
    private double speedBonus = 0.0;
    private double invulnerableLeft = 0.0;
    private double moveCooldown = 0.0;
    private boolean remoteUnlocked = false;
    private boolean needsRespawn = false;
    private BombType selectedBomb = BombType.NORMAL;
    private Position spawnPoint;

    /**
     * Konstruktor Player
     *
     * @param spawn titik awal player (dari GameMap.getPlayerSpawn()); juga dipakai sebagai titik respawn
     */
    public Player(Position spawn) {
        // TODO: panggil super(spawn), lalu simpan spawn ke spawnPoint. Atribut lain sudah punya nilai awal di atas
        super(spawn);
        this.spawnPoint = spawn;
    }

    /**
     * move
     *
     * Menggeser player satu tile ke arah d, jika diizinkan. Dipanggil input thread tiap kali tombol arah ditekan.
     *
     * @param d   arah gerak
     * @param ctx dunia game (untuk peta, bomb, dan musuh)
     */
    public void move(Direction d, GameContext ctx) {
        // TODO:
        // 1. Jika moveCooldown > 0, langsung return (belum waktunya melangkah lagi; ini yang membuat speed bekerja)
        // 2. target = position.translate(d)
        // 3. Tolak (return) jika salah satu benar:
        //    - target di luar peta atau tidak bisa dilewati (ctx.getMap().isInside / isWalkable)
        //    - ada bomb aktif di target (ctx.getBombManager().hasBombAt(target))
        //    - ada musuh hidup di target (ctx.getEnemies(); tanyakan ke Tio cara terbaik mengeceknya)
        //    Catatan: tile tempat kamu berdiri saat memasang bomb tidak dicek, karena kamu KELUAR darinya, bukan masuk.
        // 4. Jika lolos: position = target
        // 5. moveCooldown = 1.0 / (speed * (1 + speedBonus))   // makin cepat, jeda makin pendek
        // 6. ctx.getBombManager().collectPowerUpAt(position, this)   // ambil power-up jika ada di tile baru
        if(moveCooldown>0){
            return;
        }
        Position target = position.translate(d);
        if(!ctx.getMap().isInside(target) || !ctx.getMap().isWalkable(target) || ctx.getBombManager().hasBombAt(target) || hasAliveEnemyAt()){
            return;
        }
        position = target;
        moveCooldown = 1.0 / (speed * (1+speedBonus));
        ctx.getBombManager().collectPowerUpAt(position, this);
    }

    /**
     * placeBomb
     *
     * Memasang bomb sesuai selectedBomb di tile tempat player berdiri.
     *
     * @param ctx dunia game
     * @return bomb yang baru dipasang
     * @throws BombPlacementException jika gagal dipasang
     */
    public Bomb placeBomb(GameContext ctx) throws BombPlacementException {
        // TODO:
        // 1. Jika activeBombs >= bombCapacity: lempar BombPlacementException("Kapasitas bomb sudah penuh")
        // 2. Jika ctx.getBombManager().hasBombAt(position): lempar BombPlacementException("Sudah ada bomb di tile ini")
        // 3. bomb = BombFactory.createBomb(selectedBomb, position, this, blastRange)
        // 4. ctx.getBombManager().addBomb(bomb)   // PENTING: tanpa ini bomb tidak akan pernah di-update atau meledak
        // 5. activeBombs++
        // 6. return bomb
        if(activeBombs >= bombCapacity){
            throw new BombPlacementException("Kapasitas bomb penuh");
        }
        if(ctx.getBombManager().hasBombAt(position)){
            throw new BombPlacementException("Sudah ada bomb pada tile ini");
        }
        Bomb bomb = BombFactory.createBomb(selectedBomb, position, this, blastRange);
        ctx.getBombManager().addBomb(bomb);
        activeBombs++;
        return bomb;
    }

    /**
     * selectBomb
     *
     * Mengganti jenis bomb yang akan dipasang berikutnya. Dipanggil saat tombol pilih bomb ditekan.
     * Constraint: REMOTE hanya boleh dipilih jika remoteUnlocked == true; kalau belum, abaikan permintaan.
     *
     * @param type jenis bomb yang dipilih
     */
    public void selectBomb(BombType type) {
        // TODO: jika type == REMOTE dan !remoteUnlocked, return. Selain itu selectedBomb = type
        if (type== BombType.REMOTE && !remoteUnlocked){
            return;
        }
        selectedBomb = type;
    }

    /**
     * detonate
     *
     * Meledakkan semua Remote Bomb milik player ini.
     * Constraint: tidak melakukan apa-apa jika Remote Detonator belum diambil (remoteUnlocked false).
     *
     * @param ctx dunia game
     */
    public void detonate(GameContext ctx) {
        // TODO: jika !remoteUnlocked return; selain itu ctx.getBombManager().detonateRemoteBombs(this)
        if(!remoteUnlocked){
            return;
        }
        ctx.getBombManager().detonateRemoteBombs(this);
    }

    /**
     * respawn
     *
     * Memindahkan player ke titik spawn setelah kehilangan nyawa, lalu memberi kebal sementara.
     * Constraint: jika titik spawn sedang terisi (bomb atau musuh), pakai tile kosong TERDEKAT yang bisa dilewati.
     *
     * @param ctx dunia game
     */
    public void respawn(GameContext ctx) {
        // TODO:
        // 1. Cari tile bebas terdekat dari spawnPoint dengan BFS: mulai dari spawnPoint, perluas ke 4 arah,
        //    tile "bebas" = isWalkable && tidak ada bomb aktif && tidak ada musuh. Ambil yang pertama ketemu.
        //    (Gunakan ArrayDeque untuk antrean dan HashSet<Position> untuk visited; Position adalah record sehingga cocok sebagai key)
        // 2. position = tile tersebut (kalau BFS tidak menemukan apa pun, pakai spawnPoint)
        // 3. invulnerableLeft = INVULNERABLE_DURATION
        // 4. moveCooldown = 0
        Queue<Position> queue = new ArrayDeque<>();
        Set<Position> visited = new HashSet<>();
        queue.add(spawnPoint);
        visited.add(spawnPoint);

        Position found = null;
        while (!queue.isEmpty()){
            Position current = queue.poll();
            if(isTileFree(current, ctx)){
                found = current;
                break;
            }
            for(Direction dir : Direction.values()){
                Position next = current.translate(dir);
                if(ctx.getMap().isInside(next) && visited.add(next)){
                    queue.add(next);
                }
            }
        }
        this.position = (found != null) ? found : spawnPoint;
        this.invulnerableLeft = INVULNERABLE_DURATION;
        this.moveCooldown = 0.0;        
    }

    /**
     * takeDamage (dari Damageable)
     *
     * Dipanggil Explosion, musuh, serangan Boss, atau Lava.
     * Constraint: diabaikan jika sedang kebal (invulnerableLeft > 0) atau sudah mati.
     * Respawn TIDAK dilakukan di sini karena method ini tidak menerima ctx; cukup tandai needsRespawn
     * dan update() yang akan memanggil respawn(ctx).
     *
     * @param amount besar damage (CEK SPEK F01: damage ke player dihitung 1 nyawa per kejadian, berapa pun amount)
     */
    @Override
    public void takeDamage(int amount) {
        // TODO:
        // 1. Jika invulnerableLeft > 0 atau !isAlive(), return
        // 2. lives--
        // 3. Jika masih hidup (lives > 0), needsRespawn = true
        if(invulnerableLeft>0 || !isAlive()){
            return;
        }
        lives--;
        if(lives>0){
            needsRespawn = true;
        }
    }

    /**
     * isAlive (dari Damageable)
     *
     * @return true jika lives > 0
     */
    @Override
    public boolean isAlive() {
        // TODO: kembalikan lives > 0
        return lives>0;
    }

    /**
     * update (dari Tickable)
     *
     * Dipanggil game loop tiap tick untuk menjalankan semua timer player.
     *
     * @param dtSeconds detik yang berlalu sejak tick sebelumnya
     * @param ctx       dunia game
     */
    @Override
    public void update(double dtSeconds, GameContext ctx) {
        // TODO:
        // 1. Jika moveCooldown > 0, kurangi dengan dtSeconds
        // 2. Jika invulnerableLeft > 0, kurangi dengan dtSeconds (jangan sampai di bawah 0)
        // 3. Jika needsRespawn: panggil respawn(ctx), lalu needsRespawn = false
        if(moveCooldown>0){
            moveCooldown = Math.max(0.0, moveCooldown - dtSeconds);
        }
        if(invulnerableLeft > 0){
            invulnerableLeft = Math.max(0.0, invulnerableLeft - dtSeconds);
        }
        if(needsRespawn){
            respawn(ctx);
            needsRespawn = false;
        }
    }

    /**
     * onBombFinished
     *
     * Dipanggil BombManager saat salah satu bomb milik player ini meledak, supaya slot kapasitas kosong lagi.
     */
    public void onBombFinished() {
        // TODO: activeBombs dikurangi 1, tapi tidak boleh di bawah 0
        activeBombs = Math.max(0, activeBombs-1);
    }

    // ---------- Efek Power-Up (dipanggil lewat PowerUpEffect). Tiap method punya batas maksimum. ----------

    /** BOMB_UP: bombCapacity + 1, maksimum 3. */
    public void addBombCapacity() {
        // TODO: bombCapacity = Math.min(bombCapacity + 1, MAX_BOMB_CAPACITY)
        bombCapacity = Math.min(bombCapacity+1, MAX_BOMB_CAPACITY);
    }

    /** FIRE_UP: blastRange + 1, maksimum 5. */
    public void addBlastRange() {
        // TODO: blastRange = Math.min(blastRange + 1, MAX_BLAST_RANGE)
        blastRange = Math.min(blastRange + 1, MAX_BLAST_RANGE);
    }

    /** SPEED_UP: speedBonus + 0.5 (50% dari kecepatan awal), total maksimum +100%. */
    public void addSpeedBonus() {
        // TODO: speedBonus = Math.min(speedBonus + 0.5, MAX_SPEED_BONUS)
        speedBonus = Math.min(speedBonus + 0.5, MAX_SPEED_BONUS);
    }

    /** REMOTE_DETONATOR: membuka Remote Bomb dan tombol detonate. */
    public void unlockRemote() {
        // TODO: remoteUnlocked = true
        remoteUnlocked = true;
    }

    /** HEART: lives + 1, maksimum 5. */
    public void addLife() {
        // TODO: lives = Math.min(lives + 1, MAX_LIVES)
        lives = Math.min(lives + 1, MAX_LIVES);
    }

    // ---------- Getter (dipakai HUD, BombManager, dan class lain) ----------

    public int getLives() {
        // TODO: kembalikan lives
        return lives;
    }

    public int getBombCapacity() {
        // TODO: kembalikan bombCapacity
        return  bombCapacity;
    }

    public int getActiveBombs() {
        // TODO: kembalikan activeBombs
        return activeBombs;
    }

    public int getBlastRange() {
        // TODO: kembalikan blastRange
        return blastRange;
    }

    public BombType getSelectedBomb() {
        // TODO: kembalikan selectedBomb
        return selectedBomb;
    }

    public boolean isRemoteUnlocked() {
        // TODO: kembalikan remoteUnlocked
        return remoteUnlocked;
    }

    /**
     * @return true jika player sedang kebal (renderer bisa membuatnya berkedip)
     */
    public boolean isInvulnerable() {
        // TODO: kembalikan invulnerableLeft > 0
        return invulnerableLeft>0;
    }

    /**
     * getSymbol (dari Renderable)
     *
     * @return karakter untuk menggambar player (cocokkan dengan SymbolTheme milik Dimas)
     */
    @Override
    public char getSymbol() {
        // TODO: kembalikan satu karakter untuk player
        return 'P';
    }

    /**
     * getLayer (dari Renderable)
     *
     * @return RenderLayer.PLAYER
     */
    @Override
    public RenderLayer getLayer() {
        // TODO: kembalikan RenderLayer.PLAYER
        return RenderLayer.PLAYER;
    }
    
    //helper
    private boolean isTileFree(Position pos, GameContext ctx) {
        return ctx.getMap().isInside(pos)
                && ctx.getMap().isWalkable(pos)
                && !ctx.getBombManager().hasBombAt(pos)
                && !hasAliveEnemyAt(pos, ctx);
    }

    private boolean hasAliveEnemyAt(Position pos, GameContext ctx) {
        if (ctx.getEnemies() == null) {
            return false;
        }
        for (Enemy enemy : ctx.getEnemies()) {
            if (enemy.isAlive() && enemy.getPosition().equals(pos)) {
                return true;
            }
        }
        return false;
    }
}