package org.r077a6r1an.modernWorld;

import org.bukkit.plugin.java.JavaPlugin;
import org.r077a6r1an.modernWorld.blocks.BreakerLaser;
import org.r077a6r1an.modernWorld.recipes.ConcreteRecipes;

public final class ModernWorld extends JavaPlugin {

    @Override
    public void onEnable() {
        // Plugin startup logic

        // Add concrete powder to concrete recipe
        ConcreteRecipes.registerConcreteRecipes(this);

        // Activate breaker laser
        new BreakerLaser(this);

    }

    @Override
    public void onDisable() {
        // Plugin shutdown logic
    }


}
