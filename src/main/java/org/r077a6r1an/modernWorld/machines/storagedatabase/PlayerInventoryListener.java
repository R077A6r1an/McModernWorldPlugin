package org.r077a6r1an.modernWorld.machines.storagedatabase;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.r077a6r1an.modernWorld.ModernWorld;

public class PlayerInventoryListener implements Listener {
    private final StorageDatabaseController controller;
    private final ModernWorld plugin;

    public PlayerInventoryListener(ModernWorld plugin, StorageDatabaseController controller) {
        this.controller = controller;
        this.plugin = plugin;
    }

    public void start() {
        Bukkit.getServer().getPluginManager().registerEvents(this, this.plugin);
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player player)) return;
        // TODO
    }

    @EventHandler
    public void onInventoryClose(InventoryCloseEvent event) {
        if(!(event.getPlayer() instanceof Player player)) return;
        this.controller.getGUIManager().close(player);
    }
}
