package org.r077a6r1an.modernWorld.machines.storagedatabase;

import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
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
    public static final int FIRST_ROW_FILTERS = PAGE_SIZE + 9;
    public static final int SECOND_ROW_FILTERS = PAGE_SIZE + 18;
    public static final int PREVIOUS_PAGE_POSITION = SECOND_ROW_FILTERS + 7;
    public static final int NEXT_PAGE_POSITION = SECOND_ROW_FILTERS + 8;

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

        for(var filter: filters) {
            this.inventory.setItem(filter.slot, filter.buildDisplayItem());
        }

        // Next set the remaining 6 glass panes
        for(int i = 5; i < 9; i++) {
            this.inventory.setItem(FIRST_ROW_FILTERS + i, this.makeEmptyGlass());
        }

        for(int i = 5; i < 7; i++) {
            this.inventory.setItem(SECOND_ROW_FILTERS + i, this.makeEmptyGlass());
        }

        // Put back and forward items
        this.inventory.setItem(PREVIOUS_PAGE_POSITION, this.makeBackItem());
        this.inventory.setItem(NEXT_PAGE_POSITION, this.makeAdvanceItem());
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

    void hookInventoryClick(InventoryClickEvent event) {
        event.setCancelled(true);

        // handle button
        final int slot = event.getSlot();

        if(slot >= PAGE_SIZE) {
            // try to find filter
            Filter applied = null;
            for(var filter: Filter.values()) {
                if(filter.slot == slot) {
                    applied = filter;
                    break;
                }
            }

            if(applied != null && applied.category != null)
                this.dbManager.getPlugin().getLog().debug("Applied filter " + applied.category.name());

            // if filter found, then apply it!
            if(applied != null) {
                this.setView(applied);
            }else{
                // else check if next or previous page
                if(slot == PREVIOUS_PAGE_POSITION) {
                    this.stepBackPage();
                }else if(slot == NEXT_PAGE_POSITION) {
                    this.advancePage();
                }
            }

            return;
        }

        // Else transfer items
        ItemStack items = event.getCurrentItem();
        if(items == null || items.getType() == Material.AIR) return;
        StorageDatabase db = this.dbManager.getStorage(this.dbName);
        int amount = db.remove(items);

        if(amount == 0) return;
        ItemStack stack = items.clone();
        stack.setAmount(amount);

        var notFit = player.getInventory().addItem(stack);

        // return all items didn't fit
        for(var stacks: notFit.values()) {
            db.insert(stacks);
        }
        // ready
    }

    public enum Filter {
        ALL(Material.BOOKSHELF, FIRST_ROW_FILTERS),
        BREWING(CreativeCategory.BREWING, Material.GLASS_BOTTLE, FIRST_ROW_FILTERS + 1),
        BUILDING_BLOCKS(CreativeCategory.BUILDING_BLOCKS, Material.BRICKS, FIRST_ROW_FILTERS + 2),
        COMBAT(CreativeCategory.COMBAT, Material.NETHERITE_SWORD, FIRST_ROW_FILTERS + 3),
        FOOD(CreativeCategory.FOOD, Material.GOLDEN_APPLE, FIRST_ROW_FILTERS + 4),
        DECORATIONS(CreativeCategory.DECORATIONS, Material.COBBLESTONE_WALL, SECOND_ROW_FILTERS),
        MISC(CreativeCategory.MISC, Material.MUSIC_DISC_CAT, SECOND_ROW_FILTERS + 1),
        REDSTONE(CreativeCategory.REDSTONE, Material.REDSTONE, SECOND_ROW_FILTERS + 2),
        TOOLS(CreativeCategory.TOOLS, Material.DIAMOND_PICKAXE, SECOND_ROW_FILTERS + 3),
        TRANSPORTATION(CreativeCategory.TRANSPORTATION, Material.MINECART, SECOND_ROW_FILTERS + 4)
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

        Filter(Material material, int slot) {
            this.category = null;
            this.material = material;
            this.slot = slot;
        }

        Filter(CreativeCategory category, Material material, int slot) {
            this.category = category;
            this.material = material;
            this.slot = slot;
        }

        public final CreativeCategory category;
        public final Material material;
        public final int slot;

        public Predicate<ItemStack> getPredicate() {
            if(this == ALL) {
                return (itemStack -> true);
            }

            return (itemStack -> itemStack.getType().getCreativeCategory() == this.category);
        }
    }
}
