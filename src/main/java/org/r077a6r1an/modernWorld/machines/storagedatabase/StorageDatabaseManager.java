package org.r077a6r1an.modernWorld.machines.storagedatabase;

import org.bukkit.Bukkit;
import org.bukkit.configuration.file.YamlConfiguration;
import org.r077a6r1an.modernWorld.ModernWorld;

import java.io.File;
import java.io.IOException;
import java.util.HashSet;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class StorageDatabaseManager {
    private final File storageFolder;
    private final Map<String, StorageDatabase> cache = new ConcurrentHashMap<>();
    private final Map<String, Long> lastAccess = new ConcurrentHashMap<>();
    private final HashSet<String> databases = new HashSet<>();
    private StorageGUIManager guiManager;

    private final long idleTimeoutMs;

    private final ModernWorld plugin;

    StorageDatabaseManager(ModernWorld plugin, long idleTimeoutMs) {
        this.plugin = plugin;
        this.storageFolder = new File(plugin.getDataFolder(), "storage");
        if(!this.storageFolder.exists()) this.storageFolder.mkdirs();
        this.idleTimeoutMs = idleTimeoutMs;

        // Schedule evict task
        Bukkit.getScheduler().runTaskTimer(plugin, this::evictIdleStorages, 1200, 1200);
    }

    ModernWorld getPlugin() {
        return this.plugin;
    }

    void setGuiManager(StorageGUIManager guiManager) {
        this.guiManager = guiManager;
    }

    public void registerDatabase(String name) {
        this.databases.add(name);
    }

    public boolean hasDatabase(String name) {
        return this.databases.contains(name);
    }

    public HashSet<String> getDatabases() {
        return this.databases;
    }

    public synchronized StorageDatabase getStorage(String name) {
        StorageDatabase storage = cache.get(name);
        if (storage == null) {
            // If no such database, return
            if(!this.databases.contains(name)) return null;
            storage = loadFromFile(name);
            cache.put(name, storage);
        }

        lastAccess.put(name, System.currentTimeMillis());
        return storage;
    }

    public synchronized void saveStorage(String name) {
        var storage = cache.get(name);
        if (storage != null) {
            saveToFile(name, storage);
        }
    }

    public synchronized void saveAll() {
        for (var entry : cache.entrySet()) {
            saveToFile(entry.getKey(), entry.getValue());
        }
    }

    public synchronized void unloadAll() {
        saveAll();
        cache.clear();
        lastAccess.clear();
    }

    private StorageDatabase loadFromFile(String name) {
        File file = new File(storageFolder, name + ".yml");
        StorageDatabase db;

        if (!file.exists()) {
            db = new StorageDatabase(name); // empty storage
        }else {
            YamlConfiguration config = YamlConfiguration.loadConfiguration(file);
            db = (StorageDatabase) config.get("storage");
            if(db == null) return null;
        }

        db.setManager(this);
        return db;
    }

    private void saveToFile(String name, StorageDatabase storage) {
        File file = new File(storageFolder, name + ".yml");
        YamlConfiguration config = new YamlConfiguration();
        config.set("storage", storage);

        try {
            config.save(file);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void evictIdleStorages() {
        long now = System.currentTimeMillis();

        for (String name : new HashSet<>(cache.keySet())) {
            long last = lastAccess.getOrDefault(name, now);
            if (now - last > idleTimeoutMs) {
                this.plugin.getLog().debug("Unloading database " + name);
                saveStorage(name);
                cache.remove(name);
                lastAccess.remove(name);
            }
        }
    }

    void saveModified() {
        long now = System.currentTimeMillis();
        for(var modified: this.lastAccess.entrySet()) {
            if(now - modified.getValue() < 1000) {
                this.saveStorage(modified.getKey());
            }
        }
    }

    void hookUpdate(String dbName) {
        this.plugin.getLog().debug("Database `" + dbName + "` registered changes.");
        this.guiManager.hookUpdate(dbName);
    }
}
