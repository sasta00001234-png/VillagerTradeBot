package com.example.villagerbot.bot;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import com.example.villagerbot.data.ChestData;
import com.example.villagerbot.VillagerBotMod;
import java.util.*;

public class AdvancedBotManager {
    
    private static AdvancedBotManager instance;
    private final Minecraft minecraft = Minecraft.getInstance();
    private final VillagerTradeHandler tradeHandler = VillagerTradeHandler.getInstance();
    
    private List<ChestData> chestDataList = new ArrayList<>();
    private List<Villager> nearbyVillagers = new ArrayList<>();
    private BlockPos playerPosition;
    
    private boolean isActive = false;
    private boolean isConfiguring = false;
    
    private int scanRadius = 32;
    private int tradeDelay = 0;
    private int maxTradeDelay = 20;
    private int villagerScanDelay = 0;
    private int villagerScanInterval = 40; // Her 40 tick'te köylü tara
    
    private int emeraldCount = 0;
    
    public static AdvancedBotManager getInstance() {
        if (instance == null) {
            instance = new AdvancedBotManager();
        }
        return instance;
    }
    
    public void startConfiguration() {
        this.isConfiguring = true;
        this.isActive = false;
        scanForChests();
        VillagerBotMod.LOGGER.info("Sandık taraması başlatıldı. Bulundu: " + chestDataList.size());
    }
    
    public void startBot() {
        this.isConfiguring = false;
        this.isActive = true;
        VillagerBotMod.LOGGER.info("Bot başlatıldı!");
    }
    
    public void stopBot() {
        this.isActive = false;
        this.isConfiguring = false;
        VillagerBotMod.LOGGER.info("Bot durduruldu!");
    }
    
    private void scanForChests() {
        if (minecraft.player == null || minecraft.level == null) return;
        
        chestDataList.clear();
        playerPosition = minecraft.player.blockPosition();
        
        int chestCount = 0;
        for (int x = -scanRadius; x <= scanRadius; x++) {
            for (int y = -scanRadius; y <= scanRadius; y++) {
                for (int z = -scanRadius; z <= scanRadius; z++) {
                    BlockPos checkPos = playerPosition.offset(x, y, z);
                    
                    try {
                        if (minecraft.level.getBlockEntity(checkPos) instanceof ChestBlockEntity) {
                            chestDataList.add(new ChestData(checkPos));
                            chestCount++;
                        }
                    } catch (Exception e) {
                        // Hata durumunda devam et
                    }
                }
            }
        }
        
        VillagerBotMod.LOGGER.info("Toplam " + chestCount + " sandık bulundu.");
    }
    
    private void scanForVillagers() {
        if (minecraft.player == null || minecraft.level == null) return;
        
        nearbyVillagers.clear();
        playerPosition = minecraft.player.blockPosition();
        
        List<Entity> entities = minecraft.level.getEntities(
            minecraft.player,
            minecraft.player.getBoundingBox().inflate(scanRadius)
        );
        
        for (Entity entity : entities) {
            if (entity instanceof Villager villager && !villager.isDeadOrDying()) {
                nearbyVillagers.add(villager);
            }
        }
    }
    
    public void update() {
        if (!isActive) return;
        if (minecraft.player == null) return;
        
        // Köylüleri periyodik tarama
        villagerScanDelay++;
        if (villagerScanDelay >= villagerScanInterval) {
            scanForVillagers();
            villagerScanDelay = 0;
        }
        
        // Ticaret işlemleri
        tradeDelay++;
        if (tradeDelay >= maxTradeDelay) {
            performTrades();
            tradeDelay = 0;
        }
    }
    
