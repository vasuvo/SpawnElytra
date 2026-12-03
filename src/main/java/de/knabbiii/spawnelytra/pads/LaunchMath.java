package de.knabbiii.spawnelytra.pads;

/**
 * Pure arithmetic for jump-pad launches. No Bukkit calls, so it is unit-tested.
 */
public final class LaunchMath {

    /** Vanilla player gravity per tick (blocks/tick²), applied before drag. */
    public static final double GRAVITY = 0.08;
    /** Vanilla vertical drag multiplier per tick for a player in air. */
    public static final double DRAG = 0.98;
    /** Spigot logs an "excessive velocity" warning above roughly this speed. */
    public static final double MAX_POWER = 4.0;
    /** Below this a launch barely leaves the ground, so a glide could never start. */
    public static final double MIN_POWER = 0.5;

    private LaunchMath() {}

    /**
     * Approximate height in blocks gained from an upward launch at {@code power} blocks/tick,
     * simulating vanilla player physics (move, then {@code v = (v - g) * drag}). Shown to admins
     * when they create or tune a pad so they don't have to guess what a number means.
     */
    public static double apexHeight(double power) {
        double y = 0;
        double v = power;
        while (v > 0) {
            y += v;
            v = (v - GRAVITY) * DRAG;
        }
        return y;
    }

    /** Clamps a requested pad power into the supported range. NaN becomes {@link #MIN_POWER}. */
    public static double clampPower(double power) {
        if (!(power >= MIN_POWER)) {
            return MIN_POWER;
        }
        return Math.min(power, MAX_POWER);
    }

    /**
     * Whether a launched player has reached the top of the arc, judged from how far they rose in
     * the last tick. Server-side player velocity is unreliable (movement is client-driven), so
     * the position delta is used instead.
     *
     * @param risePerTick Y gained since the previous tick (negative when falling)
     */
    public static boolean reachedApex(double risePerTick) {
        return risePerTick <= APEX_RISE_THRESHOLD;
    }

    /** Rising less than this per tick counts as the top of the arc (blocks). */
    public static final double APEX_RISE_THRESHOLD = 0.05;
}
