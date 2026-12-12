package net.qbaesz13.skycore.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.world.item.BowItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(BowItem.class)
public abstract class BowItemMixin {
    @WrapOperation(method = "releaseUsing", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/BowItem;getPowerForTime(I)F"))
    private float getPullTimeOfSkyCoreBows(int useTicks, Operation<Float> original) {
        if (((Object)this) instanceof net.qbaesz13.skycore.items.SC_BowItem scBowItem) return scBowItem.getCustomPowerForTime(useTicks);
        return original.call(useTicks);
    }
}
