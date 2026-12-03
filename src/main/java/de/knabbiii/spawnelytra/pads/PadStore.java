package de.knabbiii.spawnelytra.pads;

import org.bukkit.block.Block;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.Plugin;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * The registered jump pads, persisted to {@code pads.yml} in the plugin folder.
 *
 * <p>Like {@code area.yml}, this is a machine-managed file kept apart from config.yml, because
 * saving a {@code YamlConfiguration} drops comments. Pads are edited in game with
 * {@code /spawnelytra pad ...}. All methods run on the main thread.
 */
public final class PadStore {

    private static final String FILE_NAME = "pads.yml";

    private final Plugin plugin;
    private final Map<String, JumpPad> pads = new LinkedHashMap<>();

    public PadStore(Plugin plugin) {
        this.plugin = plugin;
        load();
    }

    private File file() {
        return new File(plugin.getDataFolder(), FILE_NAME);
    }

    private void load() {
        pads.clear();
        YamlConfiguration yaml = YamlConfiguration.loadConfiguration(file());
        for (Map<?, ?> entry : yaml.getMapList("pads")) {
            try {
                JumpPad pad = new JumpPad(
                        String.valueOf(entry.get("world")),
                        ((Number) entry.get("x")).intValue(),
                        ((Number) entry.get("y")).intValue(),
                        ((Number) entry.get("z")).intValue(),
                        LaunchMath.clampPower(((Number) entry.get("power")).doubleValue()));
                pads.put(pad.key(), pad);
            } catch (RuntimeException e) {
                plugin.getLogger().warning("Skipping malformed jump pad in pads.yml: " + entry);
            }
        }
    }

    private void save() {
        List<Map<String, Object>> list = new ArrayList<>();
        for (JumpPad pad : pads.values()) {
            Map<String, Object> entry = new LinkedHashMap<>();
            entry.put("world", pad.world());
            entry.put("x", pad.x());
            entry.put("y", pad.y());
            entry.put("z", pad.z());
            entry.put("power", pad.power());
            list.add(entry);
        }
        YamlConfiguration yaml = new YamlConfiguration();
        yaml.set("pads", list);
        try {
            yaml.save(file());
        } catch (IOException e) {
            plugin.getLogger().severe("Failed to save " + FILE_NAME + ": " + e.getMessage());
        }
    }

    public JumpPad at(Block block) {
        return pads.get(JumpPad.key(block.getWorld().getName(), block.getX(), block.getY(), block.getZ()));
    }

    /** Adds or replaces the pad at the pad's position. */
    public void put(JumpPad pad) {
        pads.put(pad.key(), pad);
        save();
    }

    /** @return the removed pad, or null if there was none at that block */
    public JumpPad remove(Block block) {
        JumpPad removed = pads.remove(JumpPad.key(block.getWorld().getName(), block.getX(), block.getY(), block.getZ()));
        if (removed != null) {
            save();
        }
        return removed;
    }

    public Collection<JumpPad> all() {
        return Collections.unmodifiableCollection(pads.values());
    }
}
