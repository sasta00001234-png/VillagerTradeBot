package com.example.villagerbot.gui;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.platform.GlStateManager;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.ChatFormatting;
import com.example.villagerbot.bot.AdvancedBotManager;
import com.example.villagerbot.data.ChestData;

public class AdvancedChestSelectionScreen extends Screen {
    
    private AdvancedBotManager botManager = AdvancedBotManager.getInstance();
    private ChestData selectedChest = null;
    private int selectedChestIndex = -1;
    private String selectedItemType = null;
    
    private int scrollOffset = 0;
    private int chestListHeight = 200;
    
    public AdvancedChestSelectionScreen() {
        super(Component.literal("§6Köylü Ticareti Botu - Sandık Yapılandırması"));
    }
    
    @Override
    protected void init() {
        this.clearWidgets();
        
        int itemButtonX = this.width - 200;
        int itemButtonY = 40;
        
        // Et seçim butonları (sağ taraf)
        this.addRenderableWidget(new Button(itemButtonX, itemButtonY, 180, 25,
            Component.literal("🐔 Çiğ Tavuk Eti"),
            button -> selectItemType("CHICKEN")));
        
        itemButtonY += 30;
        this.addRenderableWidget(new Button(itemButtonX, itemButtonY, 180, 25,
            Component.literal("🐷 Çiğ Domuz Pirzolası"),
            button -> selectItemType("PORK")));
        
        itemButtonY += 30;
        this.addRenderableWidget(new Button(itemButtonX, itemButtonY, 180, 25,
            Component.literal("🐄 Çiğ İnek Eti"),
            button -> selectItemType("BEEF")));
        
        itemButtonY += 30;
        this.addRenderableWidget(new Button(itemButtonX, itemButtonY, 180, 25,
            Component.literal("🐑 Çiğ Koyun Eti"),
            button -> selectItemType("MUTTON")));
        
        // Kontrol butonları (alt)
        int controlY = this.height - 35;
        
        this.addRenderableWidget(new Button(20, controlY, 100, 25,
            Component.literal("✓ Başla"),
            button -> startBot()));
        
        this.addRenderableWidget(new Button(130, controlY, 100, 25,
            Component.literal("🔄 Yenile"),
            button -> refreshChests()));
        
        this.addRenderableWidget(new Button(240, controlY, 100, 25,
            Component.literal("✕ Kapat"),
            button -> this.onClose()));
    }
    
    private void selectItemType(String itemType) {
        if (selectedChest == null) {
            return;
        }
        
        selectedChest.setItemType(itemType);
        this.selectedItemType = itemType;
        
        // Ses efekti
        this.minecraft.getSoundManager().play(net.minecraft.client.sounds.SoundInstance.createVariableRangeEvent(
            net.minecraft.sounds.SoundEvents.UI_BUTTON_CLICK,
            this.minecraft.player
        ));
    }
    
    private void startBot() {
        // Tüm sandıklar yapılandırıldı mı kontrol et
        if (botManager.getChestDataList().isEmpty()) {
            return;
        }
        
        for (ChestData chest : botManager.getChestDataList()) {
            if (!chest.isConfigured()) {
                return;
            }
        }
        
        botManager.startBot();
        this.onClose();
    }
    
    private void refreshChests() {
        botManager.startConfiguration();
        this.init();
    }
    
