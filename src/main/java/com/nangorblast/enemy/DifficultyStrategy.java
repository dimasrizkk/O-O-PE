package com.nangorblast.enemy;

public interface DifficultyStrategy {
    String name();
    double normalPatrolSpeed();
    double normalChaseSpeed();
    int detectionRadius();
    boolean useSmartBfs();
    double dimasWarningSeconds();
    double dimasCooldownSeconds();
    double dimasVulnerableSeconds();

    default EnemyBehaviorState createChaseBehavior() {
        return useSmartBfs() ? new SmartStalkerState(detectionRadius()) : new ChaseState();
    }

    enum Level implements DifficultyStrategy {
        EASY("EASY", 1.0, 1.15, 2, false, 1.8, 5.5, 5.0),
        NORMAL("NORMAL", 1.3, 1.5, 3, false, 1.3, 4.2, 4.0),
        HARD("HARD", 1.8, 2.2, 5, true, 0.85, 2.8, 3.0);

        private final String label;
        private final double patrolSpeed;
        private final double chaseSpeed;
        private final int radius;
        private final boolean smartBfs;
        private final double dimasWarn;
        private final double dimasCd;
        private final double dimasVuln;

        Level(String label, double patrolSpeed, double chaseSpeed, int radius, boolean smartBfs,
              double dimasWarn, double dimasCd, double dimasVuln) {
            this.label = label;
            this.patrolSpeed = patrolSpeed;
            this.chaseSpeed = chaseSpeed;
            this.radius = radius;
            this.smartBfs = smartBfs;
            this.dimasWarn = dimasWarn;
            this.dimasCd = dimasCd;
            this.dimasVuln = dimasVuln;
        }

        public Level next() {
            Level[] vals = values();
            return vals[(ordinal() + 1) % vals.length];
        }

        @Override public double normalPatrolSpeed() { return patrolSpeed; }
        @Override public double normalChaseSpeed() { return chaseSpeed; }
        @Override public int detectionRadius() { return radius; }
        @Override public boolean useSmartBfs() { return smartBfs; }
        @Override public double dimasWarningSeconds() { return dimasWarn; }
        @Override public double dimasCooldownSeconds() { return dimasCd; }
        @Override public double dimasVulnerableSeconds() { return dimasVuln; }
    }
}