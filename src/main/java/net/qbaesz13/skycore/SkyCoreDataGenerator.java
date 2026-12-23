package net.qbaesz13.skycore;

import net.fabricmc.fabric.api.datagen.v1.DataGeneratorEntrypoint;
import net.fabricmc.fabric.api.datagen.v1.FabricDataGenerator;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricDynamicRegistryProvider;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagsProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.RegistrySetBuilder;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.tags.EnchantmentTagsProvider;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.enchantment.Enchantments;
import net.qbaesz13.skycore.registries.SC_EnchantmentTags;
import net.qbaesz13.skycore.registries.SC_Enchantments;
import net.qbaesz13.skycore.registries.SC_ItemTags;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.NullMarked;

public class SkyCoreDataGenerator implements DataGeneratorEntrypoint {
	@Override
	public void onInitializeDataGenerator(@NonNull FabricDataGenerator fabricDataGenerator) {
		FabricDataGenerator.Pack pack = fabricDataGenerator.createPack();
		pack.addProvider((output, registriesFuture) -> new FabricDynamicRegistryProvider(output, registriesFuture) {
			@Override @NullMarked
			protected void configure(HolderLookup.Provider registries, Entries entries) {
				entries.addAll(registries.lookupOrThrow(Registries.ENCHANTMENT));
			}
			@Override
			public @NonNull String getName() {
				return "SkyCore_RegistryDataGenerator";
			}
		});
		pack.addProvider((output, registriesFuture) -> new FabricTagsProvider.ItemTagsProvider(output, registriesFuture) {
			@Override
			protected void addTags(HolderLookup.@NonNull Provider registries) {
				tag(ItemTags.BOW_ENCHANTABLE).addOptionalTag(SC_ItemTags.HAS_DURABILITY_BOWS);
				tag(ItemTags.CROSSBOW_ENCHANTABLE).addOptionalTag(SC_ItemTags.HAS_DURABILITY_CROSSBOWS);
				tag(ItemTags.DURABILITY_ENCHANTABLE)
						.addOptionalTag(SC_ItemTags.HAS_DURABILITY_DURABLE)
						.addOptionalTag(SC_ItemTags.HAS_DURABILITY_BOWS)
						.addOptionalTag(SC_ItemTags.HAS_DURABILITY_CROSSBOWS);
			}
		});
		pack.addProvider(((output, registriesFuture) -> new EnchantmentTagsProvider(output, registriesFuture) {
			@Override
			protected void addTags(HolderLookup.@NonNull Provider registries) {
				tag(SC_EnchantmentTags.PRIMITIVENESS_CURSE_EXCLUSIVE)
						.add(Enchantments.MENDING)
						.add(Enchantments.UNBREAKING);
				tag(EnchantmentTags.CURSE)
						.add(SC_Enchantments.PRIMITIVENESS_CURSE);
			}
		}));
	}
	@Override
	public void buildRegistry(@NonNull RegistrySetBuilder registryBuilder) {
		registryBuilder.add(Registries.ENCHANTMENT, SC_Enchantments::bootstrap);
	}
}
