package org.r077a6r1an.modernWorld;

import org.bukkit.block.Furnace;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.configuration.serialization.ConfigurationSerialization;
import org.bukkit.plugin.java.JavaPlugin;
import org.r077a6r1an.modernWorld.machines.AutoPlanter;
import org.r077a6r1an.modernWorld.machines.BreakerLaser;
import org.r077a6r1an.modernWorld.machines.FurnaceUplift;
import org.r077a6r1an.modernWorld.machines.storagedatabase.StorageDatabase;
import org.r077a6r1an.modernWorld.machines.storagedatabase.StorageDatabaseController;
import org.r077a6r1an.modernWorld.recipes.ConcreteRecipes;
import org.r077a6r1an.modernWorld.recipes.NetherWartRecipes;
import org.r077a6r1an.modernWorld.util.Logger;

import java.io.File;

public final class ModernWorld extends JavaPlugin {

    private final Logger logger = new Logger(this, Logger.LogLevel.DEBUG);

    private StorageDatabaseController storageDatabase;

    public Logger getLog() {
        return this.logger;
    }

    private void initLogger() {
        File f = new File(this.getDataFolder(), "config.yml");
        YamlConfiguration config = YamlConfiguration.loadConfiguration(f);
        String loglevel = config.getString("loglevel");

        try{
            Logger.LogLevel lvl = Logger.LogLevel.valueOf(loglevel);
            this.logger.setLogLevel(lvl);
        }catch(IllegalArgumentException e) {
            logger.err("Illegal config value for loglevel: " + loglevel);
        }
    }

    @Override
    public void onEnable() {
        // Plugin startup logic
        this.getLog().info("Initializing ModernWorld.");
        ConfigurationSerialization.registerClass(StorageDatabase.class, "StorageDatabase");
        this.saveResource("config.yml", false);
        this.initLogger();

        // Add recipes
        ConcreteRecipes.registerConcreteRecipes(this);
        NetherWartRecipes.registerNetherWartRecipes(this);

        // Activate breaker laser
        new BreakerLaser(this);

        // Activate furnace uplift
        new FurnaceUplift(this).start();

        // Activate Auto planter
        new AutoPlanter(this);

        // Activate storage database
        this.storageDatabase = new StorageDatabaseController(this);
        this.storageDatabase.start();
    }

    @Override
    public void onDisable() {
        // Plugin shutdown logic
        this.getLog().info("Deinitializing ModernWorld.");
        this.storageDatabase.stop();
    }
}
