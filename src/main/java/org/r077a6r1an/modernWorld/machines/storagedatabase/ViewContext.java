package org.r077a6r1an.modernWorld.machines.storagedatabase;

import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.CreativeCategory;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.function.Predicate;

public class ViewContext {
    private final StorageDatabaseManager dbManager;
    private final Player player;
    private Inventory inventory;
    private int page = 0;
    private final String dbName;
    private boolean hasNextPage = false;

    private Filter filter = Filter.ALL;

    // Page size of 3 rows
    public static final int PAGE_SIZE = 3 * 9;
    public static final int INVENTORY_SIZE = 6 * 9;

    ViewContext(StorageDatabaseManager manager, Player player, String dbName) {
        this.dbManager = manager;
        this.player = player;
        this.dbName = dbName;
    }

    public void open() {
        this.inventory = Bukkit.createInventory(null,
                INVENTORY_SIZE,
                Component.text("storage-db://" + this.dbName));

        this.updateView();
        this.player.openInventory(this.inventory);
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

        //-------------------------------
        // set the hotbar
        // ------------------------------
        for(int i = PAGE_SIZE; i < PAGE_SIZE + 9; i++) {
            this.inventory.setItem(i, this.makeEmptyGlass());
        }

        // part the filter enums in two arrays
        Filter[] filters = Filter.values();

        final int FIRST_ROW_FILTERS = PAGE_SIZE + 9;
        final int SECOND_ROW_FILTERS = PAGE_SIZE + 18;

        for(int i = 0; i < 5; i++) {
            this.inventory.setItem(FIRST_ROW_FILTERS + i, filters[i].buildDisplayItem());
        }

        for(int i = 0; i < 5; i++) {
            this.inventory.setItem(SECOND_ROW_FILTERS + i, filters[i + 5].buildDisplayItem());
        }

        // Next set the remaining 6 glass panes
        for(int i = 5; i < 9; i++) {
            this.inventory.setItem(FIRST_ROW_FILTERS + i, this.makeEmptyGlass());
        }

        for(int i = 5; i < 7; i++) {
            this.inventory.setItem(SECOND_ROW_FILTERS + i, this.makeEmptyGlass());
        }

        // Put back and forward items
        this.inventory.setItem(SECOND_ROW_FILTERS + 7, this.makeBackItem());
        this.inventory.setItem(SECOND_ROW_FILTERS + 8, this.makeAdvanceItem());
    }

    private ItemStack makeBackItem() {
        ItemStack item = new ItemStack(Material.REDSTONE_TORCH);
        ItemMeta meta = item.getItemMeta();
        meta.displayName(Component.text("Previous Page"));
        item.setItemMeta(meta);
        return item;
    }

    private ItemStack makeAdvanceItem() {
        ItemStack item = new ItemStack(Material.ARROW);
        ItemMeta meta = item.getItemMeta();
        meta.displayName(Component.text("Next Page"));
        item.setItemMeta(meta);
        return item;
    }

    private ItemStack makeEmptyGlass() {
        ItemStack item = new ItemStack(Material.RED_STAINED_GLASS_PANE);
        ItemMeta meta = item.getItemMeta();
        meta.displayName(Component.text(""));
        item.setItemMeta(meta);
        return item;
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

        public ItemStack buildDisplayItem() {
            ItemStack item = new ItemStack(this.material);
            ItemMeta meta = item.getItemMeta();
            String name;

            if(this.category == null) {
                name = "Show All";
            }else{
                name = "Filter: " + this.category.name();
            }

            meta.displayName(Component.text(name));
            item.setItemMeta(meta);
            return item;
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
