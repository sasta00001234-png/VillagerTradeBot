package com.example.villagerbot.event;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.client.event.TickEvent;
import net.minecraft.client.Minecraft;
import com.example.villagerbot.bot.BotManager;

@Mod.EventBusSubscriber(modid = "villagerbot", bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public class TickEventHandler {
    
    private static final BotManager botManager = BotManager.getInstance();
    
    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        
        Minecraft minecraft = Minecraft.getInstance();
        
        if (minecraft.player == null || minecraft.level == null) {
            return;
        }
        
        // Bot'u güncelle
        botManager.updateBot();
    }
}
