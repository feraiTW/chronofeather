package com.example.chronofeather;

import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;

public class ModItems {
    public static final ResourceKey<Item> CHRONO_FEATHER_KEY = ResourceKey.create(
            Registries.ITEM,
            Identifier.fromNamespaceAndPath(ChronoFeatherMod.MOD_ID, "chrono_feather")
    );

    public static final Item CHRONO_FEATHER = Registry.register(
            BuiltInRegistries.ITEM,
            CHRONO_FEATHER_KEY,
            new ChronoFeatherItem(new Item.Properties()
                    .setId(CHRONO_FEATHER_KEY)
                    .stacksTo(1)
                    .rarity(Rarity.RARE))
    );

    public static void register() {
        ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.TOOLS_AND_UTILITIES)
                .register(entries -> entries.accept(CHRONO_FEATHER));
    }
}
