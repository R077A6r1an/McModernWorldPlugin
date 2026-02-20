package org.r077a6r1an.modernWorld.machines.storagedatabase;

import net.kyori.adventure.text.TextComponent;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.BookMeta;
import org.r077a6r1an.modernWorld.ModernWorld;
import org.r077a6r1an.modernWorld.machines.FurnaceUplift;

public class BookKeyListener implements Listener {
    private final StorageDatabaseManager storageManager;
    private final ModernWorld plugin;
    private final StorageDatabaseController controller;

    BookKeyListener(StorageDatabaseManager storageManager, ModernWorld plugin, StorageDatabaseController controller) {
        this.storageManager = storageManager;
        this.plugin = plugin;
        this.controller = controller;
    }

    public void start() {
        Bukkit.getServer().getPluginManager().registerEvents(this, this.plugin);
    }

    @EventHandler
    public void onPlayerInteract(PlayerInteractEvent event) {
        // Only right-click actions
        if (event.getAction() != Action.RIGHT_CLICK_AIR &&
                event.getAction() != Action.RIGHT_CLICK_BLOCK) {
            return;
        }

        // check if clicking on a block for which opening the
        // book is not targeted.
        if(event.getAction() == Action.RIGHT_CLICK_BLOCK) {
            Block clicked = event.getClickedBlock();
            if(clicked != null) {
                if(notOpenOn(clicked.getType())) return;
            }
        }

        ItemStack item = event.getItem();
        if (item == null || item.getType() != Material.WRITTEN_BOOK) return;

        BookMeta meta = (BookMeta) item.getItemMeta();
        if (meta == null) return;

        // Database name = book title
        String dbName = meta.getTitle();
        if (dbName == null || dbName.isEmpty() || !this.storageManager.hasDatabase(dbName)) return;

        // Keyphrase = first page
        if (meta.getPageCount() < 1) return;
        String keyphrase;

        if(meta.page(1) instanceof TextComponent component) {
            keyphrase = component.content();
        }else return;

        // validate key
        StorageDatabase db = this.storageManager.getStorage(dbName);
        if(db == null) return;

        if(!db.auth(keyphrase)) return;

        // else, cancel event and print logger
        event.setCancelled(true);
        this.plugin.getLog().debug("Successfully authenticated to database: " + dbName);

        // Now create the new inventory
        StorageGUIManager guiManager = this.controller.getGUIManager();
        guiManager.open(event.getPlayer(), dbName);
    }

    private boolean notOpenOn(Material type) {
        if(FurnaceUplift.isChest(type)) return true;
        if(type.name().contains("SHELF")) return true;
        if(type.name().contains("BED")) return true;
        if(type.name().contains("DOOR")) return true;
        return switch(type) {
            case Material.DROPPER,
                 Material.HOPPER,
                 Material.BARREL,
                 Material.DISPENSER,
                 Material.CRAFTING_TABLE,
                 Material.CRAFTER,
                 Material.ITEM_FRAME,
                 Material.GLOW_ITEM_FRAME,
                 Material.ANVIL,
                 Material.CHIPPED_ANVIL,
                 Material.DAMAGED_ANVIL,
                 Material.BLAST_FURNACE,
                 Material.SMOKER,
                 Material.FURNACE,
                 Material.ENCHANTING_TABLE,
                 Material.LECTERN
                    -> true;
            default -> false;
        };
    }
}
