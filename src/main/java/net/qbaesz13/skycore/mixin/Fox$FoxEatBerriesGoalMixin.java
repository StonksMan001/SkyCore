package net.qbaesz13.skycore.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.world.entity.animal.fox.Fox;
import net.minecraft.world.level.block.SweetBerryBushBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Fox.FoxEatBerriesGoal.class)
public abstract class Fox$FoxEatBerriesGoalMixin {
    @WrapOperation(method = "isValidTarget", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;is(Ljava/lang/Object;)Z"))
    private boolean fn1(BlockState instance, Object o, Operation<Boolean> original, @Local(name = "blockState") BlockState blockState) {
        return original.call(instance, o) || blockState.getBlock() instanceof SweetBerryBushBlock;
    }
    @WrapOperation(method = "onReachedTarget", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;is(Ljava/lang/Object;)Z"))
    private boolean fn2(BlockState instance, Object o, Operation<Boolean> original, @Local(name = "state") BlockState state) {
        return original.call(instance, o) || state.getBlock() instanceof SweetBerryBushBlock;
    }
}
