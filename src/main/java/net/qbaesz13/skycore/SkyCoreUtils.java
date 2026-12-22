package net.qbaesz13.skycore;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.scores.PlayerTeam;
import net.qbaesz13.skycore.items.SC_BowItem;
import net.qbaesz13.skycore.items.SC_CrossbowItem;
import net.qbaesz13.skycore.mixin.accessors.FireBlockAccessors;
import net.qbaesz13.skycore.registries.SC_Enchantments;

import java.util.List;
import java.util.function.Consumer;

public interface SkyCoreUtils {
    static boolean wrapRangedWeaponHardcodedCallsIfPresent(ItemStack instance, Item item, Operation<Boolean> original) {
        if (item instanceof BowItem) {
            return original.call(instance, item) || instance.getItem() instanceof SC_BowItem;
        }
        if (item instanceof CrossbowItem) {
            return original.call(instance, item) || instance.getItem() instanceof SC_CrossbowItem;
        }
        return original.call(instance, item);
    }
    static void executeForPlayersWithinDistance(Level level, BlockPos blockPos, int distance, Consumer<Player> function) {
        AABB box = new AABB(blockPos).inflate(distance);
        List<Player> list = level.getEntitiesOfClass(Player.class, box);
        if (!list.isEmpty()) {
            for (Player playerEntity : list) {
                if (blockPos.closerToCenterThan(playerEntity.position(), distance)) function.accept(playerEntity);
            }
        }
    }
    static boolean alwaysPredicate(Object... arg) {
        return true;
    }
    static boolean neverPredicate(Object... arg) {
        return false;
    }
    static void makeUnrepairable(ItemStack itemStack) {
        if (itemStack.get(DataComponents.REPAIRABLE) != null) itemStack.set(DataComponents.REPAIRABLE, null);
    }
    static void enchantStackWithPrimitiveness(ItemStack stack, HolderLookup.Provider provider) {
        addEnchantmentToStack(stack, provider, SC_Enchantments.PRIMITIVENESS_CURSE, 1);
    }
    static void addEnchantmentToStack(ItemStack itemStack, HolderLookup.Provider provider, ResourceKey<Enchantment> enchantment, int level) {
        if (provider == null) return;
        enchantInWorld(itemStack, enchantment, level, provider.lookup(Registries.ENCHANTMENT).orElse(null));
    }
    static void enchantInWorld(ItemStack stack, ResourceKey<Enchantment> enchantment, int level, HolderLookup.RegistryLookup<Enchantment> lookup) {
        if (lookup == null) return;
        lookup.get(enchantment).map(e -> {
            stack.enchant(e, level);
            return true;
        });
    }
    static boolean isEntityEnemy(LivingEntity target, Player playerEntity, boolean targetPlayers) {
        if (!targetPlayers && target instanceof Player) return false;
        boolean isHostile = target instanceof Enemy
                || target instanceof Monster
                || (target instanceof Player otherPlayer
                && !otherPlayer.isCreative()
                && !otherPlayer.isSpectator());
        if (!isHostile) return false;
        return !areAllies(target, playerEntity);
    }
    static boolean areAllies(LivingEntity livingEntity, LivingEntity livingEntity2) {
        PlayerTeam team1 = livingEntity.getTeam();
        PlayerTeam team2 = livingEntity2.getTeam();
        if (livingEntity == livingEntity2) return true;
        return team1 == team2 && team1 != null;
    }
    static Holder<Enchantment> getEnchantmentRegistryEntry(Level world, ResourceKey<Enchantment> enchantment) {
        return world.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).get(enchantment).orElseThrow();
    }
    static int getBurnChance(Block block) {
        return ((FireBlockAccessors) Blocks.FIRE).getBurnOdds().getInt(block);
    }
    static int getIgniteChance(Block block) {
        return ((FireBlockAccessors) Blocks.FIRE).getIgniteOdds().getInt(block);
    }
}
