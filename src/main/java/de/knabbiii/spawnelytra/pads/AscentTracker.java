package de.knabbiii.spawnelytra.pads;

/**
 * Follows one pad launch from the server's point of view and says when to start the glide.
 * No Bukkit calls, so it is unit-tested.
 *
 * <p>Player movement is client-driven: after {@code setVelocity} the server only learns the
 * player moved when their movement packets arrive, which can take several ticks (ping) and can
 * arrive in bursts. So the tracker first waits until the server has actually seen the player
 * rise off the pad, then calls the apex once they stop getting higher for a few ticks or start
 * falling, rather than trusting a single tick's position delta.
 */
public final class AscentTracker {

    public enum Phase {
        /** The server hasn't seen the player leave the pad yet. */
        WAITING,
        /** In the air and still rising. */
        RISING,
        /** Top of the arc (or the ascent ran too long): start the glide now. */
        APEX,
        /** Came back down onto a block before the apex, e.g. hit a ceiling. */
        LANDED,
        /** Never seen leaving the pad within {@link #LEAVE_TIMEOUT_TICKS}. */
        NEVER_LEFT
    }

    /** Rising this far above the launch height counts as having left the pad (blocks). */
    public static final double LEFT_PAD_HEIGHT = 1.0;
    /** A new highest point must beat the old one by more than this (blocks). */
    public static final double NEW_HIGH_EPSILON = 0.05;
    /** Dropping this far below the highest point counts as falling (blocks). */
    public static final double FALLING_DROP = 0.3;
    /** Ticks without a new highest point that count as the top of the arc. */
    public static final int STALL_TICKS = 3;
    /** Give up if the player hasn't left the pad after this many ticks. */
    public static final int LEAVE_TIMEOUT_TICKS = 30;
    /** Start the glide anyway after this many ticks (max power rises for ~40 ticks). */
    public static final int MAX_ASCENT_TICKS = 80;

    private final double startY;
    private double maxY;
    private boolean leftPad;
    private int ticks;
    private int ticksSinceNewHigh;

    public AscentTracker(double startY) {
        this.startY = startY;
        this.maxY = startY;
    }

    /**
     * Feeds one tick's server-side position.
     *
     * @param y        the player's current Y
     * @param onGround whether there is a solid block right under the player
     */
    public Phase update(double y, boolean onGround) {
        ticks++;
        if (!leftPad) {
            if (y >= startY + LEFT_PAD_HEIGHT) {
                leftPad = true;
                maxY = y;
                ticksSinceNewHigh = 0;
                return Phase.RISING;
            }
            return ticks >= LEAVE_TIMEOUT_TICKS ? Phase.NEVER_LEFT : Phase.WAITING;
        }

        if (onGround) {
            return Phase.LANDED;
        }
        if (y > maxY + NEW_HIGH_EPSILON) {
            maxY = y;
            ticksSinceNewHigh = 0;
        } else {
            ticksSinceNewHigh++;
        }
        if (y <= maxY - FALLING_DROP || ticksSinceNewHigh >= STALL_TICKS || ticks >= MAX_ASCENT_TICKS) {
            return Phase.APEX;
        }
        return Phase.RISING;
    }
}
