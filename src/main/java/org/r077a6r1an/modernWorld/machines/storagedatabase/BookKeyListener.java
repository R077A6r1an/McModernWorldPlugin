package org.r077a6r1an.modernWorld.machines.storagedatabase;

import net.kyori.adventure.text.TextComponent;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.BookMeta;
import org.r077a6r1an.modernWorld.ModernWorld;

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
}
