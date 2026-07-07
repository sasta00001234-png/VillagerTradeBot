package com.example.villagerbot.event;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.client.event.TickEvent;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.PauseScreen;
import com.example.villagerbot.bot.AdvancedBotManager;
import com.example.villagerbot.gui.AdvancedChestSelectionScreen;
import com.example.villagerbot.VillagerBotMod;
import org.lwjgl.glfw.GLFW;

@Mod.EventBusSubscriber(modid = "villagerbot", bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public class AdvancedEventHandler {
    
    private static final int BOT_TOGGLE_KEY = GLFW.GLFW_KEY_B;
    private static final int BOT_STOP_KEY = GLFW.GLFW_KEY_N;
    private static AdvancedBotManager botManager = AdvancedBotManager.getInstance();
    
    @SubscribeEvent
    public static void onKeyInput(InputEvent.Key event) {
        Minecraft minecraft = Minecraft.getInstance();
        
        if (minecraft.screen == null || minecraft.screen instanceof PauseScreen) {
            // Bot açma/kapatma
            if (event.getKey() == BOT_TOGGLE_KEY && event.getAction() == GLFW.GLFW_PRESS) {
                if (botManager.isActive() || botManager.isConfiguring()) {
                    botManager.stopBot();
                    VillagerBotMod.LOGGER.info("Bot kapatıldı!");
                } else {
                    openBotInterface();
                }
            }
            
            // Bot durma
            if (event.getKey() == BOT_STOP_KEY && event.getAction() == GLFW.GLFW_PRESS) {
                botManager.stopBot();
                VillagerBotMod.LOGGER.info("Bot durduruldu!");
            }
        }
    }
    
    private static void openBotInterface() {
        Minecraft minecraft = Minecraft.getInstance();
        
        VillagerBotMod.LOGGER.info("Bot arayüzü açılıyor...");
        
        // Sandıkları tara
        botManager.startConfiguration();
        
        // Sandık seçim ekranını aç
        minecraft.setScreen(new AdvancedChestSelectionScreen());
    }
    
    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        
        Minecraft minecraft = Minecraft.getInstance();
        
        if (minecraft.player == null || minecraft.level == null) {
            return;
        }
        
        // Bot'u güncelle
        botManager.update();
    }
}
