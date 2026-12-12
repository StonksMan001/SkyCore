package net.qbaesz13.skycore.registries;

import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.qbaesz13.skycore.SkyCore;
import net.qbaesz13.skycore.SkyCoreRegistryHelper;

import java.lang.invoke.MethodHandles;

public class SC_ItemTags {
    public static final TagKey<Item> HAS_DURABILITY_BOWS = SkyCore.SKYCORE.createItemTag("has_durability/bows");
    public static final TagKey<Item> HAS_DURABILITY_CROSSBOWS = SkyCore.SKYCORE.createItemTag("has_durability/crossbows");
    public static final TagKey<Item> HAS_DURABILITY_DURABLE = SkyCore.SKYCORE.createItemTag("has_durability/durable");

    public static void register() {
        SkyCoreRegistryHelper.register(MethodHandles.lookup().lookupClass(), SkyCore.LOGGER);
    }
}
