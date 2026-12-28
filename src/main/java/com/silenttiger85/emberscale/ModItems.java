package com.silenttiger85.emberscale;

import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.*;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.component.Unbreakable;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(EmberscaleMod.MODID);

    public static final DeferredItem<Item> EMBER_SCALE = ITEMS.register("ember_scale",
            () -> new Item(new Item.Properties().rarity(Rarity.EPIC).fireResistant()));

    // ---- Dragon meat ----
    // Raw: a snack. Cooked: nutrition 100 (vanilla steak is 8) and 140 saturation (vanilla golden carrot is 14.4).
    // Neither item uses alwaysEdible, so you cannot eat when the hunger bar is full.
    // Raw beef has a chance of the Hunger effect, like raw chicken. These two numbers drive the effect and the tooltip.
    public static final float RAW_BEEF_HUNGER_CHANCE = 0.3F;
    public static final int RAW_BEEF_HUNGER_SECONDS = 30;

    public static final DeferredItem<Item> RAW_DRAGON_BEEF = ITEMS.register("raw_dragon_beef",
            () -> new Item(new Item.Properties().food(new FoodProperties.Builder().nutrition(4).saturationModifier(0.3F)
                    .effect(() -> new MobEffectInstance(MobEffects.HUNGER, RAW_BEEF_HUNGER_SECONDS * 20, 0),
                            RAW_BEEF_HUNGER_CHANCE).build())));
    public static final DeferredItem<Item> DRAGON_STEAK = ITEMS.register("dragon_steak",
            () -> new Item(new Item.Properties().rarity(Rarity.EPIC).fireResistant()
                    .food(new FoodProperties.Builder().nutrition(100).saturationModifier(0.7F).build())));

    // Custom smithing template: replaces the vanilla Netherite Upgrade template in every Emberscale recipe
    public static final DeferredItem<Item> EMBER_TEMPLATE = ITEMS.register("emberscale_upgrade_template",
            () -> new Item(new Item.Properties().rarity(Rarity.EPIC).fireResistant()));

    // ---- Armor (all unbreakable) ----
    // durability() adds MAX_DAMAGE and sets the stack size to 1, which the enchanting table needs to accept an item.
    // UNBREAKABLE still stops all damage.
    public static final DeferredItem<ArmorItem> EMBER_HELMET = ITEMS.register("emberscale_helmet",
            () -> new ArmorItem(ModArmorMaterials.EMBER_SCALE, ArmorItem.Type.HELMET,
                    armorProps().durability(ArmorItem.Type.HELMET.getDurability(37))));
    public static final DeferredItem<ArmorItem> EMBER_CHESTPLATE = ITEMS.register("emberscale_chestplate",
            () -> new ArmorItem(ModArmorMaterials.EMBER_SCALE, ArmorItem.Type.CHESTPLATE,
                    armorProps().durability(ArmorItem.Type.CHESTPLATE.getDurability(37))));
    public static final DeferredItem<ArmorItem> EMBER_LEGGINGS = ITEMS.register("emberscale_leggings",
            () -> new ArmorItem(ModArmorMaterials.EMBER_SCALE, ArmorItem.Type.LEGGINGS,
                    armorProps().durability(ArmorItem.Type.LEGGINGS.getDurability(37))));
    public static final DeferredItem<ArmorItem> EMBER_BOOTS = ITEMS.register("emberscale_boots",
            () -> new ArmorItem(ModArmorMaterials.EMBER_SCALE, ArmorItem.Type.BOOTS,
                    armorProps().durability(ArmorItem.Type.BOOTS.getDurability(37))));

    // ---- Tools (all unbreakable) ----
    // 80 attack damage total: 1 (player base) + 16 (tier) + 63 (item).
    public static final DeferredItem<SwordItem> EMBER_SWORD = ITEMS.register("emberscale_sword",
            () -> new EmberTools.Sword(ModTiers.EMBER,
                    toolProps().attributes(SwordItem.createAttributes(ModTiers.EMBER, 63, -2.4F))));
    public static final DeferredItem<PickaxeItem> EMBER_PICKAXE = ITEMS.register("emberscale_pickaxe",
            () -> new EmberTools.Pickaxe(ModTiers.EMBER,
                    toolProps().attributes(PickaxeItem.createAttributes(ModTiers.EMBER, 1.0F, -2.8F))));
    public static final DeferredItem<AxeItem> EMBER_AXE = ITEMS.register("emberscale_axe",
            () -> new EmberTools.Axe(ModTiers.EMBER,
                    toolProps().attributes(AxeItem.createAttributes(ModTiers.EMBER, 6.0F, -3.0F))));
    public static final DeferredItem<ShovelItem> EMBER_SHOVEL = ITEMS.register("emberscale_shovel",
            () -> new EmberTools.Shovel(ModTiers.EMBER,
                    toolProps().attributes(ShovelItem.createAttributes(ModTiers.EMBER, 1.5F, -3.0F))));
    public static final DeferredItem<HoeItem> EMBER_HOE = ITEMS.register("emberscale_hoe",
            () -> new EmberTools.Hoe(ModTiers.EMBER,
                    toolProps().attributes(HoeItem.createAttributes(ModTiers.EMBER, -14.0F, 0.0F))));

    // durability(384) is the same value as the vanilla bow. UNBREAKABLE still stops all damage.
    public static final DeferredItem<EmberBow> EMBER_BOW = ITEMS.register("emberscale_bow",
            () -> new EmberBow(toolProps().durability(384)));

    private static Item.Properties toolProps() {
        return new Item.Properties()
                .fireResistant()
                .rarity(Rarity.EPIC)
                .durability((int) ModTiers.EMBER.getUses())
                .component(DataComponents.UNBREAKABLE, new Unbreakable(true));
    }

    // Unbreakable, so no durability value is needed.
    private static Item.Properties armorProps() {
        return new Item.Properties()
                .fireResistant()
                .rarity(Rarity.EPIC)
                .component(DataComponents.UNBREAKABLE, new Unbreakable(true));
    }
}
