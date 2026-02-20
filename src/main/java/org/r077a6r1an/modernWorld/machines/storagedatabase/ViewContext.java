package org.r077a6r1an.modernWorld.machines.storagedatabase;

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

    // TODO set page size
    public static final int PAGE_SIZE = 1;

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
        ALL,
        BREWING(CreativeCategory.BREWING),
        BUILDING_BLOCKS(CreativeCategory.BUILDING_BLOCKS),
        COMBAT(CreativeCategory.COMBAT),
        FOOD(CreativeCategory.FOOD),
        DECORATIONS(CreativeCategory.DECORATIONS),
        MISC(CreativeCategory.MISC),
        REDSTONE(CreativeCategory.REDSTONE),
        TOOLS(CreativeCategory.TOOLS),
        TRANSPORTATION(CreativeCategory.TRANSPORTATION)
        ;

        Filter() {
            this.category = null;
        }

        Filter(CreativeCategory category) {
            this.category = category;
        }

        public final CreativeCategory category;

        public Predicate<ItemStack> getPredicate() {
            if(this == ALL) {
                return (itemStack -> true);
            }

            return (itemStack -> itemStack.getType().getCreativeCategory() == this.category);
        }
    }
}
