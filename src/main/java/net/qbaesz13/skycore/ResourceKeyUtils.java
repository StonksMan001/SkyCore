package net.qbaesz13.skycore;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

import java.util.Arrays;
import java.util.Optional;

public interface ResourceKeyUtils {
    @SuppressWarnings("unchecked")
    default <T> ResourceKey<T> getRK(T obj) {
        Optional<? extends ResourceKey<?>> key = switch (obj) {
            case Item item -> BuiltInRegistries.ITEM.getResourceKey(item);
            case Block block -> BuiltInRegistries.BLOCK.getResourceKey(block);
            case null, default -> Optional.empty();
        };
        return (ResourceKey<T>) key.orElse(null);
    }
    @SuppressWarnings("unchecked")
    default <T> ResourceKey<T>[] getRKs(T... objs) {
        return Arrays.stream(objs)
                .map(this::getRK)
                .toArray(ResourceKey[]::new);
    }
}
