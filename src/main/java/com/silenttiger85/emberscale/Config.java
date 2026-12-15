package com.silenttiger85.emberscale;

import net.neoforged.neoforge.common.ModConfigSpec;

/** Server-owner friendly settings. File: config/emberscale-common.toml */
public class Config {
    private static final ModConfigSpec.Builder B = new ModConfigSpec.Builder();

    // ---- Scale sources ----
    public static final ModConfigSpec.IntValue DRAGON_SCALES_MIN = B.comment("Minimum Ember Scales dropped by the Ender Dragon")
            .defineInRange("scales.dragonMin", 24, 0, 64);
    public static final ModConfigSpec.IntValue DRAGON_SCALES_MAX = B.comment("Maximum Ember Scales dropped by the Ender Dragon")
            .defineInRange("scales.dragonMax", 32, 0, 64);
    public static final ModConfigSpec.DoubleValue ENDERMAN_CHANCE = B.comment("Chance (0-1) an Enderman killed by a player drops 1 Ember Scale")
            .defineInRange("scales.endermanChance", 0.02, 0.0, 1.0);
    public static final ModConfigSpec.DoubleValue END_CITY_CHANCE = B.comment("Chance (0-1) an End City treasure chest contains 2-6 Ember Scales")
            .defineInRange("scales.endCityChestChance", 0.2, 0.0, 1.0);

    // ---- Food ----
    public static final ModConfigSpec.IntValue DRAGON_BEEF_DROP = B.comment("Raw Dragon Beef dropped by the Ender Dragon (0 = none)")
            .defineInRange("food.dragonBeefDrop", 8, 0, 64);

    // ---- Bow ----
    public static final ModConfigSpec.DoubleValue BOW_DAMAGE = B.comment("Base arrow damage (final damage = this x arrow speed, ~6 at full draw)")
            .defineInRange("bow.baseDamage", 18.0, 0.0, 1000.0);
    public static final ModConfigSpec.DoubleValue BOW_EXPLOSION = B.comment("Explosion radius on impact (0 disables). Never breaks blocks.")
            .defineInRange("bow.explosionRadius", 3.5, 0.0, 10.0);
    public static final ModConfigSpec.IntValue BOW_DRAW_SPEED = B.comment("Draw speed multiplier (vanilla = 1)")
            .defineInRange("bow.drawSpeedMultiplier", 3, 1, 10);
    public static final ModConfigSpec.IntValue BOW_ARROWS = B.comment("Arrows fired per shot")
            .defineInRange("bow.arrowsPerShot", 3, 1, 9);
    public static final ModConfigSpec.IntValue BOW_PIERCE = B.comment("Piercing level of the arrows (0 disables)")
            .defineInRange("bow.pierceLevel", 5, 0, 10);
    public static final ModConfigSpec.BooleanValue BOW_FIRE = B.comment("Arrows set targets on fire")
            .define("bow.flamingArrows", true);

    // ---- Tools ----
    public static final ModConfigSpec.BooleanValue TREE_FELLING = B.comment("Axe fells whole trees (sneak to chop a single log)")
            .define("tools.treeFelling", true);
    public static final ModConfigSpec.DoubleValue SWORD_HEAL = B.comment("Hearts-worth of HP (1.0 = half a heart) the sword heals you per hit")
            .defineInRange("tools.swordHealPerHit", 2.0, 0.0, 40.0);
    public static final ModConfigSpec.DoubleValue LIGHTNING_CHANCE = B.comment("Chance (0-1) per sword hit of a lightning strike")
            .defineInRange("tools.swordLightningChance", 0.25, 0.0, 1.0);
    public static final ModConfigSpec.DoubleValue LIGHTNING_DAMAGE = B.comment("Damage the strike deals to nearby mobs (0 = visual only). Players and tamed animals are never hurt.")
            .defineInRange("tools.swordLightningDamage", 20.0, 0.0, 200.0);
    public static final ModConfigSpec.IntValue LIGHTNING_RADIUS = B.comment("How far (in blocks) around the struck mob the lightning hurts other mobs (0 = only the struck mob)")
            .defineInRange("tools.swordLightningRadius", 4, 0, 16);

    public static final ModConfigSpec.IntValue FORTUNE_LEVEL = B.comment("Built-in Fortune level on the pickaxe (0 disables)")
            .defineInRange("tools.pickaxeFortuneLevel", 10, 0, 255);
    public static final ModConfigSpec.IntValue LOOTING_LEVEL = B.comment("Built-in Looting level on the sword (0 disables)")
            .defineInRange("tools.swordLootingLevel", 10, 0, 255);

    // ---- Armor ----
    public static final ModConfigSpec.BooleanValue ENABLE_FLIGHT = B.comment("Full set grants creative-style flight")
            .define("armor.enableFlight", true);
    public static final ModConfigSpec.DoubleValue FLIGHT_HUNGER = B.comment("Hunger points taken from the hunger bar every tick while flying (0 = free flight; 0.005 = 1 point per 10s, so a full bar lasts 200s)")
            .defineInRange("armor.flightHungerPerTick", 0.005, 0.0, 1.0);
    public static final ModConfigSpec.BooleanValue ENABLE_STEP_ASSIST = B.comment("Boots grant step assist")
            .define("armor.enableStepAssist", true);
    public static final ModConfigSpec.DoubleValue STEP_ASSIST_BONUS = B.comment("Extra step height added by the boots (vanilla is 0.6; 0.5 = exactly one block)")
            .defineInRange("armor.stepAssistBonus", 0.5, 0.0, 1.4);
    public static final ModConfigSpec.BooleanValue ENABLE_IMMUNITIES = B.comment("Full set grants immunity to fall/fire/explosion/drowning/projectile/magic damage")
            .define("armor.enableDamageImmunities", true);
    public static final ModConfigSpec.BooleanValue ENABLE_AURA = B.comment("Full set shows a flame aura")
            .define("armor.enableAuraParticles", true);

    public static final ModConfigSpec SPEC = B.build();

    /** One string that changes when any setting changes. Used to compare client and server configs. */
    public static String signature() {
        return String.join("|",
                String.valueOf(DRAGON_SCALES_MIN.get()),
                String.valueOf(DRAGON_SCALES_MAX.get()),
                String.valueOf(ENDERMAN_CHANCE.get()),
                String.valueOf(END_CITY_CHANCE.get()),
                String.valueOf(DRAGON_BEEF_DROP.get()),
                String.valueOf(BOW_DAMAGE.get()),
                String.valueOf(BOW_EXPLOSION.get()),
                String.valueOf(BOW_DRAW_SPEED.get()),
                String.valueOf(BOW_ARROWS.get()),
                String.valueOf(BOW_PIERCE.get()),
                String.valueOf(BOW_FIRE.get()),
                String.valueOf(TREE_FELLING.get()),
                String.valueOf(SWORD_HEAL.get()),
                String.valueOf(LIGHTNING_CHANCE.get()),
                String.valueOf(LIGHTNING_DAMAGE.get()),
                String.valueOf(LIGHTNING_RADIUS.get()),
                String.valueOf(FORTUNE_LEVEL.get()),
                String.valueOf(LOOTING_LEVEL.get()),
                String.valueOf(ENABLE_FLIGHT.get()),
                String.valueOf(FLIGHT_HUNGER.get()),
                String.valueOf(ENABLE_STEP_ASSIST.get()),
                String.valueOf(STEP_ASSIST_BONUS.get()),
                String.valueOf(ENABLE_IMMUNITIES.get()),
                String.valueOf(ENABLE_AURA.get()));
    }
}
