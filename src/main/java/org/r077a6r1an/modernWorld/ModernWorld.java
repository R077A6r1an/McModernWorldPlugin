package org.r077a6r1an.modernWorld;

import org.bukkit.block.Furnace;
import org.bukkit.plugin.java.JavaPlugin;
import org.r077a6r1an.modernWorld.machines.AutoPlanter;
import org.r077a6r1an.modernWorld.machines.BreakerLaser;
import org.r077a6r1an.modernWorld.machines.FurnaceUplift;
import org.r077a6r1an.modernWorld.recipes.ConcreteRecipes;
import org.r077a6r1an.modernWorld.recipes.NetherWartRecipes;

public final class ModernWorld extends JavaPlugin {

    @Override
    public void onEnable() {
        // Plugin startup logic

        // Add recipes
        ConcreteRecipes.registerConcreteRecipes(this);
        NetherWartRecipes.registerNetherWartRecipes(this);

        // Activate breaker laser
        new BreakerLaser(this);

        // Activate furnace uplift
        new FurnaceUplift(this).start();

        // Activate Auto planter
        new AutoPlanter(this);

    }

    @Override
    public void onDisable() {
        // Plugin shutdown logic
    }


}
