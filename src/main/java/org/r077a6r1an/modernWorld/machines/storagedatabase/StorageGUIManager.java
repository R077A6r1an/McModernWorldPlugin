package org.r077a6r1an.modernWorld.machines.storagedatabase;

import org.bukkit.entity.Player;
import org.r077a6r1an.modernWorld.ModernWorld;

import java.util.HashMap;
import java.util.Map;

public class StorageGUIManager {
    private Map<Player, ViewContext> views = new HashMap<>();
    private StorageDatabaseManager manager;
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
}
