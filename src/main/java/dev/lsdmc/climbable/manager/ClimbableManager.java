package dev.lsdmc.climbable.manager;

import dev.lsdmc.climbable.ClimbableBlocks;
import dev.lsdmc.climbable.model.ClimbableBlock;
import dev.lsdmc.climbable.model.ClimbingStyle;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.util.*;

public class ClimbableManager {
    private final ClimbableBlocks plugin;
    private final Map<Material, ClimbableBlock> registry = new EnumMap<>(Material.class);
    private File file;
    private YamlConfiguration cfg;

    public Map<Material, ClimbableBlock> registry() { return registry; }

    public ClimbableManager(ClimbableBlocks plugin) {
        this.plugin = plugin;
        init();
    }

    private void init() {
        file = new File(plugin.getDataFolder(), "data.yml");
        if (!file.exists()) {
            plugin.getDataFolder().mkdirs();
            plugin.saveResource("data.yml", false);
        }
        cfg = YamlConfiguration.loadConfiguration(file);
        load();
    }

    public void load() {
        registry.clear();
        ConfigurationSection sec = cfg.getConfigurationSection("climbable-blocks");
        if (sec == null) {
            defaults();
            return;
        }

        for (String key : sec.getKeys(false)) {
            Material m = Material.matchMaterial(key);
            if (m == null) continue;
            ClimbingStyle s = ClimbingStyle.from(sec.getString(key + ".style"));
            registry.put(m, new ClimbableBlock(m, s));
        }
    }

    private void defaults() {
        register(Material.CHAIN, ClimbingStyle.CIRCULAR);
        register(Material.END_ROD, ClimbingStyle.CIRCULAR);
        register(Material.LIGHTNING_ROD, ClimbingStyle.CIRCULAR);
    }

    public void save() {
        cfg.set("climbable-blocks", null);
        registry.forEach((m, b) -> cfg.set("climbable-blocks." + m.name() + ".style", b.style().name()));
        try {
            cfg.save(file);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public boolean register(Material m, ClimbingStyle s) {
        boolean isNew = !registry.containsKey(m);
        registry.put(m, new ClimbableBlock(m, s));
        save();
        return isNew;
    }

    public boolean unregister(Material m) {
        if (registry.remove(m) != null) {
            save();
            return true;
        }
        return false;
    }

    public ClimbableBlock get(Material m) { return registry.get(m); }

    public Set<Material> materials() { return Collections.unmodifiableSet(registry.keySet()); }

    public void reload() {
        cfg = YamlConfiguration.loadConfiguration(file);
        load();
    }
}
