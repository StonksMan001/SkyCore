package net.qbaesz13.skycore;

import com.mojang.serialization.Codec;
import net.fabricmc.api.ModInitializer;

import net.minecraft.advancements.predicates.MinMaxBounds;
import net.minecraft.commands.arguments.BooleanArgument;
import net.minecraft.commands.arguments.IntegerArgument;
import net.minecraft.commands.arguments.SerializableArgument;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.TagKey;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.Util;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.JukeboxSong;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.gamerules.*;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.qbaesz13.skycore.registries.SC_EnchantmentTags;
import net.qbaesz13.skycore.registries.SC_Enchantments;
import net.qbaesz13.skycore.registries.SC_ItemTags;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Optional;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.ToIntFunction;
import java.util.function.UnaryOperator;

public class SkyCore implements ModInitializer {
	public static final String MOD_ID = "skycore";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
	public static final ModCore SKYCORE = new ModCore(MOD_ID, "sc");

	@Override
	public void onInitialize() {
		SC_Enchantments.register();
		SC_EnchantmentTags.register();
		SC_ItemTags.register();
	}

	public static class ModCore {
		public final String modId;
		public String prefixId;
		public final String shortPrefixId;
		public final SkyCoreDataFixer dataFixer = new SkyCoreDataFixer();
		public ModCore(String modId, String prefixId, String shortPrefixId) {
			this.modId = modId;
			this.prefixId = prefixId;
			this.shortPrefixId = shortPrefixId;
		}
		public ModCore(String modId, String shortPrefixId) {
			this.modId = modId;
			this.shortPrefixId = shortPrefixId;
		}
		private Identifier id(String id) {
			return Identifier.fromNamespaceAndPath(modId, prefixId != null ? prefixId + "__" + id : id);
		}

		/* <Resource key getters> */
		@SuppressWarnings("unchecked")
		public <T> ResourceKey<T> getResourceKey(T obj) {
			Optional<? extends ResourceKey<?>> key = switch (obj) {
				case Item item -> BuiltInRegistries.ITEM.getResourceKey(item);
				case Block block -> BuiltInRegistries.BLOCK.getResourceKey(block);
				case null, default -> Optional.empty();
			};
			return (ResourceKey<T>) key.orElse(null);
		}
		@SafeVarargs
		@SuppressWarnings("unchecked")
        public final <T> ResourceKey<T>[] getResourceKeys(T... objs) {
			return Arrays.stream(objs)
					.map(this::getResourceKey)
					.toArray(ResourceKey[]::new);
		}
		/* </Resource key getters> */

		/* <ResourceKey creation helper methods> */
		public ResourceKey<Enchantment> createEnchantmentResourceKey(String name) {
			return ResourceKey.create(Registries.ENCHANTMENT, this.id(name));
		}
		public ResourceKey<Level> createLevelResourceKey(String name) {
			return ResourceKey.create(Registries.DIMENSION, this.id(name + ".json"));
		}
		public ResourceKey<JukeboxSong> createJukeBlockSongResourceKey(String name) {
			return ResourceKey.create(Registries.JUKEBOX_SONG, this.id(name));
		}
		public ResourceKey<DimensionType> createDimensionTypeResourceKey(String name) {
			return ResourceKey.create(Registries.DIMENSION_TYPE, this.id(name));
		}
		public ResourceKey<Biome> createBiomeResourceKey(String name) {
			return ResourceKey.create(Registries.BIOME, this.id(name));
		}
		public ResourceKey<Feature> createConfiguredFeatureResourceKey(String name) {
			return ResourceKey.create(Registries.FEATURE, this.id(name));
		}
		public ResourceKey<PlacedFeature> createPlacedFeatureResourceKey(String name) {
			return ResourceKey.create(Registries.PLACED_FEATURE, this.id(name));
		}
		public ResourceKey<PoiType> createPoiTypeResourceKey(String name) {
			return ResourceKey.create(Registries.POINT_OF_INTEREST_TYPE, this.id(name));
		}
		/* </ResourceKey creation helper methods> */

