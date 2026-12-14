package com.silenttiger85.emberscale;

import net.minecraft.tags.BlockTags;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.common.SimpleTier;

public class ModTiers {
    // incorrect-blocks tag, durability, mining speed, attack damage bonus, enchantability, repair item
    public static final Tier EMBER = new SimpleTier(
            BlockTags.INCORRECT_FOR_NETHERITE_TOOL,
            10000,
            30.0F,
            16.0F,
            30,
            () -> Ingredient.of(ModItems.EMBER_SCALE.get())
    );
}
