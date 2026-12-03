package de.knabbiii.spawnelytra.pads;

import static org.junit.jupiter.api.Assertions.assertEquals;

import de.knabbiii.spawnelytra.pads.AscentTracker.Phase;
import org.junit.jupiter.api.Test;

class AscentTrackerTest {

    private static final double PAD_Y = 64.0;

    /** Vanilla-ish rise positions for a power-2.5 launch, starting from the pad. */
    private static double[] arc(double power) {
        double[] ys = new double[60];
        double y = PAD_Y;
        double v = power;
        for (int i = 0; i < ys.length; i++) {
            y += v;
            v = (v - LaunchMath.GRAVITY) * LaunchMath.DRAG;
            ys[i] = y;
        }
        return ys;
    }

    @Test
    void waitsWhileServerStillSeesPlayerOnPad() {
        // The bug on ATDisc: with ping, the first few ticks still report the pad position.
        AscentTracker t = new AscentTracker(PAD_Y);
        for (int i = 0; i < 6; i++) {
            assertEquals(Phase.WAITING, t.update(PAD_Y, true));
        }
        assertEquals(Phase.RISING, t.update(PAD_Y + 4, false));
    }

    @Test
    void apexComesNearTheTopOfTheArc() {
        AscentTracker t = new AscentTracker(PAD_Y);
        double[] ys = arc(2.5);
        double apexY = -1;
        for (double y : ys) {
            if (t.update(y, false) == Phase.APEX) {
                apexY = y;
                break;
            }
        }
        double top = PAD_Y + LaunchMath.apexHeight(2.5);
        assertEquals(top, apexY, 1.5);
    }

    @Test
    void burstyPacketsMidAscentDoNotTriggerApex() {
        // Same position repeated for 2 ticks (no packet), then a jump: still rising.
        AscentTracker t = new AscentTracker(PAD_Y);
        assertEquals(Phase.RISING, t.update(PAD_Y + 5, false));
        assertEquals(Phase.RISING, t.update(PAD_Y + 5, false));
        assertEquals(Phase.RISING, t.update(PAD_Y + 5, false));
        assertEquals(Phase.RISING, t.update(PAD_Y + 10, false));
    }

    @Test
    void fallingCountsAsApex() {
        AscentTracker t = new AscentTracker(PAD_Y);
        t.update(PAD_Y + 10, false);
        assertEquals(Phase.APEX, t.update(PAD_Y + 9.5, false));
    }

    @Test
    void hittingACeilingAndLandingEndsTheLaunch() {
        AscentTracker t = new AscentTracker(PAD_Y);
        t.update(PAD_Y + 2, false);
        assertEquals(Phase.LANDED, t.update(PAD_Y + 2, true));
    }

    @Test
    void givesUpIfPlayerNeverLeaves() {
        AscentTracker t = new AscentTracker(PAD_Y);
        Phase last = null;
        for (int i = 0; i < AscentTracker.LEAVE_TIMEOUT_TICKS; i++) {
            last = t.update(PAD_Y, true);
        }
        assertEquals(Phase.NEVER_LEFT, last);
    }

    @Test
    void glidesAnywayAfterMaxTicks() {
        AscentTracker t = new AscentTracker(PAD_Y);
        Phase last = null;
        for (int i = 0; i < AscentTracker.MAX_ASCENT_TICKS; i++) {
            last = t.update(PAD_Y + 2 + i, false); // keeps rising forever
        }
        assertEquals(Phase.APEX, last);
    }
}
