package de.knabbiii.spawnelytra.pads;

import java.util.Locale;

/**
 * One registered jump pad: a single block that launches players straight up and then starts
 * an elytra glide at the top of the arc (see {@code SpawnBoostListener#launchFromPad}).
 *
 * @param world  world name
 * @param x      block X
 * @param y      block Y
 * @param z      block Z
 * @param power  upward launch velocity in blocks/tick; see {@link LaunchMath#apexHeight}
 */
public record JumpPad(String world, int x, int y, int z, double power) {

    /** Lookup key for a block position. Used by {@link PadStore} as its map key. */
    public static String key(String world, int x, int y, int z) {
        return world + ";" + x + ";" + y + ";" + z;
    }

    public String key() {
        return key(world, x, y, z);
    }

    public JumpPad withPower(double newPower) {
        return new JumpPad(world, x, y, z, newPower);
    }

    /** Human-readable position, e.g. {@code world 10, 64, -3}. */
    public String describe() {
        return String.format(Locale.ROOT, "%s %d, %d, %d", world, x, y, z);
    }
}
