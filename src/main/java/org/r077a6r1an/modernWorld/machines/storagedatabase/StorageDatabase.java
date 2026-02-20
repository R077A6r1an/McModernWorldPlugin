package org.r077a6r1an.modernWorld.machines.storagedatabase;

import org.bukkit.inventory.ItemStack;

import java.util.HashMap;

public class StorageDatabase {
    private final HashMap<ItemStack, Integer> items = new HashMap<>();
    private final String name;

    public StorageDatabase(String name) {
        this.name = name;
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
}
