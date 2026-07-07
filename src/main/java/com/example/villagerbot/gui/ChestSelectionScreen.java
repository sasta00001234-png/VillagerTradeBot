package com.example.villagerbot.gui;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.GameRenderer;
import com.example.villagerbot.bot.BotManager;
import com.example.villagerbot.data.ChestData;
import net.minecraft.core.BlockPos;

public class ChestSelectionScreen extends Screen {
    private BotManager botManager = BotManager.getInstance();
    private ChestData selectedChest = null;
    private int selectedChestIndex = -1;
    private String selectedItemType = null;
    
    public ChestSelectionScreen() {
        super(Component.literal("Sandık Seçimi - Eti Seç"));
    }
    
    @Override
    protected void init() {
        this.clearWidgets();
        
        int yPos = 20;
        
        // Sandık listesi
        for (int i = 0; i < botManager.getChestDataList().size(); i++) {
            ChestData chest = botManager.getChestDataList().get(i);
            int x = 20;
            int y = yPos;
            final int chestIndex = i;
            
            String chestLabel = String.format("Sandık #%d (X: %d, Y: %d, Z: %d)",
                i + 1,
                chest.getPosition().getX(),
                chest.getPosition().getY(),
                chest.getPosition().getZ());
            
            String itemType = chest.getItemType() != null ? 
                chest.getItemType() : "Yapılandırılmamış";
            
            // Sandık seçim butonu
            this.addRenderableWidget(new Button(x, y, 150, 20, 
                Component.literal(chestLabel + " [" + itemType + "]"),
                button -> selectChest(chestIndex)));
            
            yPos += 25;
        }
        
        // Item seçim butonları (sağ tarafta)
        int itemButtonX = this.width - 180;
        int itemButtonY = 20;
        
        this.addRenderableWidget(new Button(itemButtonX, itemButtonY, 160, 20,
            Component.literal("Çiğ Tavuk Eti"),
            button -> selectItemType("CHICKEN")));
        
        itemButtonY += 25;
        this.addRenderableWidget(new Button(itemButtonX, itemButtonY, 160, 20,
            Component.literal("Çiğ Domuz Pirzolası"),
            button -> selectItemType("PORK")));
        
        itemButtonY += 25;
        this.addRenderableWidget(new Button(itemButtonX, itemButtonY, 160, 20,
            Component.literal("Çiğ İnek Eti"),
            button -> selectItemType("BEEF")));
        
        itemButtonY += 25;
        this.addRenderableWidget(new Button(itemButtonX, itemButtonY, 160, 20,
            Component.literal("Çiğ Koyun Eti"),
            button -> selectItemType("MUTTON")));
        
        // Kontrol butonları (alt)
        int controlButtonX = 20;
        int controlButtonY = this.height - 30;
        
        this.addRenderableWidget(new Button(controlButtonX, controlButtonY, 100, 20,
            Component.literal("Başla"),
            button -> startBot()));
        
        controlButtonX += 110;
        this.addRenderableWidget(new Button(controlButtonX, controlButtonY, 100, 20,
            Component.literal("Yenile"),
            button -> refreshChests()));
        
        controlButtonX += 110;
        this.addRenderableWidget(new Button(controlButtonX, controlButtonY, 100, 20,
            Component.literal("Kapat"),
            button -> closeScreen()));
    }
    
    private void selectChest(int index) {
        this.selectedChestIndex = index;
        this.selectedChest = botManager.getChestDataList().get(index);
    }
    
    private void selectItemType(String itemType) {
        if (selectedChest == null) {
            return;
        }
        
        selectedChest.setItemType(itemType);
        this.selectedItemType = itemType;
        
        // Ekranı güncelle
        this.init();
    }
    
    private void startBot() {
        // Tüm sandıklar yapılandırıldı mı kontrol et
        for (ChestData chest : botManager.getChestDataList()) {
            if (!chest.isConfigured()) {
                return; // Tüm sandıklar yapılandırılmalı
            }
        }
        
        botManager.setConfiguring(false);
        this.onClose();
    }
    
    private void refreshChests() {
        botManager.scanForChests();
        this.init();
    }
    
    @Override
    public void render(PoseStack poseStack, int mouseX, int mouseY, float partialTicks) {
        this.renderBg(poseStack);
        
        // Başlık
        this.font.draw(poseStack, Component.literal("SANDIK SEÇİMİ - ETİ SEÇİN"),
            20, 5, 0xFFFFFF);
        
        // Seçili sandık bilgisi
        if (selectedChest != null) {
            String info = "Seçili Sandık: X=" + selectedChest.getPosition().getX() +
                         " Y=" + selectedChest.getPosition().getY() +
                         " Z=" + selectedChest.getPosition().getZ() +
                         " | Tip: " + (selectedItemType != null ? selectedItemType : "Seçilmedi");
            this.font.draw(poseStack, Component.literal(info), 20, this.height - 45, 0xFFFF00);
        }
        
        super.render(poseStack, mouseX, mouseY, partialTicks);
    }
    
    @Override
    public boolean shouldCloseOnEsc() {
        return false;
    }
}
