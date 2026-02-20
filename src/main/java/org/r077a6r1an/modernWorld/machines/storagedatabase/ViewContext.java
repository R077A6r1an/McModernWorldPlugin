package org.r077a6r1an.modernWorld.machines.storagedatabase;

import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.CreativeCategory;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

import java.util.function.Predicate;

public class ViewContext {
    private final StorageDatabaseManager dbManager;
    private final Player player;
    private Inventory inventory;
    private int page = 0;
    private final String dbName;
    private boolean hasNextPage = false;

    private Filter filter;

    // Page size of 3 rows
    public static final int PAGE_SIZE = 3 * 9;

    ViewContext(StorageDatabaseManager manager, Player player, String dbName) {
        this.dbManager = manager;
        this.player = player;
        this.dbName = dbName;
    }

    public String getDbName() {
        return this.dbName;
    }

    public void setView(Filter filter) {
        this.filter = filter;
        this.page = 0;
        this.updateView();
    }

    public void advancePage() {
        if(this.hasNextPage) {
            this.page++;
            this.updateView();
        }
    }

    public void stepBackPage() {
        if(this.page > 0) {
            this.page--;
            this.updateView();
        }
    }

    void updateView() {
        var database = this.dbManager.getStorage(this.dbName);
        if(database == null) return;

        var items = database.getPage(this.page, PAGE_SIZE, this.filter.getPredicate());
        this.hasNextPage = items.second;

        // Update items in the inventory
        inventory.clear();

        for(int i = 0; i < items.first.size(); i++) {
            this.inventory.setItem(i, items.first.get(i));
        }
    }

    public enum Filter {
        ALL(Material.BOOKSHELF),
        BREWING(CreativeCategory.BREWING, Material.GLASS_BOTTLE),
        BUILDING_BLOCKS(CreativeCategory.BUILDING_BLOCKS, Material.BRICKS),
        COMBAT(CreativeCategory.COMBAT, Material.NETHERITE_SWORD),
        FOOD(CreativeCategory.FOOD, Material.GOLDEN_APPLE),
        DECORATIONS(CreativeCategory.DECORATIONS, Material.COBBLESTONE_WALL),
        MISC(CreativeCategory.MISC, Material.MUSIC_DISC_CAT),
        REDSTONE(CreativeCategory.REDSTONE, Material.REDSTONE),
        TOOLS(CreativeCategory.TOOLS, Material.DIAMOND_PICKAXE),
        TRANSPORTATION(CreativeCategory.TRANSPORTATION, Material.MINECART)
        ;

        public static Filter fromMaterial(Material material) {
            for(var v: Filter.values()) {
                if(v.material.equals(material)) return v;
            }

            // else no such option
            return null;
        }

        Filter(Material material) {
            this.category = null;
            this.material = material;
        }

        Filter(CreativeCategory category, Material material) {
            this.category = category;
            this.material = material;
        }

        public final CreativeCategory category;
        public final Material material;

        public Predicate<ItemStack> getPredicate() {
            if(this == ALL) {
                return (itemStack -> true);
            }

            return (itemStack -> itemStack.getType().getCreativeCategory() == this.category);
        }
    }
}