    @Override
    public void render(PoseStack poseStack, int mouseX, int mouseY, float partialTicks) {
        poseStack.pushPose();
        
        // Arka plan çiz
        this.fillGradient(poseStack, 0, 0, this.width, this.height, 0xFF1a1a2e, 0xFF16213e);
        
        // Sol panel - Sandık listesi
        int panelX = 20;
        int panelY = 40;
        int panelWidth = this.width - 240;
        int panelHeight = this.height - 85;
        
        // Başlık
        drawCenteredString(poseStack, this.font,
            Component.literal("§l§6SANDIK LİSTESİ").withStyle(ChatFormatting.GOLD),
            panelX + panelWidth / 2, panelY - 25, 0xFFFFFF);
        
        drawString(poseStack, this.font,
            Component.literal("§8Sandıklara tıkla, sonra sağda eti seç")
                .withStyle(ChatFormatting.DARK_GRAY),
            panelX, panelY - 15, 0xAAAAAA);
        
        // Sandık listesi paneli
        fill(poseStack, panelX, panelY, panelX + panelWidth, panelY + panelHeight, 0xFF0f3460);
        
        // Sandıkları çiz
        int chestY = panelY + 10;
        for (int i = 0; i < botManager.getChestDataList().size(); i++) {
            ChestData chest = botManager.getChestDataList().get(i);
            
            if (chestY > panelY + panelHeight - 30) {
                break;
            }
            
            int bgColor = (selectedChestIndex == i) ? 0xFF16a085 : 0xFF0f3460;
            fill(poseStack, panelX + 5, chestY, panelX + panelWidth - 5, chestY + 20, bgColor);
            
            String chestLabel = String.format("Sandık #%d", i + 1);
            String coordinates = String.format("X:%d Y:%d Z:%d",
                chest.getPosition().getX(),
                chest.getPosition().getY(),
                chest.getPosition().getZ());
            
            String itemInfo = chest.getItemType() != null ? 
                "✓ " + chest.getItemType() : "⚠ Seçilmedi";
            
            int itemColor = chest.getItemType() != null ? 0xFF00FF00 : 0xFFFFAA00;
            
            drawString(poseStack, this.font,
                Component.literal(chestLabel).withStyle(ChatFormatting.YELLOW),
                panelX + 15, chestY + 3, 0xFFFFFF);
            
            drawString(poseStack, this.font,
                Component.literal(coordinates).withStyle(ChatFormatting.GRAY),
                panelX + 15, chestY + 12, 0xBBBBBB);
            
            drawString(poseStack, this.font,
                Component.literal(itemInfo),
                panelX + panelWidth - 120, chestY + 8, itemColor);
            
            // Tıklama alanı
            if (mouseX >= panelX + 5 && mouseX <= panelX + panelWidth - 5 &&
                mouseY >= chestY && mouseY <= chestY + 20) {
                if (this.isMouseOver(mouseX, mouseY)) {
                    fill(poseStack, panelX + 5, chestY, panelX + panelWidth - 5, chestY + 20,
                        0x4416a085);
                }
            }
            
            chestY += 25;
        }
        
        // Sağ panel - Bilgi
        int infoX = this.width - 210;
        int infoY = panelY + 160;
        
        drawString(poseStack, this.font,
            Component.literal("§l§6DURUM").withStyle(ChatFormatting.GOLD),
            infoX, infoY, 0xFFFFFF);
        
        int villagersCount = botManager.getNearbyVillagerCount();
        drawString(poseStack, this.font,
            Component.literal(String.format("Yakındaki Köylüler: %d", villagersCount)),
            infoX, infoY + 20, villagersCount > 0 ? 0xFF00FF00 : 0xFFFF0000);
        
        int chestCount = botManager.getChestDataList().size();
        int configuredChests = (int) botManager.getChestDataList().stream()
            .filter(ChestData::isConfigured).count();
        
        drawString(poseStack, this.font,
            Component.literal(String.format("Sandıklar: %d/%d", configuredChests, chestCount)),
            infoX, infoY + 35, configuredChests == chestCount && chestCount > 0 ? 0xFF00FF00 : 0xFFFFAA00);
        
        // Seçili sandık bilgisi
        if (selectedChest != null) {
            drawString(poseStack, this.font,
                Component.literal("§l§bSEÇİLİ SANDIK"),
                infoX, infoY + 60, 0x5599FF);
            
            drawString(poseStack, this.font,
                Component.literal("X: " + selectedChest.getPosition().getX()),
                infoX, infoY + 75, 0xAAAAAA);
            drawString(poseStack, this.font,
                Component.literal("Y: " + selectedChest.getPosition().getY()),
                infoX, infoY + 85, 0xAAAAAA);
            drawString(poseStack, this.font,
                Component.literal("Z: " + selectedChest.getPosition().getZ()),
                infoX, infoY + 95, 0xAAAAAA);
            
            if (selectedItemType != null) {
                drawString(poseStack, this.font,
                    Component.literal("§aEt: " + selectedItemType),
                    infoX, infoY + 110, 0xFF00FF00);
            }
        }
        
        poseStack.popPose();
        super.render(poseStack, mouseX, mouseY, partialTicks);
    }
    
    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double delta) {
        scrollOffset -= (int)(delta * 10);
        scrollOffset = Math.max(0, scrollOffset);
        return true;
    }
    
    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) {
            int panelX = 20;
            int panelY = 40;
            int panelWidth = this.width - 240;
            
            int chestY = panelY + 10;
            for (int i = 0; i < botManager.getChestDataList().size(); i++) {
                if (chestY > panelY + (this.height - 85) - 30) {
                    break;
                }
                
                if (mouseX >= panelX + 5 && mouseX <= panelX + panelWidth - 5 &&
                    mouseY >= chestY && mouseY <= chestY + 20) {
                    selectChest(i);
                    return true;
                }
                
                chestY += 25;
            }
        }
        
        return super.mouseClicked(mouseX, mouseY, button);
    }
    
    private void selectChest(int index) {
        this.selectedChestIndex = index;
        this.selectedChest = botManager.getChestDataList().get(index);
        this.selectedItemType = selectedChest.getItemType();
    }
    
    @Override
    public boolean shouldCloseOnEsc() {
        return false;
    }
}
