package org.r077a6r1an.modernWorld.machines.storagedatabase;

import org.bukkit.Bukkit;
import org.bukkit.Chunk;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.BlockState;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.block.BlockRedstoneEvent;
import org.bukkit.event.world.ChunkLoadEvent;
import org.bukkit.event.world.ChunkUnloadEvent;
import org.bukkit.plugin.Plugin;

import java.util.HashSet;
import java.util.Set;

public class StorageDatabaseChestController implements Listener {

    private final Plugin plugin;
    private final Set<Location> trackedRedstoneChests = new HashSet<>();

    public StorageDatabaseChestController(Plugin plugin) {this.plugin = plugin;}

    public void start() {
        // Register events
        Bukkit.getPluginManager().registerEvents(this, plugin);

        // Run transfer logic every minute
        Bukkit.getScheduler().runTaskTimer(plugin, this::tick, 0L, 1200L);

        plugin.getLogger().info("StorageDatabaseChestController initialized.");
    }

    @EventHandler
    public void onBlockPlace(BlockPlaceEvent event) {
        if(event.getBlockPlaced().getType() == Material.TRAPPED_CHEST) {
            trackedRedstoneChests.add(event.getBlockPlaced().getLocation());
        }
    }

    @EventHandler
    public void onBlockBreak(BlockBreakEvent event) {
        if(event.getBlock().getType() == Material.TRAPPED_CHEST) {
            trackedRedstoneChests.remove(event.getBlock().getLocation());
        }
    }

    @EventHandler
    public void onChunkLoad(ChunkLoadEvent event) {
        Chunk chunk = event.getChunk();
        Bukkit.getScheduler().runTask(plugin, () -> {
            for (BlockState state : chunk.getTileEntities()) {
                if(state.getBlock().getType() == Material.TRAPPED_CHEST) {
                    trackedRedstoneChests.add(state.getLocation());
                }
            }
        });
    }

    @EventHandler
    public void onChunkUnload(ChunkUnloadEvent event) {
        Chunk chunk = event.getChunk();
        trackedRedstoneChests.removeIf(loc -> loc.getChunk().equals(chunk));
    }

    @EventHandler
    public void onRedstone(BlockRedstoneEvent event) {
        this.trackedRedstoneChests.stream().filter(loc -> loc == event.getBlock().getLocation()).forEach(this::flushChest);
    }

    private void flushChest(Location location) {
        // TODO: implement
    }

    private void tick() {
        for(var chest: this.trackedRedstoneChests) {
            this.flushChest(chest);
        }
    }
}
