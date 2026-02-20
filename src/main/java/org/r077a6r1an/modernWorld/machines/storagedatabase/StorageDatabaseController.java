package org.r077a6r1an.modernWorld.machines.storagedatabase;

import org.bukkit.configuration.file.YamlConfiguration;
import org.r077a6r1an.modernWorld.ModernWorld;

import java.io.File;
import java.util.List;

public class StorageDatabaseController {
    private final ModernWorld plugin;
    private final StorageDatabaseManager manager;
    private final StorageGUIManager guiManager;
    private final StorageDatabaseChestController chestController;

    public StorageDatabaseController(ModernWorld plugin) {
        this.plugin = plugin;
        this.plugin.getLog().debug("Initializing StorageDatabase setup.");
        final int idleTimeout = 5 * 60 * 1000;
        this.manager = new StorageDatabaseManager(this.plugin, idleTimeout);
        this.chestController = new StorageDatabaseChestController(this.plugin);
        this.guiManager = new StorageGUIManager(this.plugin);

        // manager handshake
        this.manager.setGuiManager(this.guiManager);
        this.guiManager.setManager(this.manager);
    }

    public void start() {
        this.registerDatabases();
        this.plugin.getLog().debug("Start StorageDatabaseController...");
        this.chestController.start(this.manager);
        new BookKeyListener(this.manager, this.plugin, this).start();
        new PlayerInventoryListener(this.plugin, this).start();
    }

    public void stop() {
        this.plugin.getLog().debug("Stop StorageDatabaseController...");
        this.manager.unloadAll();
    }

    private void registerDatabases() {
        this.plugin.saveResource("db.yml", false);
        File f = new File(this.plugin.getDataFolder(), "db.yml");
        YamlConfiguration config = YamlConfiguration.loadConfiguration(f);
        List<String> dbs = config.getStringList("databases");

        for(var db: dbs) {
            this.manager.registerDatabase(db);
        }
    }

    StorageGUIManager getGUIManager() {
        return this.guiManager;
    }
}
