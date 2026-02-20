package org.r077a6r1an.modernWorld.machines;

import org.bukkit.Bukkit;
import org.bukkit.Chunk;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockState;
import org.bukkit.block.Chest;
import org.bukkit.block.Furnace;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.world.ChunkLoadEvent;
import org.bukkit.event.world.ChunkUnloadEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.r077a6r1an.modernWorld.ModernWorld;

import java.util.HashSet;
import java.util.Set;

public class FurnaceUplift implements Listener {

    private final ModernWorld plugin;
    private final Set<Location> trackedFurnaces = new HashSet<>();

    public FurnaceUplift(ModernWorld plugin) {
        this.plugin = plugin;
    }

    public void start() {
        // Register events
        Bukkit.getPluginManager().registerEvents(this, plugin);

        // Run transfer logic every second
        Bukkit.getScheduler().runTaskTimer(plugin, this::tick, 0L, 20L);
    }

    @EventHandler
    public void onBlockPlace(BlockPlaceEvent event) {
        if (event.getBlockPlaced().getState() instanceof Furnace) {
            trackedFurnaces.add(event.getBlockPlaced().getLocation());
        }
    }

    @EventHandler
    public void onBlockBreak(BlockBreakEvent event) {
        if (event.getBlock().getState() instanceof Furnace) {
            trackedFurnaces.remove(event.getBlock().getLocation());
        }
    }

    @EventHandler
    public void onChunkLoad(ChunkLoadEvent event) {
        Chunk chunk = event.getChunk();
        Bukkit.getScheduler().runTask(plugin, () -> {
            for (BlockState state : chunk.getTileEntities()) {
                if (state instanceof Furnace) {
                    trackedFurnaces.add(state.getLocation());
                }
            }
        });
    }


    @EventHandler
    public void onChunkUnload(ChunkUnloadEvent event) {
        Chunk chunk = event.getChunk();
        trackedFurnaces.removeIf(loc -> loc.getChunk().equals(chunk));
    }


    private void tick() {
        for (Location loc : trackedFurnaces) {
            Block block = loc.getBlock();
            if (!(block.getState() instanceof Furnace furnace)) continue;

            if (furnace.getBurnTime() <= 0) continue;

            Chest chestBelow = findChestBelowPipeline(loc);

            Chest chestAbove = findChestAbovePipeline(loc);

            if (chestBelow == null || chestAbove == null) {
                continue;
            }

            moveItems(chestBelow.getInventory(), chestAbove.getInventory());

            // Optional: consume burn time manually
            furnace.setBurnTime((short) (furnace.getBurnTime() - 1));
            furnace.update();
        }
    }
    private boolean isLightningRod(Material material) {
        return switch (material) {
            case Material.LIGHTNING_ROD, Material.WAXED_LIGHTNING_ROD,
                 Material.EXPOSED_LIGHTNING_ROD, Material.OXIDIZED_LIGHTNING_ROD, Material.WAXED_EXPOSED_LIGHTNING_ROD,
                 Material.WAXED_OXIDIZED_LIGHTNING_ROD, Material.WAXED_WEATHERED_LIGHTNING_ROD,
                 Material.WEATHERED_LIGHTNING_ROD -> true;
            default -> false;
        };
    }

    public static boolean isChest(Material material) {
        return switch (material) {
            case Material.CHEST, Material.COPPER_CHEST, Material.TRAPPED_CHEST, Material.WAXED_COPPER_CHEST,
                 Material.EXPOSED_COPPER_CHEST, Material.OXIDIZED_COPPER_CHEST, Material.WAXED_EXPOSED_COPPER_CHEST,
                 Material.WAXED_OXIDIZED_COPPER_CHEST, Material.WAXED_WEATHERED_COPPER_CHEST,
                 Material.WEATHERED_COPPER_CHEST -> true;
            default -> false;
        };
    }

    /**
     * Walk downward from furnace until chest or non-copper block.
     */
    private Chest findChestBelowPipeline(Location furnaceLoc) {
        Location cursor = furnaceLoc.clone().add(0, -1, 0);

        // one hopper tolerance
        if(cursor.getBlock().getType() == Material.HOPPER) {
            cursor.add(0, -1, 0);
        }

        // then at least one lightning rod
        boolean first = true;

        while (true) {
            Block b = cursor.getBlock();
            if (!first && isChest(b.getType())) {
                return (Chest) b.getState();
            }

            first = false;

            if (isLightningRod(b.getType())) {
                cursor.add(0, -1, 0);
                continue;
            }

            return null;
        }
    }

    /**
     * Walk upward from furnace until chest or non-copper block.
     */
    private Chest findChestAbovePipeline(Location furnaceLoc) {
        Location cursor = furnaceLoc.clone().add(0, +1, 0);

        // one hopper tolerance
        if(cursor.getBlock().getType() == Material.HOPPER) {
            cursor.add(0, +1, 0);
        }

        boolean first = true;

        while (true) {
            Block b = cursor.getBlock();
            if (!first && isChest(b.getType())) return (Chest) b.getState();

            if (isLightningRod(b.getType())) {
                first = false;
                cursor.add(0, +1, 0);
                continue;
            }

            return null;
        }
    }

    private void moveItems(Inventory from, Inventory to) {
        int moved = 0;
        for (int i = 0; i < from.getSize(); i++) {
            ItemStack stack = from.getItem(i);
            if (stack == null) continue;

            int transfer = Math.min(stack.getAmount(), 8 - moved);
            ItemStack toMove = stack.clone();
            toMove.setAmount(transfer);

            var leftovers = to.addItem(toMove);
            if (leftovers.isEmpty()) {
                stack.setAmount(stack.getAmount() - transfer);
                moved += transfer;
            }

            if (moved >= 8) break;
        }
    }
}

