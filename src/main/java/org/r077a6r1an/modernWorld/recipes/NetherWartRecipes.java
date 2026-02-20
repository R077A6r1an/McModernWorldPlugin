package org.r077a6r1an.modernWorld.recipes;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.inventory.ShapelessRecipe;

public class NetherWartRecipes {
    public static void registerNetherWartRecipes(JavaPlugin plugin) {
        Material netherWartBlock = Material.NETHER_WART_BLOCK;
        Material netherWart = Material.NETHER_WART;

        ItemStack result = new ItemStack(netherWart, 9);

        NamespacedKey key = new NamespacedKey(plugin, "nether_wart_recipe");
        ShapelessRecipe recipe = new ShapelessRecipe(key, result);
        recipe.addIngredient(netherWartBlock);

        Bukkit.addRecipe(recipe);
    }
}
