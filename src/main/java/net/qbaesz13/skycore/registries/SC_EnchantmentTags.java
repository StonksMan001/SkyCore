package net.qbaesz13.skycore.registries;

import net.minecraft.tags.TagKey;
import net.minecraft.world.item.enchantment.Enchantment;
import net.qbaesz13.skycore.SkyCore;
import net.qbaesz13.skycore.SkyCoreRegistryHelper;

import java.lang.invoke.MethodHandles;

public class SC_EnchantmentTags {
    public static final TagKey<Enchantment> PRIMITIVENESS_CURSE_EXCLUSIVE = SkyCore.SKYCORE.createEnchantmentTag("primitiveness_curse_exclusive");
    public static void register() {
        SkyCoreRegistryHelper.register(MethodHandles.lookup().lookupClass(), SkyCore.LOGGER);
    }
}
