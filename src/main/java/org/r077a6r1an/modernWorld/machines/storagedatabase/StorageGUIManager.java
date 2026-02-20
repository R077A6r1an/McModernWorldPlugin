package org.r077a6r1an.modernWorld.machines.storagedatabase;

import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.r077a6r1an.modernWorld.ModernWorld;

import java.util.HashMap;
import java.util.Map;

public class StorageGUIManager {
    private final Map<Player, ViewContext> views = new HashMap<>();
    private StorageDatabaseManager manager = null;
    private final ModernWorld plugin;

    StorageGUIManager(ModernWorld plugin) {
        this.plugin = plugin;
    }

    void setManager(StorageDatabaseManager manager) {
        this.manager = manager;
    }

    void hookUpdate(String dbName) {
        this.plugin.getLog().debug("Hooked storage GUI Manager.");
        for(var view: this.views.entrySet()) {
            // Update view
            if(view.getValue().getDbName().equals(dbName)) {
                view.getValue().updateView();
            }
        }
    }

    void open(Player player, String dbName) {
        this.plugin.getLog().debug("Opened database " + dbName + " for player " + player.getName());
        var context = new ViewContext(this.manager, player, dbName);
        this.views.put(player, context);
        context.open();
        this.plugin.getLog().debug("Currently " + this.views.size() + " viewers are registered.");
    }

    void close(Player player) {
        this.plugin.getLog().debug("Closing database for player " + player.getName());
        if(!this.views.containsKey(player)) return;
        this.views.remove(player);
        this.plugin.getLog().debug("Currently " + this.views.size() + " viewers are registered.");
    }

    void hookInventoryClick(InventoryClickEvent event, Player player) {
        if(!this.views.containsKey(player)) return;

        this.plugin.getLog().debug("Player " + player.getName() + " interacted with database.");
        this.views.get(player).hookInventoryClick(event);
    }
}
