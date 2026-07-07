package com.example.villagerbot.data;

import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public class ChestData {
    private BlockPos position;
    private String itemType; // "CHICKEN", "PORK", "BEEF", "MUTTON"
    private ItemStack storedItem;
    
    public ChestData(BlockPos position) {
        this.position = position;
        this.itemType = null;
        this.storedItem = ItemStack.EMPTY;
    }
    
    public BlockPos getPosition() {
        return position;
    }
    
    public void setItemType(String type) {
        this.itemType = type;
        updateItemStack();
    }
    
    public String getItemType() {
        return itemType;
    }
    
    public ItemStack getStoredItem() {
        return storedItem;
    }
    
    public void setStoredItem(ItemStack stack) {
        this.storedItem = stack;
    }
    
    private void updateItemStack() {
        if (itemType == null) {
            storedItem = ItemStack.EMPTY;
            return;
        }
        
        switch(itemType) {
            case "CHICKEN":
                storedItem = new ItemStack(Items.RAW_CHICKEN);
                break;
            case "PORK":
                storedItem = new ItemStack(Items.RAW_PORKCHOP);
                break;
            case "BEEF":
                storedItem = new ItemStack(Items.RAW_BEEF);
                break;
            case "MUTTON":
                storedItem = new ItemStack(Items.RAW_MUTTON);
                break;
            default:
                storedItem = ItemStack.EMPTY;
        }
    }
    
    public boolean isConfigured() {
        return itemType != null;
    }
}
