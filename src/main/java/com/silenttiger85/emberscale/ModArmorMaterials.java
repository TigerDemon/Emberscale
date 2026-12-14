package com.silenttiger85.emberscale;

import java.util.EnumMap;
import java.util.List;

import net.minecraft.Util;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModArmorMaterials {
    public static final DeferredRegister<ArmorMaterial> ARMOR_MATERIALS =
            DeferredRegister.create(Registries.ARMOR_MATERIAL, EmberscaleMod.MODID);

    public static final Holder<ArmorMaterial> EMBER_SCALE = ARMOR_MATERIALS.register("emberscale", () ->
            new ArmorMaterial(
                    Util.make(new EnumMap<>(ArmorItem.Type.class), map -> {
                        map.put(ArmorItem.Type.BOOTS, 8);
                        map.put(ArmorItem.Type.LEGGINGS, 12);
                        map.put(ArmorItem.Type.CHESTPLATE, 16);
                        map.put(ArmorItem.Type.HELMET, 8);
                        map.put(ArmorItem.Type.BODY, 16);
                    }),
                    30,
                    SoundEvents.ARMOR_EQUIP_NETHERITE,
                    () -> Ingredient.of(ModItems.EMBER_SCALE.get()),
                    // textures/models/armor/emberscale_layer_1.png and _layer_2.png
                    List.of(new ArmorMaterial.Layer(ResourceLocation.fromNamespaceAndPath(EmberscaleMod.MODID, "emberscale"))),
                    20.0F,   // toughness (vanilla max is 20)
                    1.0F     // knockback resistance (1.0 = immune)
            ));
}
