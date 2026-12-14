package de.knabbiii.spawnelytra.listener;

import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerEvent;
import org.bukkit.plugin.Plugin;
import org.bukkit.util.Vector;

import java.lang.reflect.Method;
import java.util.function.Consumer;

/**
 * ATDisc: extra ways for Bedrock players to boost. They have no off-hand key, and which other
 * controls work in mid-air depends on their device.
 */
final class BedrockBoostControls {

    /** Lowest upward part of the direction for an automatic boost, so it never drives into the ground. */
    private static final double MIN_AUTO_CLIMB = 0.15;

    private BedrockBoostControls() {}

    /**
     * Calls {@code onJump} each time a player presses jump, also in mid-air. The event is newer than the
     * API this plugin compiles against, hence the reflection.
     *
     * @return false if this server doesn't have the event
     */
    @SuppressWarnings("unchecked")
    static boolean registerJumpPress(Plugin plugin, Listener owner, Consumer<Player> onJump) {
        try {
            Class<? extends Event> eventClass =
                    (Class<? extends Event>) Class.forName("org.bukkit.event.player.PlayerInputEvent");
            Method newInput = eventClass.getMethod("getInput");
            Method currentInput = Player.class.getMethod("getCurrentInput");
            Method isJump = Class.forName("org.bukkit.Input").getMethod("isJump");

            plugin.getServer().getPluginManager().registerEvent(eventClass, owner, EventPriority.MONITOR, (listener, event) -> {
                if (!eventClass.isInstance(event)) return;
                Player player = ((PlayerEvent) event).getPlayer();
                try {
                    // The player's current input is still the one from before this event
                    if ((boolean) isJump.invoke(newInput.invoke(event))
                            && !(boolean) isJump.invoke(currentInput.invoke(player))) {
                        onJump.accept(player);
                    }
                } catch (ReflectiveOperationException e) {
                    throw new IllegalStateException("Reading the jump key failed", e);
                }
            }, plugin);
            return true;
        } catch (ReflectiveOperationException e) {
            return false;
        }
    }

    /** Where the player looks, but at least slightly upward. */
    static Vector autoBoostDirection(Vector look) {
        if (look.getY() >= MIN_AUTO_CLIMB) return look.clone();
        double horizontal = Math.hypot(look.getX(), look.getZ());
        if (horizontal < 1.0e-4) return new Vector(0, 1, 0); // looking straight down
        double scale = Math.sqrt(1 - MIN_AUTO_CLIMB * MIN_AUTO_CLIMB) / horizontal;
        return new Vector(look.getX() * scale, MIN_AUTO_CLIMB, look.getZ() * scale);
    }
}
