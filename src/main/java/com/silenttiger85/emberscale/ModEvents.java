package com.silenttiger85.emberscale;

import java.util.Locale;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.AbstractSkeleton;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.EnderMan;
import net.minecraft.world.entity.monster.WitherSkeleton;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.monster.ZombifiedPiglin;
import net.minecraft.world.entity.monster.piglin.AbstractPiglin;
import net.minecraft.world.entity.player.Abilities;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodData;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import net.minecraft.world.level.storage.loot.providers.number.UniformGenerator;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.ItemAttributeModifierEvent;
import net.neoforged.neoforge.event.LootTableLoadEvent;
import net.neoforged.neoforge.event.VanillaGameEvent;
import net.neoforged.neoforge.event.enchanting.GetEnchantmentLevelEvent;
import net.neoforged.neoforge.event.entity.ProjectileImpactEvent;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

@EventBusSubscriber(modid = EmberscaleMod.MODID)
public class ModEvents {
    private static final String FLIGHT_TAG = "emberscale_flight";          // we granted flight
    private static final String FLIGHT_OFF_TAG = "emberscale_flight_off";  // player toggled flight off
    private static final String FLIGHT_DEBT_TAG = "emberscale_flight_debt"; // part of a hunger point not yet paid
    private static final String FLIGHT_TOGGLE_TAG = "emberscale_flight_toggle_time"; // last accepted toggle (game time)

