package org.r077a6r1an.modernWorld.machines.storagedatabase;

import org.r077a6r1an.modernWorld.ModernWorld;

public class StorageDatabaseController {
    private final ModernWorld plugin;
    private final StorageDatabaseManager manager;
    private final StorageDatabaseChestController chestController;

    public StorageDatabaseController(ModernWorld plugin) {
        this.plugin = plugin;
        this.plugin.getLog().debug("Initializing StorageDatabase setup.");
        final int idleTimeout = 5 * 60 * 100;
        this.manager = new StorageDatabaseManager(this.plugin, idleTimeout);
        this.chestController = new StorageDatabaseChestController(this.plugin);
    }

    public void start() {
        this.plugin.getLog().debug("Start StorageDatabaseController...");
        this.chestController.start(this.manager);
    }

    public void stop() {
        this.plugin.getLog().debug("Stop StorageDatabaseController...");
        this.manager.unloadAll();
    }
}
