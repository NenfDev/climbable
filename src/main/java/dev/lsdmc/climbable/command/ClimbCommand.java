package dev.lsdmc.climbable.command;

import dev.lsdmc.climbable.ClimbableBlocks;
import dev.lsdmc.climbable.manager.ClimbableManager;
import dev.lsdmc.climbable.model.ClimbableBlock;
import dev.lsdmc.climbable.model.ClimbingStyle;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class ClimbCommand implements CommandExecutor, TabCompleter {
    private final ClimbableBlocks plugin;
    private final ClimbableManager mm;

    public ClimbCommand(ClimbableBlocks plugin) {
        this.plugin = plugin;
        this.mm = plugin.manager();
    }

    @Override
    public boolean onCommand(CommandSender s, Command cmd, String l, String[] args) {
        if (args.length == 0) return help(s, l);
        return switch (args[0].toLowerCase()) {
            case "tag" -> tag(s, args);
            case "untag" -> untag(s, args);
            case "list" -> list(s);
            case "reload" -> reload(s);
            case "info" -> info(s, args);
            default -> help(s, l);
        };
    }

    private boolean tag(CommandSender s, String[] args) {
        if (!s.hasPermission("climbable.admin")) return msg(s, "§cNo permission");
        if (args.length < 2) return msg(s, "§cUsage: /climb tag <material> [style]");
        Material m = Material.matchMaterial(args[1]);
        if (m == null || !m.isBlock()) return msg(s, "§cInvalid block: " + args[1]);
        ClimbingStyle style = args.length >= 3 ? ClimbingStyle.from(args[2]) : ClimbingStyle.CIRCULAR;
        boolean isNew = mm.register(m, style);
        return msg(s, "§6[Climbable] §a" + m.name() + " " + (isNew ? "tagged" : "updated") + " as " + style.name());
    }

    private boolean untag(CommandSender s, String[] args) {
        if (!s.hasPermission("climbable.admin")) return msg(s, "§cNo permission");
        if (args.length < 2) return msg(s, "§cUsage: /climb untag <material>");
        Material m = Material.matchMaterial(args[1]);
        if (m == null) return msg(s, "§cInvalid material: " + args[1]);
        if (mm.unregister(m)) return msg(s, "§6[Climbable] §a" + m.name() + " untagged");
        return msg(s, "§c" + m.name() + " not registered");
    }

    private boolean list(CommandSender s) {
        if (!s.hasPermission("climbable.admin")) return msg(s, "§cNo permission");
        var reg = mm.registry();
        if (reg.isEmpty()) return msg(s, "§6[Climbable] §7No blocks registered");
        s.sendMessage("§6[Climbable] §7Registered blocks:");
        reg.forEach((m, b) -> s.sendMessage(" §7• §e" + m.name() + " §7→ §b" + b.style().name()));
        return true;
    }

    private boolean info(CommandSender s, String[] args) {
        if (args.length < 2) return msg(s, "§cUsage: /climb info <material>");
        Material m = Material.matchMaterial(args[1]);
        if (m == null) return msg(s, "§cInvalid material: " + args[1]);
        ClimbableBlock b = mm.get(m);
        if (b == null) return msg(s, "§c" + m.name() + " not registered");
        s.sendMessage("§6[Climbable] §7Info: §e" + m.name());
        s.sendMessage(" §7Style: §b" + b.style().name());
        s.sendMessage(" §7Grab Radius: §b" + b.style().radius());
        return true;
    }

    private boolean reload(CommandSender s) {
        if (!s.hasPermission("climbable.admin")) return msg(s, "§cNo permission");
        plugin.load();
        mm.reload();
        return msg(s, "§6[Climbable] §aReloaded");
    }

    private boolean help(CommandSender s, String l) {
        s.sendMessage("§6[Climbable] §7Commands:");
        s.sendMessage(" §e/" + l + " tag <mat> [style]");
        s.sendMessage(" §e/" + l + " untag <mat>");
        s.sendMessage(" §e/" + l + " list");
        s.sendMessage(" §e/" + l + " info <mat>");
        s.sendMessage(" §e/" + l + " reload");
        return true;
    }

    private boolean msg(CommandSender s, String m) { s.sendMessage(m); return true; }

    @Override
    public List<String> onTabComplete(CommandSender s, Command cmd, String a, String[] args) {
        List<String> res = new ArrayList<>();
        if (args.length == 1) res.addAll(Arrays.asList("tag", "untag", "list", "info", "reload"));
        else if (args.length == 2) {
            String sub = args[0].toLowerCase();
            if (sub.equals("tag")) Arrays.stream(Material.values()).filter(Material::isBlock).map(Enum::name).filter(n -> n.toLowerCase().startsWith(args[1].toLowerCase())).forEach(res::add);
            else if (sub.equals("untag") || sub.equals("info")) mm.materials().stream().map(Enum::name).filter(n -> n.toLowerCase().startsWith(args[1].toLowerCase())).forEach(res::add);
        } else if (args.length == 3 && args[0].equalsIgnoreCase("tag")) Arrays.stream(ClimbingStyle.values()).map(Enum::name).filter(n -> n.toLowerCase().startsWith(args[2].toLowerCase())).forEach(res::add);
        return res;
    }
}
