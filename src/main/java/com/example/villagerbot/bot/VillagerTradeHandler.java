package com.example.villagerbot.bot;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.npc.VillagerTrades;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import java.util.*;

public class VillagerTradeHandler {
    
    private static VillagerTradeHandler instance;
    
    public static VillagerTradeHandler getInstance() {
        if (instance == null) {
            instance = new VillagerTradeHandler();
        }
        return instance;
    }
    
    /**
     * Köylüyle ticaret yapmaya çalış
     * @param villager Hedef köylü
     * @param requiredItem Gerekli item
     * @return Ticaret başarılı mı
     */
    public boolean tradeWithVillager(Villager villager, Item requiredItem) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null) return false;
        
        var offers = villager.getOffers();
        if (offers == null || offers.isEmpty()) {
            return false;
        }
        
        // Gerekli item'i isteyen bir ticaret bul
        for (var offer : offers) {
            ItemStack costA = offer.getBaseCostA();
            ItemStack costB = offer.getCostB();
            ItemStack result = offer.getResult();
            
            // Köylü bu item'i istiyorsa ve zümrüt veriyorsa
            if (costA.getItem() == requiredItem && result.getItem() == Items.EMERALD) {
                return executeTradeOffer(villager, offers.indexOf(offer));
            }
        }
        
        return false;
    }
    
    /**
     * Belirli bir ticaret teklifi uygula
     */
    private boolean executeTradeOffer(Villager villager, int offerIndex) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || minecraft.gameMode == null) {
            return false;
        }
        
        // Oyuncunun envanterinde gerekli item olup olmadığını kontrol et
        var offers = villager.getOffers();
        if (offerIndex >= 0 && offerIndex < offers.size()) {
            var offer = offers.get(offerIndex);
            ItemStack costA = offer.getBaseCostA();
            
            if (!hasEnoughItems(costA)) {
                return false;
            }
            
            // Ticaret packet'ini gönder
            // Bu client-side'da direkt yapılamaz, server event'i beklenir
            return true;
        }
        
        return false;
    }
    
    /**
     * Envantera gerekli item olup olmadığını kontrol et
     */
    private boolean hasEnoughItems(ItemStack required) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null) return false;
        
        int count = 0;
        for (int i = 0; i < minecraft.player.getInventory().getContainerSize(); i++) {
            ItemStack stack = minecraft.player.getInventory().getItem(i);
            if (stack.getItem() == required.getItem()) {
                count += stack.getCount();
                if (count >= required.getCount()) {
                    return true;
                }
            }
        }
        
        return false;
    }
    
    /**
     * Envanteri tarayıp belirtilen item sayısını bul
     */
    public int findItemCount(Item item) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null) return 0;
        
        int count = 0;
        for (int i = 0; i < minecraft.player.getInventory().getContainerSize(); i++) {
            ItemStack stack = minecraft.player.getInventory().getItem(i);
            if (stack.getItem() == item) {
                count += stack.getCount();
            }
        }
        
        return count;
    }
    
    /**
     * Envanterden item çıkar
     */
    public ItemStack removeItemFromInventory(Item item, int count) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null) return ItemStack.EMPTY;
        
        for (int i = 0; i < minecraft.player.getInventory().getContainerSize(); i++) {
            ItemStack stack = minecraft.player.getInventory().getItem(i);
            if (stack.getItem() == item && !stack.isEmpty()) {
                return minecraft.player.getInventory().removeItem(i, count);
            }
        }
        
        return ItemStack.EMPTY;
    }
    
    /**
     * Tüm zümrütleri bul ve envanterden çıkar
     */
    public int collectAllEmeralds() {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null) return 0;
        
        int totalEmeralds = 0;
        
        for (int i = 0; i < minecraft.player.getInventory().getContainerSize(); i++) {
            ItemStack stack = minecraft.player.getInventory().getItem(i);
            if (stack.getItem() == Items.EMERALD) {
                totalEmeralds += stack.getCount();
                minecraft.player.getInventory().removeItem(i, stack.getCount());
            }
        }
        
        return totalEmeralds;
    }
}
