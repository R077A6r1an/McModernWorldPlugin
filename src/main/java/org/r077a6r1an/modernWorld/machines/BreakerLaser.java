package org.r077a6r1an.modernWorld.machines;

import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.data.Directional;
import org.bukkit.block.data.Powerable;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockRedstoneEvent;
import org.r077a6r1an.modernWorld.ModernWorld;

public class BreakerLaser implements Listener {

    public BreakerLaser(ModernWorld plugin) {
        plugin.getServer().getPluginManager().registerEvents(this, plugin);
        plugin.getLog().info("Breaker Laser armed.");
    }

    @EventHandler
    public void onRedstone(BlockRedstoneEvent event) {
        Block block = event.getBlock();

        // Only observers
        if (block.getType() != Material.OBSERVER) return;

        // Check if powered by lever
        boolean hasLever = false;

        Block leverBlock = block.getRelative(((Directional)block.getBlockData()).getFacing());
        if(leverBlock.getType() == Material.LEVER) {
            // check for powered
            if(((Powerable)leverBlock.getBlockData()).isPowered()) {
                hasLever = true;
            }
        }

        if (!hasLever) return;

        // Get observer facing direction
        Directional data = (Directional) block.getBlockData();
        BlockFace facing = data.getFacing().getOppositeFace();

        // Check lava fuel
        Block lavaBlock = block.getRelative(facing);
        if (lavaBlock.getType() != Material.LAVA) return;

        // Consume lava
        lavaBlock.setType(Material.AIR);

        // Fire laser: break 3x3 tunnel up to 30 blocks
        for (int i = 1; i <= 30; i++) {
            Block center = block.getRelative(facing, i);

            // Loop 3x3 around center depending on axis
            for (int dx = -1; dx <= 1; dx++) {
                for (int dy = -1; dy <= 1; dy++) {
                    Block target;

                    if (facing == BlockFace.NORTH || facing == BlockFace.SOUTH) {
                        target = center.getRelative(dx, dy, 0);
                    } else if (facing == BlockFace.EAST || facing == BlockFace.WEST) {
                        target = center.getRelative(0, dy, dx);
                    } else if (facing == BlockFace.UP || facing == BlockFace.DOWN) {
                        target = center.getRelative(dx, 0, dy);
                    } else {
                        continue;
                    }

                    if (target.getType() != Material.AIR && target.getType() != Material.BEDROCK) {
                        target.breakNaturally();
                    }
                }
            }
        }
    }
}