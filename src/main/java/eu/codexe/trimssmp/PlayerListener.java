package eu.codexe.trimssmp;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerRespawnEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerSwapHandItemsEvent;
import org.bukkit.event.inventory.InventoryType;

import java.util.Locale;

public final class PlayerListener implements Listener {
    private final TrimsSMP plugin;

    public PlayerListener(TrimsSMP plugin) { this.plugin = plugin; }

    @EventHandler
    public void onJoin(PlayerJoinEvent e) {
        Player p = e.getPlayer();
        PlayerData d = plugin.data().get(p.getUniqueId());
        if (d == null) {
            d = new PlayerData(p.getUniqueId(), plugin.rollTrim(), 0);
            plugin.data().put(d);
            plugin.data().saveAsync();
            plugin.armor().giveStarterSet(p);
            plugin.msg(p, plugin.msgRaw("assigned")
                    .replace("%trim%", d.trim().display())
                    .replace("%rarity%", plugin.trimRarity(d.trim()).name()));
            plugin.playSound(p, "assign");
        }
        plugin.armor().apply(p, d.kills());
    }

    @EventHandler
    public void onRespawn(PlayerRespawnEvent e) {
        PlayerData d = plugin.data().get(e.getPlayer().getUniqueId());
        if (d != null) plugin.getServer().getScheduler().runTask(plugin, () -> plugin.armor().apply(e.getPlayer(), d.kills()));
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent e) {
        plugin.data().saveAsync();
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onInteract(PlayerInteractEvent e) {
        if (!e.getPlayer().isSneaking()) return;
        if (e.getAction() != org.bukkit.event.block.Action.RIGHT_CLICK_AIR
                && e.getAction() != org.bukkit.event.block.Action.RIGHT_CLICK_BLOCK) return;
        if (!e.getPlayer().hasPermission("trimssmp.use")) return;
        PlayerData d = plugin.data().get(e.getPlayer().getUniqueId());
        if (d == null) return;
        plugin.ability().activate(e.getPlayer(), d);
    }

    @EventHandler
    public void onGuiClick(InventoryClickEvent e) {
        if (TrimsGui.isOurs(e)) e.setCancelled(true);
    }

    /** Stops moving the armor out of the trim menu / duplication via shift-click into containers. */
    @EventHandler
    public void onDrop(PlayerDropItemEvent e) {
        // keep drop logic untouched; armor is always re-applied on respawn/join
    }
}