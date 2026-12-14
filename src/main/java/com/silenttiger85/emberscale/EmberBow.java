package com.silenttiger85.emberscale;

import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;

/**
 * Overpowered bow: needs no arrows, draws faster, fires a fan of fast flaming piercing arrows
 * that explode on impact (explosions never break blocks). Everything is configurable.
 */
public class EmberBow extends BowItem {
    public static final String ARROW_TAG = "emberscale_arrow";

    public EmberBow(Properties props) {
        super(props);
    }

    public static int drawSpeed() {
        return Config.BOW_DRAW_SPEED.get();
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        player.startUsingItem(hand); // no ammo check: infinite arrows
        return InteractionResultHolder.consume(player.getItemInHand(hand));
    }

    @Override
    public void releaseUsing(ItemStack stack, Level level, LivingEntity shooter, int timeLeft) {
        if (!(shooter instanceof Player player)) return;

        int charge = (72000 - timeLeft) * drawSpeed();
        float power = getPowerForTime(charge);
        if (power < 0.1F) return;

        if (!level.isClientSide) {
            // In 1.21 piercing is read from the weapon's enchantments, so fire from a copy with Piercing
            ItemStack weapon = stack.copy();
            int pierce = Config.BOW_PIERCE.get();
            if (pierce > 0) {
                weapon.enchant(level.registryAccess().registryOrThrow(Registries.ENCHANTMENT)
                        .getHolderOrThrow(Enchantments.PIERCING), pierce);
            }
            int count = Config.BOW_ARROWS.get();
            for (int i = 0; i < count; i++) {
                float offset = (i - (count - 1) / 2.0F) * 8.0F; // fan spread in degrees
                Arrow arrow = new Arrow(level, player, new ItemStack(Items.ARROW), weapon);
                arrow.shootFromRotation(player, player.getXRot(), player.getYRot() + offset, 0.0F, power * 6.0F, 0.5F);
                arrow.setBaseDamage(Config.BOW_DAMAGE.get());
                arrow.setCritArrow(power >= 1.0F);
                if (Config.BOW_FIRE.get()) arrow.setRemainingFireTicks(2000);
                arrow.pickup = AbstractArrow.Pickup.DISALLOWED;
                arrow.getPersistentData().putBoolean(ARROW_TAG, true);
                level.addFreshEntity(arrow);
            }
        }
        level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.ARROW_SHOOT,
                SoundSource.PLAYERS, 1.0F, 1.0F / (level.getRandom().nextFloat() * 0.4F + 1.2F) + power * 0.5F);
    }
}
