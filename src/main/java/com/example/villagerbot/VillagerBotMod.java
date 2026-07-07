package com.example.villagerbot;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.javafxmod.FXModLauncher;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.config.ModConfig;
import com.example.villagerbot.config.BotConfig;
import net.minecraftforge.api.distmarker.OnlyIn;

@Mod("villagerbot")
public class VillagerBotMod {
    public static final String MODID = "villagerbot";
    public static final Logger LOGGER = LoggerFactory.getLogger(MODID);

    public VillagerBotMod(FXModLauncher modEventBus) {
        IEventBus modEventBus = modEventBus.getModEventBus();
        
        modEventBus.addListener(this::clientSetup);
        
        BotConfig.register(ModLoadingContext.getInstance());
        
        LOGGER.info("Villager Trade Bot Modu Başlatıldı!");
    }

    @OnlyIn(Dist.CLIENT)
    private void clientSetup(final FMLClientSetupEvent event) {
        LOGGER.info("Client kurulumu tamamlandı!");
    }
}
