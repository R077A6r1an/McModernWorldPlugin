package org.r077a6r1an.modernWorld.machines.storagedatabase;

import org.bukkit.configuration.serialization.ConfigurationSerializable;
import org.bukkit.inventory.ItemStack;
import org.jspecify.annotations.NonNull;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class StorageDatabase implements ConfigurationSerializable {
    private final HashMap<ItemStack, Integer> items = new HashMap<>();
    private final String name;
    private String key;

    public StorageDatabase(String name) {
        this.name = name;
        this.key = "password";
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
    }

    public synchronized int remove(ItemStack stack, int amount) {
        ItemStack key = stack.clone();
        key.setAmount(1);
        if(!this.items.containsKey(key)) return 0;

        int curr = this.items.get(key);
        int out = curr - amount;

        if(out <= 0) {
            this.items.remove(key);
            return amount + out;
        }

        // else lower the items amount
        this.items.compute(key, (k, currx) -> currx - amount);
        return amount;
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

}
