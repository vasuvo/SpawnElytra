package de.knabbiii.spawnelytra.pads;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class LaunchMathTest {

    @Test
    void apexHeightGrowsWithPower() {
        assertTrue(LaunchMath.apexHeight(3.0) > LaunchMath.apexHeight(2.0));
        assertTrue(LaunchMath.apexHeight(2.0) > LaunchMath.apexHeight(1.0));
    }

    @Test
    void apexHeightMatchesVanillaJump() {
        // A vanilla jump starts at 0.42 blocks/tick and peaks at about 1.25 blocks.
        assertEquals(1.25, LaunchMath.apexHeight(0.42), 0.05);
    }

    @Test
    void defaultPowerGivesAUsefulGlideHeight() {
        double h = LaunchMath.apexHeight(2.5);
        assertTrue(h > 20 && h < 40, "default pad height was " + h);
    }

    @Test
    void zeroPowerGoesNowhere() {
        assertEquals(0.0, LaunchMath.apexHeight(0.0));
    }

    @Test
    void clampsPower() {
        assertEquals(LaunchMath.MIN_POWER, LaunchMath.clampPower(0.1));
        assertEquals(LaunchMath.MAX_POWER, LaunchMath.clampPower(50));
        assertEquals(2.5, LaunchMath.clampPower(2.5));
        assertEquals(LaunchMath.MIN_POWER, LaunchMath.clampPower(Double.NaN));
    }

    @Test
    void apexWhenRiseStops() {
        assertFalse(LaunchMath.reachedApex(0.5));
        assertTrue(LaunchMath.reachedApex(0.01));
        assertTrue(LaunchMath.reachedApex(-0.2));
    }
}
