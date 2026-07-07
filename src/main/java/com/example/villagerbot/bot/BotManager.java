package com.example.villagerbot.bot;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import com.example.villagerbot.data.ChestData;
import java.util.*;

public class BotManager {
    private static BotManager instance;
    private final Minecraft minecraft = Minecraft.getInstance();
    
    private List<ChestData> chestDataList = new ArrayList<>();
    private List<Villager> nearbyVillagers = new ArrayList<>();
    private BlockPos playerPosition;
    
    private boolean isConfiguring = false;
    private int scanRadius = 32;
    private int tradeDelay = 0;
    private int maxTradeDelay = 20;
    
    public static BotManager getInstance() {
        if (instance == null) {
            instance = new BotManager();
        }
        return instance;
    }
    
    public void startConfiguration() {
        this.isConfiguring = true;
        scanForChests();
    }
    
    public void scanForChests() {
        if (minecraft.player == null || minecraft.level == null) return;
        
        chestDataList.clear();
        playerPosition = minecraft.player.blockPosition();
        
        // Oyuncunun etrafında scan radius içinde sandıkları ara
        for (int x = -scanRadius; x <= scanRadius; x++) {
            for (int y = -scanRadius; y <= scanRadius; y++) {
                for (int z = -scanRadius; z <= scanRadius; z++) {
                    BlockPos checkPos = playerPosition.offset(x, y, z);
                    
                    if (minecraft.level.getBlockState(checkPos).getBlock().toString().contains("chest")) {
                        if (minecraft.level.getBlockEntity(checkPos) instanceof ChestBlockEntity) {
                            chestDataList.add(new ChestData(checkPos));
                        }
                    }
                }
            }
        }
    }
    
    public void scanForVillagers() {
        if (minecraft.player == null || minecraft.level == null) return;
        
        nearbyVillagers.clear();
        playerPosition = minecraft.player.blockPosition();
        
        // Oyuncunun etrafında köylüleri ara
        List<Entity> entities = minecraft.level.getEntities(
            minecraft.player, 
            minecraft.player.getBoundingBox().inflate(scanRadius)
        );
        
        for (Entity entity : entities) {
            if (entity instanceof Villager villager) {
                nearbyVillagers.add(villager);
            }
        }
    }
    
    public void updateBot() {
        if (!isConfiguring) {
            scanForVillagers();
            performTrades();
        }
    }
    
    private void performTrades() {
        if (minecraft.player == null || nearbyVillagers.isEmpty()) return;
        
        tradeDelay++;
        if (tradeDelay < maxTradeDelay) return;
        tradeDelay = 0;
        
        for (Villager villager : nearbyVillagers) {
            if (minecraft.player.distanceTo(villager) > 16) continue;
            
            // Köylüyle ticaret yap
            performTradeWithVillager(villager);
        }
    }
    
    private void performTradeWithVillager(Villager villager) {
        if (minecraft.player == null) return;
        
        // Köylünün ticaret listesini kontrol et
        if (villager.getOffers() == null || villager.getOffers().isEmpty()) {
            return;
        }
        
        // Et aramamız gerekiyorsa sandıklardan çıkar ve köylüyle değiş tokuş yap
        for (ChestData chestData : chestDataList) {
            if (!chestData.isConfigured()) continue;
            
            ItemStack requiredItem = chestData.getStoredItem();
            if (requiredItem.isEmpty()) continue;
            
            // Oyuncunun envanterinde bu item olup olmadığını kontrol et
            if (!hasItemInInventory(requiredItem.getItem())) {
                // Sandıktan al
                takeItemFromChest(chestData);
            }
            
            // Ticaret yap
            tryTradeWithVillager(villager, requiredItem);
        }
        
        // Zümrütleri oyuncu envanterinden al ve yere düşür
        collectEmeralds();
    }
    
    private boolean hasItemInInventory(net.minecraft.world.item.Item item) {
        if (minecraft.player == null) return false;
        
        for (int i = 0; i < minecraft.player.getInventory().getContainerSize(); i++) {
            ItemStack stack = minecraft.player.getInventory().getItem(i);
            if (stack.getItem() == item) {
                return true;
            }
        }
        return false;
    }
    
    private void takeItemFromChest(ChestData chestData) {
        if (minecraft.player == null || minecraft.level == null) return;
        
        if (minecraft.level.getBlockEntity(chestData.getPosition()) instanceof ChestBlockEntity chest) {
            for (int i = 0; i < chest.getContainerSize(); i++) {
                ItemStack stack = chest.getItem(i);
                if (stack.getItem() == chestData.getStoredItem().getItem()) {
                    ItemStack taken = stack.split(1);
                    minecraft.player.getInventory().add(taken);
                    return;
                }
            }
        }
    }
    
    private void tryTradeWithVillager(Villager villager, ItemStack item) {
        if (minecraft.player == null) return;
        
        // Köylünün ticaret listesinden bu item'i isteyen bir ticaret bul
        var offers = villager.getOffers();
        
        for (var offer : offers) {
            // Ticaretin birinci item'i kontrol et
            ItemStack firstItem = offer.getBaseCostA();
            if (firstItem.getItem() == item.getItem()) {
                // Bu ticaret yapılabilir
                performTrade(villager, offer);
                return;
            }
        }
    }
    
    private void performTrade(Villager villager, net.minecraft.world.entity.npc.VillagerTrades.ItemListing trade) {
        // Bu kısım client-side simulation
        // Gerçek ticaret için server'a komut gönderilmesi gerekir
    }
    
    private void collectEmeralds() {
        if (minecraft.player == null) return;
        
        // Envanteri tara ve zümrütleri bul
        for (int i = 0; i < minecraft.player.getInventory().getContainerSize(); i++) {
            ItemStack stack = minecraft.player.getInventory().getItem(i);
            if (stack.getItem() == Items.EMERALD) {
                // Zümrütü yere düşür
                dropItemAt(stack, minecraft.player.position());
                minecraft.player.getInventory().removeItem(i, stack.getCount());
            }
        }
    }
    
    private void dropItemAt(ItemStack stack, net.minecraft.world.phys.Vec3 pos) {
        if (minecraft.level == null) return;
        
        var itemEntity = new net.minecraft.world.entity.item.ItemEntity(
            minecraft.level,
            pos.x,
            pos.y - 1,
            pos.z,
            stack.copy()
        );
        minecraft.level.addFreshEntity(itemEntity);
    }
    
    // Getter ve Setter metodları
    public List<ChestData> getChestDataList() {
        return chestDataList;
    }
    
    public List<Villager> getNearbyVillagers() {
        return nearbyVillagers;
    }
    
    public boolean isConfiguring() {
        return isConfiguring;
    }
    
    public void setConfiguring(boolean configuring) {
        isConfiguring = configuring;
    }
    
    public void setScanRadius(int radius) {
        this.scanRadius = radius;
    }
    
    public int getScanRadius() {
        return scanRadius;
    }
}