		/* <Core registry helper methods> */
		private Item registerItem(String name, ResourceKey<Item> key, Function<Item.Properties, Item> function, Item.Properties properties) {
			Item item = function.apply(properties.setId(key));
			var registry = BuiltInRegistries.ITEM;
			Identifier parentId = this.id(name);
			if (this.dataFixer.itemWithAlias.containsKey(parentId.toString())) {
				for (String alias : this.dataFixer.itemWithAlias.get(parentId.toString())) {
					registry.addAlias(Identifier.parse(alias), parentId);
				}
			}
			return Registry.register(registry, key, item);
		}
		public Block registerBlock(String name, ResourceKey<Block> key, Function<BlockBehaviour.Properties, Block> function, BlockBehaviour.Properties properties) {
			Block block = function.apply(properties.setId(key));
			var registry = BuiltInRegistries.BLOCK;
			Identifier parentId = this.id(name);
			if (this.dataFixer.blocksWithAlias.containsKey(parentId.toString())) {
				for (String alias : this.dataFixer.blocksWithAlias.get(parentId.toString())) {
					registry.addAlias(Identifier.parse(alias), parentId);
				}
			}
			return Registry.register(registry, key, block);
		}
		public <T> DataComponentType<T> registerComponentType(String name, UnaryOperator<DataComponentType.Builder<T>> componentTypeBuilderOperator) {
			var registry = BuiltInRegistries.DATA_COMPONENT_TYPE;
			Identifier parentId = this.id(name);
			if (this.dataFixer.dataComponentTypesWithAlias.containsKey(parentId.toString())) {
				for (String alias : this.dataFixer.dataComponentTypesWithAlias.get(parentId.toString())) {
					registry.addAlias(Identifier.parse(alias), parentId);
				}
			}
			return Registry.register(registry, this.id(name),
					componentTypeBuilderOperator.apply(DataComponentType.builder()).build());
		}
		public <T extends BlockEntity> BlockEntityType<T> registerBlockEntityType(String name, BlockEntityType<T> type) {
			var registry = BuiltInRegistries.BLOCK_ENTITY_TYPE;
			Identifier parentId = this.id(name);
			if (this.dataFixer.blockEntityTypesWithAlias.containsKey(parentId.toString())) {
				for (String alias : this.dataFixer.blockEntityTypesWithAlias.get(parentId.toString())) {
					registry.addAlias(Identifier.parse(alias), parentId);
				}
			}
			return Registry.register(registry, this.id(name), type);
		}
		/* </Core registry helper methods> */

		/* <Tag creation helper methods> */
		public TagKey<Block> createBlockTag(String name) {
			return TagKey.create(Registries.BLOCK, this.id(name));
		}
		public TagKey<Item> createItemTag(String name) {
			return TagKey.create(Registries.ITEM, this.id(name));
		}
		public TagKey<Enchantment> createEnchantmentTag(String name) {
			return TagKey.create(Registries.ENCHANTMENT, this.id(name));
		}
		/* </Tag creation helper methods> */

		/* <Common registry helper methods> */
		public void registerJukeBlockSong(BootstrapContext<JukeboxSong> registry, ResourceKey<JukeboxSong> key, Holder.Reference<SoundEvent> soundEvent, int lengthInSeconds, int comparatorOutput) {
			registry.register(key, new JukeboxSong(soundEvent, Component.translatable(Util.makeDescriptionId("jukebox_song", key.identifier())), (float)lengthInSeconds, comparatorOutput));
		}
		public Item registerItemThatHasBlock(String name, Block block, Item.Properties properties) {
			return registerItem(name, properties_ -> new BlockItem(block, properties_), properties);
		}
		public Item registerItemThatHasBlock(Block block, Item.Properties properties) {
			return registerItemThatHasBlock(block, BlockItem::new, properties);
		}
		public Item registerItemThatHasBlock(Block block, BiFunction<Block, Item.Properties, Item> function, Item.Properties properties) {
			Identifier blockId = BuiltInRegistries.BLOCK.getKey(block);
			ResourceKey<Item> itemKey = ResourceKey.create(Registries.ITEM, blockId);
			return registerItem(blockId.getPath().split("__")[1], itemKey, itemProperties -> function.apply(block, itemProperties), properties
					.useItemDescriptionPrefix()
					.setId(itemKey));
		}
		public Item registerItem(String name, Function<Item.Properties, Item> function, Item.Properties properties) {
			return registerItem(name, ResourceKey.create(Registries.ITEM, this.id(name)), function, properties);
		}
		public Block registerBlock(String name, Function<BlockBehaviour.Properties, Block> function, BlockBehaviour.Properties properties) {
			return registerBlock(name, ResourceKey.create(Registries.BLOCK, this.id(name)), function, properties);
		}
		public Block registerBlockAndItem(String name, Function<BlockBehaviour.Properties, Block> function, BlockBehaviour.Properties properties) {
			Block block = registerBlock(name, function, properties);
			registerBlockItem(name, block, new Item.Properties());
			return block;
		}
		public Item registerBlockItem(String name, Block block, Item.Properties properties) {
			return registerItem(name, properties_ -> new BlockItem(block, properties_), properties
					.useBlockDescriptionPrefix()
					.setId(ResourceKey.create(Registries.ITEM, this.id(name))));
		}
		public SoundEvent registerSoundEvent(String name) {
			Identifier identifier = this.id(name);
			return Registry.register(BuiltInRegistries.SOUND_EVENT, identifier, SoundEvent.createVariableRangeEvent(identifier));
		}
		public Holder.Reference<SoundEvent> registerSoundEventReference(String name) {
			Identifier identifier = this.id(name);
			return Registry.registerForHolder(BuiltInRegistries.SOUND_EVENT, identifier, SoundEvent.createVariableRangeEvent(identifier));
		}
		/*
        public PoiType registerPoiType(String name, int ticket_count, int search_distance, Block... blocks) {
            return PoiTypes.register(DungeonsReborn.identifierFromNamespaceDungeonsReborn(name), ticket_count, search_distance, blocks);
        }
        */
		public <T extends Entity> EntityType<T> registerEntityType(String name, EntityType<T> type) {
			return Registry.register(BuiltInRegistries.ENTITY_TYPE, this.id(name), type);
		}
		public <T extends AbstractContainerMenu> MenuType<T> registerMenuType(String name, MenuType<T> type) {
			return Registry.register(BuiltInRegistries.MENU, this.id(name), type);
		}
		public CreativeModeTab registerCreativeModeTab(String name, CreativeModeTab creativeModeTab) {
			return Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, this.id(name), creativeModeTab);
		}
		/*
        public <FC extends FeatureConfiguration, F extends Feature<FC>> void registerConfiguredFeature(BootstrapContext<ConfiguredFeature<?, ?>> context, ResourceKey<ConfiguredFeature<?, ?>> key, F feature, FC configuration) {
            context.register(key, new ConfiguredFeature<>(feature, configuration));
        }
        */
		public GameRule<Boolean> registerBooleanGameRule(String name, GameRuleCategory category, boolean defaultValue) {
			return registerGameRule(
					name,
					category,
					GameRuleType.BOOL,
					BooleanArgument.INSTANCE,
					Codec.BOOL,
					defaultValue,
					FeatureFlagSet.of(),
					GameRuleTypeVisitor::visitBoolean,
					(b) -> b ? 1 : 0
			);
		}
		/* </Common registry helper methods> */

