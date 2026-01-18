package dev.lsdmc.climbable.listener;

import dev.lsdmc.climbable.ClimbableBlocks;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;

import static org.bukkit.event.entity.EntityDamageEvent.DamageCause.FALL;

public record ClimbListener(ClimbableBlocks plugin) implements Listener {
    @EventHandler(priority = EventPriority.HIGH)
    public void onFall(EntityDamageEvent e) {
        if (e.getEntity() instanceof Player p && e.getCause() == FALL) {
            if (plugin.task() != null && plugin.task().isClimbing(p.getUniqueId())) e.setCancelled(true);
        }
    }
}