    private void performTrades() {
        if (minecraft.player == null || nearbyVillagers.isEmpty()) return;
        
        for (Villager villager : nearbyVillagers) {
            if (minecraft.player.distanceTo(villager) > 16) continue;
            
            // Her sandıktaki eti sırayla deneyelim
            for (ChestData chestData : chestDataList) {
                if (!chestData.isConfigured()) continue;
                
                // Envanteri kontrol et
                if (!hasRequiredItem(chestData)) {
                    // Sandıktan al
                    if (!takeItemFromChest(chestData)) {
                        // Sandıkta yok, pas geç
                        continue;
                    }
                }
                
                // Köylüyle ticaret yap
                if (tradeHandler.tradeWithVillager(villager, chestData.getStoredItem().getItem())) {
                    VillagerBotMod.LOGGER.info("Köylüyle ticaret yapıldı!");
                }
            }
        }
        
        // Zümrütleri topla
        collectEmeralds();
    }
    
    private boolean hasRequiredItem(ChestData chestData) {
        if (minecraft.player == null) return false;
        
        ItemStack required = chestData.getStoredItem();
        
        for (int i = 0; i < minecraft.player.getInventory().getContainerSize(); i++) {
            ItemStack stack = minecraft.player.getInventory().getItem(i);
            if (stack.getItem() == required.getItem()) {
                return true;
            }
        }
        
        return false;
    }
    
    private boolean takeItemFromChest(ChestData chestData) {
        if (minecraft.player == null || minecraft.level == null) return false;
        
        try {
            if (minecraft.level.getBlockEntity(chestData.getPosition()) instanceof ChestBlockEntity chest) {
                ItemStack required = chestData.getStoredItem();
                
                for (int i = 0; i < chest.getContainerSize(); i++) {
                    ItemStack stack = chest.getItem(i);
                    if (stack.getItem() == required.getItem() && !stack.isEmpty()) {
                        ItemStack taken = stack.split(1);
                        if (!minecraft.player.getInventory().add(taken)) {
                            stack.grow(1); // Başarısız olursa geri koy
                            return false;
                        }
                        return true;
                    }
                }
            }
        } catch (Exception e) {
            VillagerBotMod.LOGGER.error("Sandıktan item alınamadı", e);
        }
        
        return false;
    }
    
    private void collectEmeralds() {
        if (minecraft.player == null || minecraft.level == null) return;
        
        emeraldCount = 0;
        
        for (int i = 0; i < minecraft.player.getInventory().getContainerSize(); i++) {
            ItemStack stack = minecraft.player.getInventory().getItem(i);
            if (stack.getItem() == Items.EMERALD) {
                emeraldCount += stack.getCount();
                
                // Zümrütü yere düşür
                for (int j = 0; j < stack.getCount(); j++) {
                    ItemEntity itemEntity = new ItemEntity(
                        minecraft.level,
                        minecraft.player.getX(),
                        minecraft.player.getY() - 1,
                        minecraft.player.getZ(),
                        new ItemStack(Items.EMERALD)
                    );
                    itemEntity.setPickUpDelay(10);
                    minecraft.level.addFreshEntity(itemEntity);
                }
                
                minecraft.player.getInventory().removeItem(i, stack.getCount());
                
                VillagerBotMod.LOGGER.info(stack.getCount() + " zümrüt yere düşürüldü!");
            }
        }
    }
    
    // Getter ve Setter'lar
    public List<ChestData> getChestDataList() {
        return chestDataList;
    }
    
    public List<Villager> getNearbyVillagers() {
        return nearbyVillagers;
    }
    
    public boolean isConfiguring() {
        return isConfiguring;
    }
    
    public boolean isActive() {
        return isActive;
    }
    
    public void setConfiguring(boolean configuring) {
        this.isConfiguring = configuring;
    }
    
    public void setScanRadius(int radius) {
        this.scanRadius = Math.max(10, Math.min(radius, 128));
    }
    
    public int getScanRadius() {
        return scanRadius;
    }
    
    public int getEmeraldCount() {
        return emeraldCount;
    }
    
    public int getNearbyVillagerCount() {
        return nearbyVillagers.size();
    }
}