		/* <GameRule creation helper methods> */
		public GameRule<Integer> registerCappedIntRule(String name, GameRuleCategory category, int defaultValue, int minValue, int maxValue) {
			return registerIntRule(name, category, defaultValue, MinMaxBounds.Bounds.between(minValue, maxValue), FeatureFlagSet.of());
		}
		public GameRule<Integer> registerIntRule(String name, GameRuleCategory category, int defaultValue, int minValue, int maxValue) {
			return registerIntRule(name, category, defaultValue, MinMaxBounds.Bounds.between(minValue, maxValue), FeatureFlagSet.of());
		}
		public GameRule<Integer> registerIntRule(
				final String name, final GameRuleCategory category, final int defaultValue, final MinMaxBounds.Bounds<Integer> bounds, final FeatureFlagSet requiredFeatures
		) {
			return registerGameRule(
					name,
					category,
					GameRuleType.INT,
					new IntegerArgument(bounds),
					ExtraCodecs.inRange(Codec.INT, bounds.asRange()),
					defaultValue,
					requiredFeatures,
					GameRuleTypeVisitor::visitInteger,
					(i) -> i
			);
		}
		private <T> GameRule<T> registerGameRule(
				final String id,
				final GameRuleCategory category,
				final GameRuleType typeHint,
				final SerializableArgument.ContextFree<T> argumentType,
				final Codec<T> codec,
				final T defaultValue,
				final FeatureFlagSet requiredFeatures,
				final GameRules.VisitorCaller<T> visitorCaller,
				final ToIntFunction<T> commandResultFunction
		) {
			return Registry.register(
					BuiltInRegistries.GAME_RULE, this.shortPrefixId + "__" + id, new GameRule<>(category, typeHint, argumentType, visitorCaller, codec, commandResultFunction, defaultValue, requiredFeatures)
			);
		}
		/* </GameRule creation helper methods> */
		public static class SkyCoreDataFixer {
			public SkyCoreDataFixer() {
			}
			private final HashMap<String, String[]> itemWithAlias = new HashMap<>();
			private final HashMap<String, String[]> blocksWithAlias = new HashMap<>();
			private final HashMap<String, String[]> dataComponentTypesWithAlias = new HashMap<>();
			private final HashMap<String, String[]> blockEntityTypesWithAlias = new HashMap<>();

			public void registerItemNameFix(String parent, String... alias) {
				this.itemWithAlias.put(parent, alias);
			}
			public void registerBlockNameFix(String parent, String... alias) {
				this.blocksWithAlias.put(parent, alias);
			}
			public void registerDataComponentTypeNameFix(String parent, String... alias) {
				this.dataComponentTypesWithAlias.put(parent, alias);
			}
			public void registerBlockEntityTypeNameFix(String parent, String... alias) {
				this.blockEntityTypesWithAlias.put(parent, alias);
			}
			public void registerBlockAndItemNameFix(String parent, String... alias) {
				registerBlockNameFix(parent, alias);
				registerItemNameFix(parent, alias);
			}
		}
	}

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}
}
