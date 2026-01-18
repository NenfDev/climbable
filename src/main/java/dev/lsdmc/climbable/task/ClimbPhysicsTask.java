package dev.lsdmc.climbable.task;

import dev.lsdmc.climbable.ClimbableBlocks;
import dev.lsdmc.climbable.manager.ClimbableManager;
import dev.lsdmc.climbable.model.ClimbableBlock;
import dev.lsdmc.climbable.model.ClimbingStyle;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.BoundingBox;
import org.bukkit.util.Vector;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class ClimbPhysicsTask extends BukkitRunnable {
    private final ClimbableBlocks plugin;
    private final ClimbableManager manager;
    private final Map<UUID, Session> sessions = new HashMap<>();

    public ClimbPhysicsTask(ClimbableBlocks plugin) {
        this.plugin = plugin;
        this.manager = plugin.manager();
    }

    @Override
    public void run() {
        for (Player p : Bukkit.getOnlinePlayers()) {
            if (plugin.requirePerms() && !p.hasPermission("climbable.climb")) {
                sessions.remove(p.getUniqueId());
                continue;
            }
            proc(p);
        }
    }

    public boolean isClimbing(UUID id) { return sessions.containsKey(id); }

    private void proc(Player p) {
        Ctx ctx = findCtx(p);
        UUID id = p.getUniqueId();
        Session s = sessions.get(id);
        if (ctx == null) {
            if (s != null && System.currentTimeMillis() - s.lastClimb < 100 && p.getVelocity().getY() > 0) ctx = s.lastCtx;
            else { sessions.remove(id); return; }
        }
        if (s == null && p.isOnGround() && !climbingUp(p, ctx)) return;
        if (s == null) s = sessions.computeIfAbsent(id, k -> new Session());
        s.lastCtx = ctx;
        phys(p, s, ctx);
    }

    private void phys(Player p, Session s, Ctx ctx) {
        Block b = ctx.block;
        if (dismount(p, ctx) || (p.isSneaking() && p.getLocation().add(0, -0.1, 0).getBlock().getType().isSolid())) {
            sessions.remove(p.getUniqueId());
            return;
        }

        double vY = -0.05;
        if (p.isSneaking()) vY = 0;
        else if (climbingUp(p, ctx)) {
            vY = plugin.climbSpeed();
            if (nearTop(p, b)) vY += 0.2;
        } else if (climbingDown(p)) vY = -plugin.descendSpeed();

        Vector v = p.getVelocity();
        if (!ctx.style.circular()) {
            BlockFace f = face(p, b);
            Vector target = b.getLocation().add(0.5, 0, 0.5).add(f.getDirection().multiply(0.35 + ctx.style.radius())).toVector();
            v.add(target.subtract(p.getLocation().toVector()).setY(0).multiply(0.2));
        }

        double sH = plugin.horizSpeed();
        Vector h = v.setY(0);
        if (h.length() > sH) h.normalize().multiply(sH);

        p.setVelocity(h.setY(vY));
        p.setFallDistance(0);
        s.lastClimb = System.currentTimeMillis();
        effects(p, s, ctx, vY);
    }

    private boolean dismount(Player p, Ctx ctx) {
        Vector look = p.getLocation().getDirection().setY(0);
        if (look.lengthSquared() < 0.01) return false;
        look.normalize();
        Vector toB = ctx.block.getLocation().add(0.5, 0, 0.5).subtract(p.getLocation()).toVector().setY(0);
        if (toB.lengthSquared() > 0.01) {
            if (look.dot(toB.normalize()) < -0.4) return p.getVelocity().setY(0).dot(look) > 0.1;
        }
        return false;
    }

    private boolean climbingUp(Player p, Ctx ctx) {
        if (p.getVelocity().getY() > 0.1) return true;
        int d = dir(p);
        float pt = p.getLocation().getPitch();
        return d == 1 ? pt < 45 : d == -1 && pt >= 45;
    }

    private boolean climbingDown(Player p) {
        int d = dir(p);
        float pt = p.getLocation().getPitch();
        return d == 1 ? pt >= 45 : d == -1 && pt < 45;
    }

    private int dir(Player p) {
        Vector f = p.getLocation().getDirection().setY(0);
        Vector v = p.getVelocity().setY(0);
        if (v.lengthSquared() < 0.001 || f.lengthSquared() < 0.01) return 0;
        double dot = v.dot(f.normalize());
        return dot > 0.01 ? 1 : dot < -0.01 ? -1 : 0;
    }

    private boolean nearTop(Player p, Block b) {
        if (manager.get(b.getRelative(BlockFace.UP).getType()) != null) return false;
        double d = b.getY() + 1.0 - p.getLocation().getY();
        if (d < 0 || d > 0.5) return false;
        return b.getRelative(BlockFace.UP).getType().isSolid() || b.getRelative(face(p, b).getOppositeFace()).getRelative(BlockFace.UP).getType().isSolid();
    }

    private BlockFace face(Player p, Block b) {
        Location pL = p.getLocation(), bL = b.getLocation().add(0.5, 0, 0.5);
        double dx = pL.getX() - bL.getX(), dz = pL.getZ() - bL.getZ();
        return Math.abs(dx) > Math.abs(dz) ? (dx > 0 ? BlockFace.EAST : BlockFace.WEST) : (dz > 0 ? BlockFace.SOUTH : BlockFace.NORTH);
    }

    private void effects(Player p, Session s, Ctx ctx, double vY) {
        long now = System.currentTimeMillis();
        if (Math.abs(vY) > 0.05) {
            if (now - s.lastSound > 400) {
                p.getWorld().playSound(p.getLocation(), ctx.block.getType() == Material.CHAIN ? Sound.BLOCK_CHAIN_STEP : Sound.BLOCK_LADDER_STEP, 0.5f, 1.2f);
                s.lastSound = now;
            }
            if (now - s.lastPart > 100) {
                Vector dir = p.getLocation().getDirection().setY(0);
                if (dir.lengthSquared() > 0.01) dir.normalize();
                p.getWorld().spawnParticle(Particle.CRIT, p.getEyeLocation().subtract(0, 0.5, 0).add(dir.multiply(0.3)), 1, 0.05, 0.05, 0.05, 0.01);
                s.lastPart = now;
            }
        }
    }

    private Ctx findCtx(Player p) {
        BoundingBox pBox = p.getBoundingBox();
        BoundingBox checkBox = pBox.clone().expand(0.5);
        for (int x = checkBox.getMin().getBlockX(); x <= checkBox.getMax().getBlockX(); x++) {
            for (int y = checkBox.getMax().getBlockY(); y >= checkBox.getMin().getBlockY(); y--) {
                for (int z = checkBox.getMin().getBlockZ(); z <= checkBox.getMax().getBlockZ(); z++) {
                    Block b = p.getWorld().getBlockAt(x, y, z);
                    ClimbableBlock cb = manager.get(b.getType());
                    if (cb != null && pBox.overlaps(b.getBoundingBox().expand(cb.style().radius(), 0.3, cb.style().radius()))) {
                        return new Ctx(b, cb.style());
                    }
                }
            }
        }
        return null;
    }

    private record Ctx(Block block, ClimbingStyle style) {}
    private static class Session { long lastSound, lastPart, lastClimb; Ctx lastCtx; }
}
