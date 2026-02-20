package org.r077a6r1an.modernWorld.recipes;

import org.bukkit.Bukkit;
import org.bukkit.DyeColor;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.RecipeChoice;
import org.bukkit.inventory.ShapedRecipe;
import org.bukkit.plugin.java.JavaPlugin;

public class ConcreteRecipes {
    public static void registerConcreteRecipes(JavaPlugin plugin) {
        for (DyeColor color : DyeColor.values()) {
            Material powder = Material.valueOf(color.name() + "_CONCRETE_POWDER");
            Material concrete = Material.valueOf(color.name() + "_CONCRETE");

            ItemStack result = new ItemStack(concrete, 8);

            NamespacedKey key = new NamespacedKey(plugin, color.name().toLowerCase() + "_concrete_recipe");
            ShapedRecipe recipe = new ShapedRecipe(key, result);

            // Shape: 8 powder around 1 water bucket
            recipe.shape("PPP", "PWP", "PPP");
            recipe.setIngredient('P', powder);
            recipe.setIngredient('W', new RecipeChoice.ExactChoice(new ItemStack(Material.WATER_BUCKET)));

            Bukkit.addRecipe(recipe);
        }
    }
}