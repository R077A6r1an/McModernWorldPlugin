package org.r077a6r1an.modernWorld.machines.storagedatabase;

import org.bukkit.Bukkit;
import org.bukkit.Chunk;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockState;
import org.bukkit.block.Chest;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.block.BlockRedstoneEvent;
import org.bukkit.event.world.ChunkLoadEvent;
import org.bukkit.event.world.ChunkUnloadEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.r077a6r1an.modernWorld.ModernWorld;
import net.kyori.adventure.text.TextComponent;

import java.util.HashSet;
import java.util.Set;

public class StorageDatabaseChestController implements Listener {

    private final ModernWorld plugin;
    private final Set<Location> trackedRedstoneChests = new HashSet<>();
    private StorageDatabaseManager manager = null;

    StorageDatabaseChestController(ModernWorld plugin) {this.plugin = plugin;}

    public void start(StorageDatabaseManager manager) {
        // Register events
        Bukkit.getPluginManager().registerEvents(this, plugin);

        this.manager = manager;

        // Run transfer logic every minute
        Bukkit.getScheduler().runTaskTimer(plugin, this::tick, 0L, 1200L);

        plugin.getLog().info("StorageDatabaseChestController initialized.");
    }

    @EventHandler
    public void onBlockPlace(BlockPlaceEvent event) {
        if(event.getBlockPlaced().getType() == Material.TRAPPED_CHEST) {
            plugin.getLog().debug("Trapped chest placed.");
            trackedRedstoneChests.add(event.getBlockPlaced().getLocation());
        }
    }

    @EventHandler
    public void onBlockBreak(BlockBreakEvent event) {
        if(event.getBlock().getType() == Material.TRAPPED_CHEST) {
            plugin.getLog().debug("Trapped chest broken.");
            trackedRedstoneChests.remove(event.getBlock().getLocation());
        }
    }

    @EventHandler
    public void onChunkLoad(ChunkLoadEvent event) {
        Chunk chunk = event.getChunk();
        Bukkit.getScheduler().runTask(plugin, () -> {
            for (BlockState state : chunk.getTileEntities()) {
                if(state.getBlock().getType() == Material.TRAPPED_CHEST) {
                    plugin.getLog().debug("Trapped chest loaded.");
                    trackedRedstoneChests.add(state.getLocation());
                }
            }
        });
    }

    @EventHandler
    public void onChunkUnload(ChunkUnloadEvent event) {
        Chunk chunk = event.getChunk();
        trackedRedstoneChests.removeIf(loc -> this.plugin.getLog().debug_if("Trapped chest unloaded.", loc.getChunk().equals(chunk)));
    }

    @EventHandler
    public void onRedstone(BlockRedstoneEvent event) {
        this.trackedRedstoneChests.stream().filter(loc -> loc == event.getBlock().getLocation()).forEach(this::flushChest);
    }

    private void flushChest(Location location) {
        Block block = location.getBlock();
        if (!(block.getState() instanceof Chest chest)) return;

        String storageName;
        if(chest.customName() instanceof TextComponent component) {
            storageName = component.content();
        }else return;

        if (storageName.isEmpty()) return;

        // Check if block inventory is currently empty
        Inventory inv = chest.getBlockInventory();
        if(inv.isEmpty()) return;

        // Not empty chest, so flush
        this.plugin.getLog().debug("Chest flushing registered.");

        StorageDatabase storage = manager.getStorage(storageName);
        if(storage == null) return;

        for(ItemStack stack : inv.getContents()) {
            if (stack == null || stack.getType() == Material.AIR) continue;
            storage.insert(stack);
        }

        inv.clear();
    }

    private void tick() {
        for(var chest: this.trackedRedstoneChests) {
            this.flushChest(chest);
        }
        this.manager.saveModified();
    }
}
