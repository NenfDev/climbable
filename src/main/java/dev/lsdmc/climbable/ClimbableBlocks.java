package dev.lsdmc.climbable;

import dev.lsdmc.climbable.command.ClimbCommand;
import dev.lsdmc.climbable.listener.ClimbListener;
import dev.lsdmc.climbable.manager.ClimbableManager;
import dev.lsdmc.climbable.task.ClimbPhysicsTask;
import org.bukkit.plugin.java.JavaPlugin;

public class ClimbableBlocks extends JavaPlugin {
    private static ClimbableBlocks instance;
    private ClimbableManager manager;
    private ClimbPhysicsTask task;
    private double climbSpeed, descendSpeed, horizSpeed;
    private boolean requirePerms;

    public ClimbableManager manager() { return manager; }
    public ClimbPhysicsTask task() { return task; }
    public double climbSpeed() { return climbSpeed; }
    public double descendSpeed() { return descendSpeed; }
    public double horizSpeed() { return horizSpeed; }
    public boolean requirePerms() { return requirePerms; }

    @Override
    public void onEnable() {
        instance = this;
        saveDefaultConfig();
        load();
        manager = new ClimbableManager(this);
        task = new ClimbPhysicsTask(this);
        task.runTaskTimer(this, 1L, 1L);
        getServer().getPluginManager().registerEvents(new ClimbListener(this), this);
        getCommand("climb").setExecutor(new ClimbCommand(this));
    }

    @Override
    public void onDisable() {
        if (manager != null) manager.save();
        instance = null;
    }

    public void load() {
        reloadConfig();
        var cfg = getConfig();
        climbSpeed = cfg.getDouble("climb-speed", 0.2);
        descendSpeed = cfg.getDouble("descend-speed", 0.15);
        horizSpeed = cfg.getDouble("horizontal-speed", 0.1);
        requirePerms = cfg.getBoolean("require-permission", false);
    }

    public static ClimbableBlocks get() { return instance; }
}
