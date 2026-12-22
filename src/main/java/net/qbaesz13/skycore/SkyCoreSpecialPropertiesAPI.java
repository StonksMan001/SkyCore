package net.qbaesz13.skycore;

import net.fabricmc.fabric.api.item.v1.DefaultItemComponentEvents;
import net.fabricmc.fabric.api.registry.FlammableBlockRegistry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.component.Compostable;
import net.minecraft.world.item.component.CookingFuel;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.storage.loot.providers.number.floats.ResolvableFloat;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProvider;
import net.minecraft.world.level.storage.loot.providers.number.ints.ResolvableInt;

public class SkyCoreSpecialPropertiesAPI {
    public interface FuelItemsHelper {
        default void createFuelItemInstance(DefaultItemComponentEvents.ModifyContext modifyContext, ItemLike itemLike, int value) {
            modifyContext.modify(itemLike.asItem(), builder -> {
                builder.set(DataComponents.COOKING_FUEL, new CookingFuel(new ResolvableInt.Constant(value), new ResolvableFloat.Constant(1)));
            });
        }
    }
    public interface CompostableItemsHelper {
        default void createCompostableItemInstance(DefaultItemComponentEvents.ModifyContext modifyContext, ItemLike itemLike, ResourceKey<ContextIntProvider> key) {
            modifyContext.modify(itemLike.asItem(), builder -> {
                builder.set(DataComponents.COMPOSTABLE, new Compostable(ResolvableInt.fromKey(key)));
            });
        }
    }
    public interface FlammableBlocksHelper {
        default void createFlammableBlockInstance(Block flammableBlock, Block parent) {
            FlammableBlockRegistry.getDefaultInstance().add(flammableBlock, SkyCoreUtils.getIgniteChance(parent), SkyCoreUtils.getBurnChance(parent));
        }
    }
}
