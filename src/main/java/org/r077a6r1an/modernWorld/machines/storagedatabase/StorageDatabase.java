package org.r077a6r1an.modernWorld.machines.storagedatabase;

import org.bukkit.configuration.serialization.ConfigurationSerializable;
import org.bukkit.inventory.ItemStack;
import org.jspecify.annotations.NonNull;
import org.r077a6r1an.modernWorld.util.Pair;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;

public class StorageDatabase implements ConfigurationSerializable {
    private final HashMap<ItemStack, Integer> items = new HashMap<>();
    private final String name;
    private String key;

    private StorageDatabaseManager manager = null;

    public StorageDatabase(String name) {
        this.name = name;
        this.key = "password";
    }

    public void setManager(StorageDatabaseManager manager) {
        this.manager = manager;
    }

    public void setKey(String key) {
        this.key = key;
    }

    public boolean auth(String key) {
        return this.key.equals(key);
    }

    public String getName() {
        return this.name;
    }

    public synchronized void insert(ItemStack stack) {
        int amount = stack.getAmount();
        ItemStack key = stack.clone();
        key.setAmount(1);

        if(this.items.containsKey(key)) {
            this.items.compute(key, (k, curr) -> curr + amount);
        }else{
            this.items.put(key, amount);
        }

        this.hookUpdate();
    }

    public synchronized  int remove(ItemStack stack) {
        return this.remove(stack, stack.getAmount());
    }

    public synchronized int remove(ItemStack stack, int amount) {
        ItemStack key = stack.clone();
        key.setAmount(1);
        if(!this.items.containsKey(key)) return 0;

        int curr = this.items.get(key);
        int out = curr - amount;

        int res;

        if(out <= 0) {
            this.items.remove(key);
            res = amount + out;
        }else {
            // else lower the items amount
            this.items.compute(key, (k, currx) -> currx - amount);
            res = amount;
        }

        this.hookUpdate();

        return res;
    }

    @Override
    public @NonNull Map<String, Object> serialize() {
        Map<String, Object> result = new HashMap<>();
        result.put("name", this.name);
        result.put("key", this.key);

        List<Map<String, Object>> serializedItems = new ArrayList<>();
        for (Map.Entry<ItemStack, Integer> entry : items.entrySet()) {
            Map<String, Object> itemData = new HashMap<>();
            itemData.put("item", entry.getKey().serialize()); // ItemStack is serializable
            itemData.put("amount", entry.getValue());
            serializedItems.add(itemData);
        }

        result.put("items", serializedItems);
        return result;
    }

    @SuppressWarnings("unchecked")
    public static StorageDatabase deserialize(Map<String, Object> args) {
        String name = (String)args.get("name");
        String key = (String)args.get("key");
        StorageDatabase storage = new StorageDatabase(name);
        storage.setKey(key);

        List<Map<String, Object>> serializedItems = (List<Map<String, Object>>) args.get("items");
        if (serializedItems != null) {
            for (Map<String, Object> itemData : serializedItems) {
                ItemStack stack = ItemStack.deserialize((Map<String, Object>) itemData.get("item"));
                int amount = (int) itemData.get("amount");
                storage.items.put(stack, amount);
            }
        }

        return storage;
    }

    // inventory building
    public List<ItemStack> buildAll(Predicate<ItemStack> p) {
        List<ItemStack> itemStacks = new ArrayList<>();
        for(var item: this.items.entrySet()) {
            if(!p.test(item.getKey())) continue;

            // else put items into the item stacks
            int count = item.getValue();
            final int max = item.getKey().getMaxStackSize();
            while(count > 0) {
                final int next = Math.min(count, max);
                count -= next;
                ItemStack stack = item.getKey().clone();
                stack.setAmount(next);
                itemStacks.add(stack);
            }
        }

        return itemStacks;
    }

    /**
     * Returns the item stacks of the current page.
     *
     * @param page The page number to construct
     * @param pageSize The count of items a page has
     * @param p The predicate which pages to show
     * @return A pair of item stacks * if there is a next page, if no such page returns empty stack list
     */
    public Pair<List<ItemStack>, Boolean> getPage(int page, int pageSize, Predicate<ItemStack> p) {
        var items = this.buildAll(p);

        final int itemBegin = page * pageSize;
        final int itemEnd = (page+1) * pageSize;

        // check if count of items is greater page * pageSize
        if(items.size() <= itemBegin) return new Pair<>(new ArrayList<>(), false);

        // check if count of items is greater (page+1) * pageSize
        final boolean nextPage = items.size() > itemEnd;

        // Construct the final list
        int toIndex = Math.min(items.size(), itemEnd);
        var list = items.subList(itemBegin, itemEnd);

        return new Pair<>(list, nextPage);
    }

    private void hookUpdate() {
        String name = this.name;
        this.manager.hookUpdate(name);
    }
}
