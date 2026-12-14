package com.silenttiger85.emberscale;

import java.util.ArrayDeque;
import java.util.LinkedHashSet;
import java.util.Set;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.HoeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.PickaxeItem;
import net.minecraft.world.item.ShovelItem;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/** Tool classes with the overpowered behaviour. Sneak while chopping to disable tree felling. */
public final class EmberTools {
    private static boolean breaking = false; // guards against recursion

    private EmberTools() {}

    /** Fells every connected log (up to 512). */
    static void fellTree(Level level, BlockPos origin, LivingEntity miner) {
        if (level.isClientSide || breaking || !(miner instanceof ServerPlayer player) || player.isShiftKeyDown()) return;
        Set<BlockPos> found = new LinkedHashSet<>();
        ArrayDeque<BlockPos> queue = new ArrayDeque<>();
        queue.add(origin);
        found.add(origin);
        while (!queue.isEmpty() && found.size() < 512) {
            BlockPos cur = queue.poll();
            for (BlockPos n : BlockPos.betweenClosed(cur.offset(-1, -1, -1), cur.offset(1, 1, 1))) {
                if (found.contains(n) || !level.getBlockState(n).is(BlockTags.LOGS)) continue;
                BlockPos im = n.immutable();
                found.add(im);
                queue.add(im);
            }
        }
        breaking = true;
        try {
            for (BlockPos p : found) {
                if (!p.equals(origin)) player.gameMode.destroyBlock(p);
            }
        } finally {
            breaking = false;
        }
    }

    /**
     * Lightning around the struck mob. The bolt is a visual only flash, because a real one would also burn and
     * hurt the player and set fire to blocks. The damage goes to mobs in the configured radius around the target
     * and counts as the wielder's hit. The wielder, other players and any tamed animal are not hurt.
     */
    private static void lightningStrike(ServerLevel level, LivingEntity target, LivingEntity attacker) {
        LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(level);
        if (bolt != null) {
            bolt.moveTo(target.getX(), target.getY(), target.getZ());
            bolt.setVisualOnly(true);
            level.addFreshEntity(bolt);
        }
        float damage = Config.LIGHTNING_DAMAGE.get().floatValue();
        if (damage <= 0) return;

        DamageSource source = level.damageSources().source(DamageTypes.LIGHTNING_BOLT, null, attacker);
        var area = target.getBoundingBox().inflate(Config.LIGHTNING_RADIUS.get());
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, area)) {
            if (e instanceof Player || e == attacker) continue;               // never you or other players
            if (e instanceof OwnableEntity pet && pet.getOwnerUUID() != null) continue; // any tamed animal
            e.hurt(source, damage);
            e.igniteForSeconds(8);
        }
    }

    public static class Sword extends SwordItem {
        public Sword(Tier tier, Item.Properties props) { super(tier, props); }

        @Override
        public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
            target.igniteForSeconds(8);
            target.addEffect(new MobEffectInstance(MobEffects.GLOWING, 200));
            target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 100, 2));
            float heal = Config.SWORD_HEAL.get().floatValue();
            if (heal > 0) attacker.heal(heal);

            if (target.level() instanceof ServerLevel sl) {
                sl.sendParticles(ParticleTypes.FLAME, target.getX(), target.getY() + target.getBbHeight() / 2.0, target.getZ(),
                        15, 0.3, 0.4, 0.3, 0.05);
                if (sl.random.nextDouble() < Config.LIGHTNING_CHANCE.get()) {
                    lightningStrike(sl, target, attacker);
                }
            }
            return super.hurtEnemy(stack, target, attacker);
        }
    }

    public static class Pickaxe extends PickaxeItem {
        public Pickaxe(Tier tier, Item.Properties props) { super(tier, props); }
    }

    public static class Shovel extends ShovelItem {
        public Shovel(Tier tier, Item.Properties props) { super(tier, props); }
    }

    public static class Axe extends AxeItem {
        public Axe(Tier tier, Item.Properties props) { super(tier, props); }

        @Override
        public boolean mineBlock(ItemStack stack, Level level, BlockState state, BlockPos pos, LivingEntity miner) {
            if (Config.TREE_FELLING.get() && state.is(BlockTags.LOGS)) fellTree(level, pos, miner);
            return super.mineBlock(stack, level, state, pos, miner);
        }
    }

    public static class Hoe extends HoeItem {
        public Hoe(Tier tier, Item.Properties props) { super(tier, props); }
    }
}
