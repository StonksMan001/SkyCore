package net.qbaesz13.skycore.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.animal.fox.Fox;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.qbaesz13.skycore.blocks.SC_BerryBushBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Fox.FoxEatBerriesGoal.class)
public abstract class Fox$FoxEatBerriesGoalMixin {
    @WrapOperation(method = "isValidTarget", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;is(Ljava/lang/Object;)Z"))
    private boolean fn1(BlockState instance, Object o, Operation<Boolean> original, @Local(name = "blockState") BlockState blockState) {
        return original.call(instance, o) || blockState.getBlock() instanceof SC_BerryBushBlock;
    }
    @WrapOperation(method = "onReachedTarget", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;is(Ljava/lang/Object;)Z"))
    private boolean fn2(BlockState instance, Object o, Operation<Boolean> original, @Local(name = "state") BlockState state) {
        return original.call(instance, o) || state.getBlock() instanceof SC_BerryBushBlock;
    }
    @WrapOperation(method = "pickSweetBerries", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/animal/fox/Fox;setItemSlot(Lnet/minecraft/world/entity/EquipmentSlot;Lnet/minecraft/world/item/ItemStack;)V"))
    private void fn3(Fox instance, EquipmentSlot equipmentSlot, ItemStack itemStack, Operation<Void> original, @Local(name = "state", argsOnly = true) BlockState state) {
        if (state.getBlock() instanceof SC_BerryBushBlock berryBushBlock) {
            original.call(instance, equipmentSlot, new ItemStack(berryBushBlock.getBerriesItem()));
        } else {
            original.call(instance, equipmentSlot, itemStack);
        }
    }
    @WrapOperation(method = "pickSweetBerries", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/Block;popResource(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/item/ItemStack;)V"))
    private void fn4(Level level, BlockPos pos, ItemStack itemStack, Operation<Void> original, @Local(name = "state", argsOnly = true) BlockState state) {
        if (state.getBlock() instanceof SC_BerryBushBlock berryBushBlock) {
            original.call(level, pos, new ItemStack(berryBushBlock.getBerriesItem(), itemStack.count()));
        } else {
            original.call(level, pos, itemStack);
        }
    }
}
