package com.example.villagerbot.event;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.javafxmod.FXModLauncher;
import net.minecraft.client.Minecraft;
import net.minecraft.client.KeyboardHandler;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraftforge.client.event.InputEvent;
import com.example.villagerbot.bot.BotManager;
import com.example.villagerbot.gui.ChestSelectionScreen;
import org.lwjgl.glfw.GLFW;

@Mod.EventBusSubscriber(modid = "villagerbot", bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public class ClientEventHandler {
    
    private static final int BOT_TOGGLE_KEY = GLFW.GLFW_KEY_B;
    private static BotManager botManager = BotManager.getInstance();
    
    @SubscribeEvent
    public static void onKeyInput(InputEvent.Key event) {
        Minecraft minecraft = Minecraft.getInstance();
        
        if (minecraft.screen == null || minecraft.screen instanceof PauseScreen) {
            if (event.getKey() == BOT_TOGGLE_KEY && event.getAction() == GLFW.GLFW_PRESS) {
                openBotInterface();
            }
        }
    }
    
    private static void openBotInterface() {
        Minecraft minecraft = Minecraft.getInstance();
        
        // Sandıkları tara
        botManager.startConfiguration();
        
        // Sandık seçim ekranını aç
        minecraft.setScreen(new ChestSelectionScreen());
    }
}
