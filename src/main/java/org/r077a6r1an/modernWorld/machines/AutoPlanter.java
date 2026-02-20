package org.r077a6r1an.modernWorld.machines;

import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.data.Directional;
import org.bukkit.event.EventHandler;
import org.bukkit.event.block.BlockRedstoneEvent;
import org.bukkit.event.Listener;
import org.bukkit.block.data.Ageable;
import org.r077a6r1an.modernWorld.ModernWorld;

public class AutoPlanter implements Listener {

    public AutoPlanter(ModernWorld plugin) {
        plugin.getServer().getPluginManager().registerEvents(this, plugin);
        plugin.getLog().info("AutoPlanter armed.");
    }

    @EventHandler
    public void onRedstone(BlockRedstoneEvent event) {
        Block block = event.getBlock();

        // Only observers
        if(block.getType() != Material.OBSERVER) return;

        // check if block on top of the observer is a composter
        Block composter = block.getRelative(BlockFace.UP);
        if(composter.getType() != Material.COMPOSTER) return;

        // Next check if observing block is full-grown wheat
        Block plant = block.getRelative(((Directional)block.getBlockData()).getFacing());
        Material plantType = plant.getType();

        if(!isPlant(plantType)) return;

        var ageable = ((Ageable)plant.getBlockData());

        if(ageable.getAge() != ageable.getMaximumAge()) return;

        // Else break
        plant.breakNaturally();

        // And seed new of the same type
        plant.setType(plantType);
        ((Ageable) plant.getBlockData()).setAge(0);
    }

    private boolean isPlant(Material material) {
        return switch (material) {
            case Material.WHEAT, Material.CARROTS, Material.BEETROOTS,
                 Material.NETHER_WART, Material.POTATOES -> true;

            default -> false;
        };
    }
}
