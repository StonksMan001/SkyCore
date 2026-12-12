package net.qbaesz13.skycore.registries;

import net.minecraft.core.HolderGetter;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.enchantment.Enchantment;
import net.qbaesz13.skycore.SkyCore;
import net.qbaesz13.skycore.SkyCoreRegistryHelper;

import java.lang.invoke.MethodHandles;

public class SC_Enchantments {
    public static ResourceKey<Enchantment> PRIMITIVENESS_CURSE = SkyCore.SKYCORE.createEnchantmentResourceKey("primitiveness_curse");
    public static void bootstrap(BootstrapContext<Enchantment> ctx) {
        HolderGetter<Item> items = ctx.lookup(Registries.ITEM);
        ctx.register(
                SC_Enchantments.PRIMITIVENESS_CURSE,
                Enchantment.enchantment(
                        Enchantment.definition(
                                items.getOrThrow(ItemTags.DURABILITY_ENCHANTABLE),
                                1,
                                1,
                                Enchantment.constantCost(25),
                                Enchantment.constantCost(50),
                                8,
                                EquipmentSlotGroup.ANY
                        )
                ).exclusiveWith(
                        ctx.lookup(Registries.ENCHANTMENT)
                                .getOrThrow(SC_EnchantmentTags.PRIMITIVENESS_CURSE_EXCLUSIVE)
                ).build(SC_Enchantments.PRIMITIVENESS_CURSE.identifier())
        );
    }
    public static void register() {
        SkyCoreRegistryHelper.register(MethodHandles.lookup().lookupClass(), SkyCore.LOGGER);
    }
}
