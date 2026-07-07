package com.example.villagerbot.config;

import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.common.ForgeConfigSpec;

public class BotConfig {
    
    public static final ForgeConfigSpec.Builder BUILDER = new ForgeConfigSpec.Builder();
    public static final ForgeConfigSpec SPEC;
    
    public static final ForgeConfigSpec.IntValue SCAN_RADIUS;
    public static final ForgeConfigSpec.IntValue TRADE_DELAY;
    public static final ForgeConfigSpec.BooleanValue AUTO_START;
    
    static {
        BUILDER.push("Bot Ayarları");
        
        SCAN_RADIUS = BUILDER
            .comment("Bot'un çevresi kaç blok taranacak")
            .defineInRange("scanRadius", 32, 10, 128);
        
        TRADE_DELAY = BUILDER
            .comment("Ticaret arasında gecikme (tick)")
            .defineInRange("tradeDelay", 20, 5, 100);
        
        AUTO_START = BUILDER
            .comment("Oyun başladığında bot otomatik başlasın mı?")
            .define("autoStart", false);
        
        BUILDER.pop();
        
        SPEC = BUILDER.build();
    }
    
    public static void register(ModLoadingContext context) {
        context.registerConfig(ModConfig.Type.CLIENT, SPEC);
    }
}