    // ====================== Config check ======================
    // Send the server's config signature on login. The client compares it with its own config and warns in chat
    // on a mismatch, so a wrong bow draw animation or flight cost is not a mystery.
    @SubscribeEvent
    public static void onPlayerLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            PacketDistributor.sendToPlayer(player, new ConfigSyncPayload(Config.signature()));
        }
    }

    // ====================== Scale sources ======================
    @SubscribeEvent
    public static void onDrops(LivingDropsEvent event) {
        LivingEntity victim = event.getEntity();
        Level level = victim.level();
        if (level.isClientSide) return;

        // Beheading: a sword with the enchantment gives a 25% chance for a mob head.
        Item head = headItem(victim);
        if (head != null && hasBeheading(event.getSource()) && victim.getRandom().nextDouble() < BEHEADING_CHANCE) {
            event.getDrops().add(new ItemEntity(level, victim.getX(), victim.getY() + 0.5, victim.getZ(), new ItemStack(head)));
        }

        if (victim instanceof EnderDragon dragon) {
            double x = dragon.getX(), y = dragon.getY(), z = dragon.getZ();
            if (level.dimension() == Level.END) {
                // The exit portal appears at the island center when the dragon dies, and an item that
                // touches a portal block is teleported to the Overworld. Land the scales on the island
                // near where the dragon died: at least 10 blocks from the portal, at most 40 blocks out
                // so they stay on solid ground instead of falling into the void.
                double dist = Math.sqrt(x * x + z * z);
                double dirX = dist < 0.001 ? 1.0 : x / dist;
                double dirZ = dist < 0.001 ? 0.0 : z / dist;
                double clamped = Math.max(10.0, Math.min(dist, 40.0));
                x = dirX * clamped;
                z = dirZ * clamped;
                BlockPos ground = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, BlockPos.containing(x, 0.0, z));
                y = ground.getY() + 1;
            }
            int min = Config.DRAGON_SCALES_MIN.get();
            int max = Math.max(min, Config.DRAGON_SCALES_MAX.get());
            int count = min + dragon.getRandom().nextInt(max - min + 1);
            if (count > 0) {
                ItemEntity drop = new ItemEntity(level, x, y, z, new ItemStack(ModItems.EMBER_SCALE.get(), count));
                drop.setInvulnerable(true);
                event.getDrops().add(drop);
            }
            int beef = Config.DRAGON_BEEF_DROP.get();
            if (beef > 0) {
                ItemEntity meat = new ItemEntity(level, x, y, z, new ItemStack(ModItems.RAW_DRAGON_BEEF.get(), beef));
                meat.setInvulnerable(true);
                event.getDrops().add(meat);
            }
            if (hasBeheading(event.getSource()) && dragon.getRandom().nextDouble() < BEHEADING_CHANCE) {
                ItemEntity skull = new ItemEntity(level, x, y, z, new ItemStack(Items.DRAGON_HEAD));
                skull.setInvulnerable(true);
                event.getDrops().add(skull);
            }
        } else if (victim instanceof EnderMan && event.getSource().getEntity() instanceof Player) {
            if (victim.getRandom().nextDouble() < Config.ENDERMAN_CHANCE.get()) {
                event.getDrops().add(new ItemEntity(level, victim.getX(), victim.getY() + 0.5, victim.getZ(),
                        new ItemStack(ModItems.EMBER_SCALE.get(), 1)));
            }
        }
    }

    // ====================== Beheading enchantment ======================
    private static final double BEHEADING_CHANCE = 0.25;
    private static final ResourceKey<Enchantment> BEHEADING = ResourceKey.create(Registries.ENCHANTMENT,
            ResourceLocation.fromNamespaceAndPath(EmberscaleMod.MODID, "beheading"));

    /** Head item for this mob, or null when the mob has no head item. The dragon head is added in onDrops. */
    private static Item headItem(LivingEntity victim) {
        if (victim instanceof Creeper) return Items.CREEPER_HEAD;
        if (victim instanceof WitherSkeleton) return Items.WITHER_SKELETON_SKULL;
        if (victim instanceof AbstractSkeleton) return Items.SKELETON_SKULL;
        if (victim instanceof Zombie && !(victim instanceof ZombifiedPiglin)) return Items.ZOMBIE_HEAD;
        if (victim instanceof AbstractPiglin && !(victim instanceof ZombifiedPiglin)) return Items.PIGLIN_HEAD;
        return null;
    }

    /** True when the killer is a player and the sword in their main hand has the Beheading enchantment. */
    private static boolean hasBeheading(DamageSource source) {
        if (!(source.getEntity() instanceof Player player)) return false;
        ItemStack weapon = player.getMainHandItem();
        if (!weapon.is(ItemTags.SWORDS) && !(weapon.getItem() instanceof SwordItem)) return false;
        return player.level().registryAccess().registryOrThrow(Registries.ENCHANTMENT).getHolder(BEHEADING)
                .map(holder -> EnchantmentHelper.getItemEnchantmentLevel(holder, weapon) > 0).orElse(false);
    }

    // ====================== Silence enchantment ======================
    private static final ResourceKey<Enchantment> SILENCE = ResourceKey.create(Registries.ENCHANTMENT,
            ResourceLocation.fromNamespaceAndPath(EmberscaleMod.MODID, "silence"));

    /** True when the entity wears boots with the Silence enchantment. */
    private static boolean hasSilence(Entity entity) {
        if (!(entity instanceof LivingEntity living)) return false;
        ItemStack boots = living.getItemBySlot(EquipmentSlot.FEET);
        if (boots.isEmpty()) return false;
        return entity.level().registryAccess().registryOrThrow(Registries.ENCHANTMENT).getHolder(SILENCE)
                .map(holder -> EnchantmentHelper.getItemEnchantmentLevel(holder, boots) > 0).orElse(false);
    }

    /**
     * Sculk sensors, shriekers and wardens hear game events. Cancel every game event caused by a player
     * with Silence boots before it reaches any listener, so the player makes no vibrations.
     */
    @SubscribeEvent
    public static void onVanillaGameEvent(VanillaGameEvent event) {
        if (event.getCause() instanceof Player && hasSilence(event.getCause())) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onLootTableLoad(LootTableLoadEvent event) {
        if (event.getName().equals(ResourceLocation.withDefaultNamespace("chests/end_city_treasure"))) {
            float chance = Config.END_CITY_CHANCE.get().floatValue();
            if (chance <= 0.0F) return;
            event.getTable().addPool(LootPool.lootPool()
                    .setRolls(ConstantValue.exactly(1.0F))
                    .when(LootItemRandomChanceCondition.randomChance(chance))
                    .add(LootItem.lootTableItem(ModItems.EMBER_SCALE.get())
                            .apply(SetItemCountFunction.setCount(UniformGenerator.between(2.0F, 6.0F))))
                    .build());
        }
    }

    // ====================== Armor ======================
    private static boolean wearing(Player p, EquipmentSlot slot, Item item) {
        return p.getItemBySlot(slot).is(item);
    }

    public static boolean hasFullSet(Player p) {
        return wearing(p, EquipmentSlot.HEAD, ModItems.EMBER_HELMET.get())
                && wearing(p, EquipmentSlot.CHEST, ModItems.EMBER_CHESTPLATE.get())
                && wearing(p, EquipmentSlot.LEGS, ModItems.EMBER_LEGGINGS.get())
                && wearing(p, EquipmentSlot.FEET, ModItems.EMBER_BOOTS.get());
    }

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        Player p = event.getEntity();
        if (p.level().isClientSide) return;

        boolean head = wearing(p, EquipmentSlot.HEAD, ModItems.EMBER_HELMET.get());
        boolean chest = wearing(p, EquipmentSlot.CHEST, ModItems.EMBER_CHESTPLATE.get());
        boolean legs = wearing(p, EquipmentSlot.LEGS, ModItems.EMBER_LEGGINGS.get());
        boolean feet = wearing(p, EquipmentSlot.FEET, ModItems.EMBER_BOOTS.get());
        boolean full = head && chest && legs && feet;

        if (p.tickCount % 20 == 0) {
            if (head) {
                p.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 400, 0, true, false));
                p.addEffect(new MobEffectInstance(MobEffects.WATER_BREATHING, 400, 0, true, false));
            }
            if (chest) {
                p.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 100, 2, true, false));
                p.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 100, 2, true, false));
                // No Saturation here: it refilled hunger and made the flight cost free.
            }
            if (legs) p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 100, 2, true, false));
            if (feet) p.addEffect(new MobEffectInstance(MobEffects.JUMP, 100, 3, true, false));
            if (full) {
                p.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 100, 3, true, false));
                p.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 100, 0, true, false));
                p.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 100, 4, true, false));
                p.addEffect(new MobEffectInstance(MobEffects.DIG_SPEED, 100, 2, true, false));
            }
        }

        // Flame aura for the full set
        if (full && Config.ENABLE_AURA.get() && p.tickCount % 4 == 0 && p.level() instanceof ServerLevel sl) {
            sl.sendParticles(ParticleTypes.FLAME, p.getX(), p.getY() + 1.0, p.getZ(), 1, 0.35, 0.6, 0.35, 0.01);
        }

        handleFlight(p, full);
    }

    /**
     * Called by the keybind packet. One toggle per second per player, so a client cannot spam the key and
     * make the server rebuild its abilities many times in one tick. Server game time is used, not tickCount:
     * tickCount starts again at 0 after a respawn or a new login, which would break a stored tick value.
     */
    public static void toggleFlight(Player p) {
        CompoundTag data = p.getPersistentData();
        long now = p.level().getGameTime();
        if (now - data.getLong(FLIGHT_TOGGLE_TAG) < 20L) return;
        data.putLong(FLIGHT_TOGGLE_TAG, now);
        boolean nowOff = !data.getBoolean(FLIGHT_OFF_TAG);
        data.putBoolean(FLIGHT_OFF_TAG, nowOff);
        p.displayClientMessage(Component.translatable(nowOff ? "message.emberscale.flight_off" : "message.emberscale.flight_on"), true);
    }

    /**
     * Full set grants creative-style flight (costing hunger); removed when a piece comes off, toggled off,
     * or starving. Spectators keep their own flight, so they get no bonus and pay nothing.
     */
    private static void handleFlight(Player p, boolean full) {
        Abilities a = p.getAbilities();
        CompoundTag data = p.getPersistentData();
        boolean enabled = full && !p.isSpectator() && Config.ENABLE_FLIGHT.get() && !data.getBoolean(FLIGHT_OFF_TAG);
        boolean wants = enabled && (p.isCreative() || p.getFoodData().getFoodLevel() > 0);
        if (wants) {
            if (!a.mayfly || a.getFlyingSpeed() < 0.1F) {
                a.mayfly = true;
                a.setFlyingSpeed(0.1F);
                p.onUpdateAbilities();
            }
            data.putBoolean(FLIGHT_TAG, true);
            double cost = Config.FLIGHT_HUNGER.get();
            if (a.flying && cost > 0 && !p.isCreative()) chargeFlightHunger(p, cost, data);
        } else if (data.getBoolean(FLIGHT_TAG)) {
            data.remove(FLIGHT_TAG);
            a.setFlyingSpeed(0.05F);
            if (!p.isCreative() && !p.isSpectator()) {
                a.mayfly = false;
                a.flying = false;
            }
            p.onUpdateAbilities();
            // Say why flight stopped when hunger ran out, so the loss is not a surprise.
            if (enabled && !p.isCreative() && p.getFoodData().getFoodLevel() <= 0) {
                p.displayClientMessage(Component.translatable("message.emberscale.flight_starving"), false);
            }
        }
    }

    /**
     * Flight pays with the hunger bar. Vanilla exhaustion lowers the hidden saturation bar first, so
     * flying with any saturation left moved no hunger at all. This drops the bar itself, so the cost is
     * always visible, and keeps saturation inside the bar so it cannot hide the next point.
     */
    private static void chargeFlightHunger(Player p, double cost, CompoundTag data) {
        double debt = data.getDouble(FLIGHT_DEBT_TAG) + cost;
        int points = (int) debt;
        data.putDouble(FLIGHT_DEBT_TAG, debt - points);
        if (points <= 0) return;
        FoodData food = p.getFoodData();
        int level = Math.max(0, food.getFoodLevel() - points);
        food.setFoodLevel(level);
        if (food.getSaturationLevel() > level) food.setSaturation(level);
    }

    @SubscribeEvent
    public static void onIncomingDamage(LivingIncomingDamageEvent event) {
        DamageSource s = event.getSource();
        // Our arrows explode on impact. The blast must not hurt the player who fired it.
        if (s.is(DamageTypeTags.IS_EXPLOSION)
                && s.getDirectEntity() instanceof AbstractArrow arrow
                && arrow.getPersistentData().getBoolean(EmberBow.ARROW_TAG)
                && arrow.getOwner() == event.getEntity()) {
            event.setCanceled(true);
            return;
        }
        if (!Config.ENABLE_IMMUNITIES.get()) return;
        if (!(event.getEntity() instanceof Player p) || !hasFullSet(p)) return;
        if (s.is(DamageTypeTags.IS_FIRE)
                || s.is(DamageTypeTags.IS_FALL)
                || s.is(DamageTypeTags.IS_EXPLOSION)
                || s.is(DamageTypeTags.IS_DROWNING)
                || s.is(DamageTypeTags.IS_PROJECTILE)
                || s.is(DamageTypes.DRAGON_BREATH)
                || s.is(DamageTypes.MAGIC)
                || s.is(DamageTypes.WITHER)
                || s.is(DamageTypes.IN_WALL)
                || s.is(DamageTypes.CRAMMING)) {
            event.setCanceled(true);
        }
    }

    // Boots: step assist. Vanilla step height is 0.6; +0.5 -> 1.1 = one block, not two.
    @SubscribeEvent
    public static void onItemAttributes(ItemAttributeModifierEvent event) {
        if (Config.ENABLE_STEP_ASSIST.get() && event.getItemStack().is(ModItems.EMBER_BOOTS.get())) {
            event.addModifier(Attributes.STEP_HEIGHT,
                    new AttributeModifier(ResourceLocation.fromNamespaceAndPath(EmberscaleMod.MODID, "boots_step_assist"),
                            Config.STEP_ASSIST_BONUS.get(), AttributeModifier.Operation.ADD_VALUE),
                    EquipmentSlotGroup.FEET);
        }
    }

    // ====================== Bow arrows ======================
    @SubscribeEvent
    public static void onArrowTick(EntityTickEvent.Post event) {
        if (!(event.getEntity() instanceof AbstractArrow arrow) || !(arrow.level() instanceof ServerLevel sl)) return;
        if (!arrow.getPersistentData().getBoolean(EmberBow.ARROW_TAG)) return;
        sl.sendParticles(ParticleTypes.FLAME, arrow.getX(), arrow.getY(), arrow.getZ(), 2, 0.03, 0.03, 0.03, 0.0);
    }

    @SubscribeEvent
    public static void onProjectileImpact(ProjectileImpactEvent event) {
        Projectile proj = event.getProjectile();
        Level level = proj.level();
        if (level.isClientSide || !proj.getPersistentData().getBoolean(EmberBow.ARROW_TAG)) return;

        Vec3 hit = event.getRayTraceResult().getLocation();
        if (level instanceof ServerLevel sl) {
            sl.sendParticles(ParticleTypes.FLAME, hit.x, hit.y, hit.z, 25, 0.4, 0.4, 0.4, 0.05);
            sl.sendParticles(ParticleTypes.LAVA, hit.x, hit.y, hit.z, 6, 0.3, 0.3, 0.3, 0.0);
        }
        float radius = Config.BOW_EXPLOSION.get().floatValue();
        if (radius > 0.0F) {
            // Damages entities but never destroys blocks
            level.explode(proj, hit.x, hit.y, hit.z, radius, Level.ExplosionInteraction.NONE);
        }
        if (event.getRayTraceResult().getType() == HitResult.Type.BLOCK) {
            event.setCanceled(true);
            proj.discard();
        }
    }

    // ====================== Built-in enchantments ======================
    // Enchantments are data-driven in 1.21, so we raise the effective level dynamically.
    @SubscribeEvent
    public static void onGetEnchantmentLevel(GetEnchantmentLevelEvent event) {
        Item item = event.getStack().getItem();
        if (item == ModItems.EMBER_PICKAXE.get()) {
            int level = Config.FORTUNE_LEVEL.get();
            if (level > 0) event.getLookup().get(Enchantments.FORTUNE).ifPresent(h -> event.getEnchantments().upgrade(h, level));
        } else if (item == ModItems.EMBER_SWORD.get()) {
            int level = Config.LOOTING_LEVEL.get();
            if (level > 0) event.getLookup().get(Enchantments.LOOTING).ifPresent(h -> event.getEnchantments().upgrade(h, level));
        }
    }

    // ====================== Tooltips ======================
    private static boolean hasEnchantment(ItemStack stack, ResourceKey<Enchantment> key) {
        for (Holder<Enchantment> holder : stack.getOrDefault(DataComponents.ENCHANTMENTS, ItemEnchantments.EMPTY).keySet()) {
            if (holder.is(key)) return true;
        }
        return false;
    }

    private static String tooltipKey(Item i) {
        if (i == ModItems.EMBER_SCALE.get()) return "scale";
        if (i == ModItems.EMBER_TEMPLATE.get()) return "template";
        if (i == ModItems.EMBER_HELMET.get()) return "helmet";
        if (i == ModItems.EMBER_CHESTPLATE.get()) return "chestplate";
        if (i == ModItems.EMBER_LEGGINGS.get()) return "leggings";
        if (i == ModItems.EMBER_BOOTS.get()) return "boots";
        if (i == ModItems.EMBER_SWORD.get()) return "sword";
        if (i == ModItems.EMBER_PICKAXE.get()) return "pickaxe";
        if (i == ModItems.EMBER_AXE.get()) return "axe";
        if (i == ModItems.EMBER_SHOVEL.get()) return "shovel";
        if (i == ModItems.EMBER_HOE.get()) return "hoe";
        if (i == ModItems.EMBER_BOW.get()) return "bow";
        return null;
    }

    @SubscribeEvent
    public static void onTooltip(ItemTooltipEvent event) {
        Item item = event.getItemStack().getItem();
        var food = event.getItemStack().get(DataComponents.FOOD);
        // Only our two foods. Adding these lines to vanilla foods would change their tooltips too.
        if (food != null && (item == ModItems.RAW_DRAGON_BEEF.get() || item == ModItems.DRAGON_STEAK.get())) {
            double sat = food.saturation();
            String satText = sat == Math.rint(sat) ? String.valueOf((int) sat) : String.format(Locale.ROOT, "%.1f", sat);
            event.getToolTip().add(Component.translatable("tooltip.emberscale.food", food.nutrition(), satText)
                    .withStyle(ChatFormatting.GREEN));
            if (!food.canAlwaysEat()) {
                event.getToolTip().add(Component.translatable("tooltip.emberscale.food_full").withStyle(ChatFormatting.GRAY));
            }
        }
        // The raw beef line needs the chance and the time, so it cannot use the plain key lookup below.
        if (item == ModItems.RAW_DRAGON_BEEF.get()) {
            event.getToolTip().add(Component.translatable("tooltip.emberscale.raw_beef",
                            Math.round(ModItems.RAW_BEEF_HUNGER_CHANCE * 100), ModItems.RAW_BEEF_HUNGER_SECONDS)
                    .withStyle(ChatFormatting.GOLD));
        }
        // Beheading and Silence are our data-driven enchantments, so show what they do on any item.
        if (hasEnchantment(event.getItemStack(), BEHEADING)) {
            event.getToolTip().add(Component.translatable("tooltip.emberscale.beheading").withStyle(ChatFormatting.GRAY));
        }
        if (hasEnchantment(event.getItemStack(), SILENCE)) {
            event.getToolTip().add(Component.translatable("tooltip.emberscale.silence").withStyle(ChatFormatting.GRAY));
        }
        String key = tooltipKey(item);
        if (key == null) return;
        event.getToolTip().add(Component.translatable("tooltip.emberscale." + key).withStyle(ChatFormatting.GOLD));
        if (key.equals("pickaxe") && Config.FORTUNE_LEVEL.get() > 0) {
            event.getToolTip().add(Component.translatable("tooltip.emberscale.innate_fortune", Config.FORTUNE_LEVEL.get())
                    .withStyle(ChatFormatting.AQUA));
        }
        if (key.equals("sword") && Config.LOOTING_LEVEL.get() > 0) {
            event.getToolTip().add(Component.translatable("tooltip.emberscale.innate_looting", Config.LOOTING_LEVEL.get())
                    .withStyle(ChatFormatting.AQUA));
        }
        if (key.equals("helmet") || key.equals("chestplate") || key.equals("leggings") || key.equals("boots")) {
            event.getToolTip().add(Component.translatable("tooltip.emberscale.set_bonus").withStyle(ChatFormatting.DARK_RED));
        }
    }
}
