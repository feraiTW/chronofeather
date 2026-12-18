package com.example.chronofeather;

import net.fabricmc.api.ModInitializer;

public class ChronoFeatherMod implements ModInitializer {
    public static final String MOD_ID = "chronofeather";

    @Override
    public void onInitialize() {
        ModItems.register();
    }
}
