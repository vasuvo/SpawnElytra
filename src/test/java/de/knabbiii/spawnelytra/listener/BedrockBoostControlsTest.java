package de.knabbiii.spawnelytra.listener;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.bukkit.util.Vector;
import org.junit.jupiter.api.Test;

class BedrockBoostControlsTest {

    @Test
    void lookingUpIsKept() {
        Vector look = new Vector(0.6, 0.8, 0);
        assertEquals(look, BedrockBoostControls.autoBoostDirection(look));
    }

    @Test
    void lookingDownStillClimbsInTheSameHeading() {
        Vector result = BedrockBoostControls.autoBoostDirection(new Vector(0.3, -0.9, 0.4).normalize());
        assertTrue(result.getY() > 0);
        assertEquals(1.0, result.length(), 1.0e-9);
        assertEquals(3.0 / 4.0, result.getX() / result.getZ(), 1.0e-9);
    }

    @Test
    void lookingStraightDownGoesUp() {
        assertEquals(new Vector(0, 1, 0), BedrockBoostControls.autoBoostDirection(new Vector(0, -1, 0)));
    }
}
