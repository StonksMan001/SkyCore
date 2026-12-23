package net.qbaesz13.skycore;

import net.fabricmc.fabric.api.client.datagen.v1.provider.FabricModelProvider;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricBlockLootSubProvider;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricRecipeProvider;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagsProvider;
import net.minecraft.advancements.predicates.StatePropertiesPredicate;
import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.blockstates.MultiVariantGenerator;
import net.minecraft.client.data.models.blockstates.PropertyDispatch;
import net.minecraft.client.data.models.model.ModelTemplates;
import net.minecraft.client.data.models.model.TextureMapping;
import net.minecraft.client.data.models.model.TexturedModel;
import net.minecraft.client.renderer.block.dispatch.Variant;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.BlockFamily;
import net.minecraft.data.loot.packs.VanillaBlockLoot;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.recipes.SimpleCookingRecipeBuilder;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BlockItemTags;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.crafting.CookingBookCategory;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SaplingBlock;
import net.minecraft.world.level.block.SweetBerryBushBlock;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.functions.ApplyBonusCount;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.predicates.MatchBlock;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders;
import org.jetbrains.annotations.Nullable;
import org.jspecify.annotations.NonNull;

import java.util.List;
import java.util.Set;
import java.util.concurrent.CompletableFuture;

public class SkyCoreDataGenAPI {
    public abstract static class SC_BlockTagsProvider extends FabricTagsProvider.BlockTagsProvider implements ResourceKeyUtils {
        public SC_BlockTagsProvider(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registryLookupFuture) {
            super(output, registryLookupFuture);
        }
        public void createStoneSetTags(BlockFamily stoneFamily) {
            addToTagIfPresent(BlockTags.MINEABLE_WITH_PICKAXE, Set.of(
                    getRK(stoneFamily.getBaseBlock()),
                    getRK(stoneFamily.get(BlockFamily.Variant.STAIRS)),
                    getRK(stoneFamily.get(BlockFamily.Variant.SLAB))
            ));
            addToTagIfPresent(BlockTags.STAIRS, getRK(stoneFamily.get(BlockFamily.Variant.STAIRS)));
            addToTagIfPresent(BlockTags.SLABS, getRK(stoneFamily.get(BlockFamily.Variant.SLAB)));
            addToTagIfPresent(BlockTags.WALLS, getRK(stoneFamily.get(BlockFamily.Variant.WALL)));
        }
        public void createWoodSetTags(@NonNull TagKey<Block> tagForLogs, @Nullable Block wood, @Nullable Block strippedWood, @Nullable Block shelf,
                                      @Nullable SaplingBlock sapling, @NonNull BlockFamily woodFamily, boolean isLogNatural) {
            builder(tagForLogs).add(getRKs(woodFamily.get(BlockFamily.Variant.LOG), wood, woodFamily.get(BlockFamily.Variant.STRIPPED_LOG), strippedWood));
            builder(BlockItemTags.LOGS_THAT_BURN.block()).addTag(tagForLogs);

            addToTagIfPresent(BlockTags.PLANKS, getRK(woodFamily.getBaseBlock()));
            addToTagIfPresent(BlockTags.WOODEN_STAIRS, getRK(woodFamily.get(BlockFamily.Variant.STAIRS)));
            addToTagIfPresent(BlockTags.WOODEN_SLABS, getRK(woodFamily.get(BlockFamily.Variant.SLAB)));
            addToTagIfPresent(BlockTags.WOODEN_FENCES, getRK(woodFamily.get(BlockFamily.Variant.FENCE)));
            addToTagIfPresent(BlockTags.FENCE_GATES, getRK(woodFamily.get(BlockFamily.Variant.FENCE_GATE)));
            addToTagIfPresent(BlockTags.WOODEN_DOORS, getRK(woodFamily.get(BlockFamily.Variant.DOOR)));
            addToTagIfPresent(BlockTags.WOODEN_TRAPDOORS, getRK(woodFamily.get(BlockFamily.Variant.TRAPDOOR)));
            addToTagIfPresent(BlockTags.WOODEN_PRESSURE_PLATES, getRK(woodFamily.get(BlockFamily.Variant.PRESSURE_PLATE)));
            addToTagIfPresent(BlockTags.WOODEN_BUTTONS, getRK(woodFamily.get(BlockFamily.Variant.BUTTON)));
            addToTagIfPresent(BlockTags.STANDING_SIGNS, getRK(woodFamily.get(BlockFamily.Variant.SIGN)));
            addToTagIfPresent(BlockTags.WALL_SIGNS, getRK(woodFamily.get(BlockFamily.Variant.WALL_SIGN)));
            addToTagIfPresent(BlockTags.CEILING_HANGING_SIGNS, getRK(woodFamily.get(BlockFamily.Variant.HANGING_SIGN)));
            addToTagIfPresent(BlockTags.WALL_HANGING_SIGNS, getRK(woodFamily.get(BlockFamily.Variant.WALL_HANGING_SIGN)));

            addToTagIfPresent(BlockTags.WOODEN_SHELVES, getRK(shelf));
            addToTagIfPresent(BlockTags.SAPLINGS, getRK(sapling));

            if (isLogNatural) builder(BlockTags.OVERWORLD_NATURAL_LOGS).add(getRK(woodFamily.get(BlockFamily.Variant.LOG)));
        }
        public void createGrassTags(Block grass) {
            builder(BlockTags.REPLACEABLE_BY_TREES).add(getRK(grass));
            builder(BlockTags.REPLACEABLE_BY_MUSHROOMS).add(getRK(grass));
            builder(BlockTags.WASHED_AWAY_BY_FLUIDS).add(getRK(grass));
        }
        public void createMushroomTags(Block mushroom) {
            builder(BlockTags.ENDERMAN_HOLDABLE).add(getRK(mushroom));
            builder(BlockTags.WALL_POST_OVERRIDE).add(getRK(mushroom));
            builder(BlockTags.REPLACEABLE_BY_MUSHROOMS).add(getRK(mushroom));
            builder(BlockTags.WASHED_AWAY_BY_FLUIDS).add(getRK(mushroom));
        }
        public void createMushroomBlockTags(Block mushroomBlock) {
            builder(BlockTags.MINEABLE_WITH_AXE).add(getRK(mushroomBlock));
            builder(BlockTags.REPLACEABLE_BY_MUSHROOMS).add(getRK(mushroomBlock));
            builder(BlockTags.REPLACEABLE_BY_MUSHROOMS).add(getRK(mushroomBlock));
        }
        public void createSheepEdibleGrassTags(Block grass) {
            builder(BlockTags.EDIBLE_FOR_SHEEP).add(getRK(grass));
            createGrassTags(grass);
        }
        public void createVanillaMossTags(Block moss, Block carpet) {
            builder(BlockTags.SUPPORTS_SMALL_DRIPLEAF).add(getRK(moss));
            builder(BlockTags.SUPPORTS_BIG_DRIPLEAF).add(getRK(moss));
            builder(BlockTags.SNIFFER_EGG_HATCH_BOOST).add(getRK(moss));
            builder(BlockTags.MANGROVE_LOGS_CAN_GROW_THROUGH).add(getRK(carpet));
            builder(BlockTags.MANGROVE_ROOTS_CAN_GROW_THROUGH).add(getRK(carpet));
            createDefaultMossTags(moss, carpet);
        }
        public void createDefaultMossTags(Block moss, Block carpet) {
            builder(BlockTags.MOSS_BLOCKS).add(getRK(moss));
            builder(BlockTags.DIRT).add(getRK(moss));

            builder(BlockTags.MINEABLE_WITH_HOE).add(getRK(moss));
            builder(BlockTags.BLOCKS_MOTION_NO_LEAVES).add(getRK(moss));
            builder(BlockTags.COMBINATION_STEP_SOUND_BLOCKS).add(getRK(carpet));
            builder(BlockTags.MINEABLE_WITH_HOE).add(getRK(carpet));
            builder(BlockTags.REPLACEABLE_BY_TREES).add(getRK(carpet));
            builder(BlockTags.REPLACEABLE_BY_MUSHROOMS).add(getRK(carpet));
            builder(BlockTags.WASHED_AWAY_BY_FLUIDS).add(getRK(carpet));
        }
        public void createBerryBushTags(Block moss, boolean hanging) {
            builder(BlockTags.BEE_GROWABLES).add(getRK(moss));
            builder(BlockTags.WASHED_AWAY_BY_FLUIDS).add(getRK(moss));
            if (hanging) {
                builder(BlockTags.CLIMBABLE).add(getRK(moss));
            } else {
                builder(BlockTags.FALL_DAMAGE_RESETTING).add(getRK(moss));
                builder(BlockTags.HAPPY_GHAST_AVOIDS).add(getRK(moss));
                builder(BlockTags.FOX_IMMUNE_TO).add(getRK(moss));
                builder(BlockTags.DANGEROUS_FOR_TELEPORTATION).add(getRK(moss));
                builder(BlockTags.PATHFINDING_DAMAGING).add(getRK(moss));
            }
        }
        public void createDefaultCropTags(Block crop) {
            builder(BlockTags.CROPS).add(getRK(crop));
            builder(BlockTags.MAINTAINS_FARMLAND).add(getRK(crop));
            builder(BlockTags.WASHED_AWAY_BY_FLUIDS).add(getRK(crop));
        }

        public void addToTagIfPresent(TagKey<Block> tag, @Nullable ResourceKey<Block> blockResourceKey) {
            if (blockResourceKey != null) builder(tag).add(blockResourceKey);
        }
        public void addToTagIfPresent(TagKey<Block> tag, Set<@Nullable ResourceKey<Block>> resourceKeySet) {
            for (ResourceKey<Block> blockResourceKey : resourceKeySet) addToTagIfPresent(tag, blockResourceKey);
        }
    }
    public abstract static class SC_ItemTagsProvider extends FabricTagsProvider.ItemTagsProvider implements ResourceKeyUtils {
        public SC_ItemTagsProvider(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registryLookupFuture) {
            super(output, registryLookupFuture);
        }
        public void createStoneSetTags(BlockFamily stoneFamily) {
            addToTagIfPresent(BlockItemTags.STAIRS.item(), getRK(stoneFamily.get(BlockFamily.Variant.STAIRS).asItem()));
            addToTagIfPresent(BlockItemTags.SLABS.item(), getRK(stoneFamily.get(BlockFamily.Variant.SLAB).asItem()));
            addToTagIfPresent(ItemTags.WALLS, getRK(stoneFamily.get(BlockFamily.Variant.WALL).asItem()));
        }
        public void createWoodSetTags(@NonNull TagKey<Item> tagForLogs, @Nullable ItemLike wood, @Nullable ItemLike strippedWood, @Nullable ItemLike shelf,
                                      @Nullable ItemLike sapling, @NonNull BlockFamily woodFamily, boolean usableAsFuel) {
            Item woodItem = wood != null ? wood.asItem() : null;
            Item strippedWoodItem = strippedWood != null ? strippedWood.asItem() : null;
            Item shelfItem = shelf != null ? shelf.asItem() : null;
            Item saplingItem = sapling != null ? sapling.asItem() : null;

            builder(tagForLogs).add(getRKs(
                    woodFamily.get(BlockFamily.Variant.LOG).asItem(),
                    woodItem,
                    woodFamily.get(BlockFamily.Variant.STRIPPED_LOG).asItem(),
                    strippedWoodItem
            ));
            if (usableAsFuel) builder(ItemTags.LOGS_THAT_BURN).addTag(tagForLogs);

            addToTagIfPresent(ItemTags.PLANKS, getRK(woodFamily.getBaseBlock().asItem()));
            addToTagIfPresent(ItemTags.WOODEN_STAIRS, getRK(woodFamily.get(BlockFamily.Variant.STAIRS).asItem()));
            addToTagIfPresent(ItemTags.WOODEN_SLABS, getRK(woodFamily.get(BlockFamily.Variant.SLAB).asItem()));
            addToTagIfPresent(ItemTags.WOODEN_FENCES, getRK(woodFamily.get(BlockFamily.Variant.FENCE).asItem()));
            addToTagIfPresent(ItemTags.FENCE_GATES, getRK(woodFamily.get(BlockFamily.Variant.FENCE_GATE).asItem()));
            addToTagIfPresent(ItemTags.WOODEN_DOORS, getRK(woodFamily.get(BlockFamily.Variant.DOOR).asItem()));
            addToTagIfPresent(ItemTags.WOODEN_TRAPDOORS, getRK(woodFamily.get(BlockFamily.Variant.TRAPDOOR).asItem()));
            addToTagIfPresent(ItemTags.WOODEN_PRESSURE_PLATES, getRK(woodFamily.get(BlockFamily.Variant.PRESSURE_PLATE).asItem()));
            addToTagIfPresent(ItemTags.WOODEN_BUTTONS, getRK(woodFamily.get(BlockFamily.Variant.BUTTON).asItem()));
            addToTagIfPresent(ItemTags.SIGNS, getRK(woodFamily.get(BlockFamily.Variant.SIGN).asItem()));

            addToTagIfPresent(ItemTags.WOODEN_SHELVES, getRK(shelfItem));
            addToTagIfPresent(ItemTags.SAPLINGS, getRK(saplingItem));
        }
        public void addToTagIfPresent(TagKey<Item> tag, @Nullable ResourceKey<Item> itemResourceKey) {
            if (itemResourceKey != null) builder(tag).add(itemResourceKey);
        }
        public void addToTagIfPresent(TagKey<Item> tag, Set<@Nullable ResourceKey<Item>> resourceKeySet) {
            for (ResourceKey<Item> itemResourceKey : resourceKeySet) addToTagIfPresent(tag, itemResourceKey);
        }
    }
    public abstract static class SC_BlockLootSubProvider extends FabricBlockLootSubProvider {
        public SC_BlockLootSubProvider(FabricPackOutput packOutput, CompletableFuture<HolderLookup.Provider> registriesFuture) {
            super(packOutput, registriesFuture);
        }
        /**
         * Based on {@link VanillaBlockLoot#generate}
         */
        public void addBerryBushDrops(Block berryBush, Item drop) {
            this.add(
                    berryBush,
                    block -> this.applyExplosionDecay(
                            block,
                            LootTable.lootTable()
                                    .withPool(
                                            LootPool.lootPool()
                                                    .when(
                                                            MatchBlock.blockMatches(this.blocks, berryBush, StatePropertiesPredicate.Builder.properties().hasProperty(SweetBerryBushBlock.AGE, 3))
                                                    )
                                                    .add(LootItem.lootTableItem(drop))
                                                    .apply(SetItemCountFunction.setCount(ContextIntProviders.between(2, 3)))
                                                    .apply(ApplyBonusCount.addUniformBonusCount(this.enchantments.getOrThrow(Enchantments.FORTUNE)))
                                    )
                                    .withPool(
                                            LootPool.lootPool()
                                                    .when(
                                                            MatchBlock.blockMatches(this.blocks, berryBush, StatePropertiesPredicate.Builder.properties().hasProperty(SweetBerryBushBlock.AGE, 2))
                                                    )
                                                    .add(LootItem.lootTableItem(drop))
                                                    .apply(SetItemCountFunction.setCount(ContextIntProviders.between(1, 2)))
                                                    .apply(ApplyBonusCount.addUniformBonusCount(this.enchantments.getOrThrow(Enchantments.FORTUNE)))
                                    )
                    )
            );
        }
    }
    public abstract static class SC_ModelProvider extends FabricModelProvider {
        public SC_ModelProvider(FabricPackOutput output) {
            super(output);
        }
        public void registerRotatedWoolAndCarpet(BlockModelGenerators bmg, Block wool, Block carpet) {
            bmg.createColoredBlockWithRandomRotations(TexturedModel.CUBE, List.of(wool));
            Variant variant = BlockModelGenerators.plainModel(TexturedModel.CARPET.get(wool).create(carpet, bmg.modelOutput));
            bmg.blockStateOutput.accept(MultiVariantGenerator.dispatch(carpet, BlockModelGenerators.createRotatedVariants(variant)));
        }
        public void registerBlockWith2Variants(BlockModelGenerators bmg, Block block) {
            Identifier identifier1 = bmg.createSuffixedVariant(block, "1", ModelTemplates.CUBE_ALL, TextureMapping::cube);
            Identifier identifier2 = bmg.createSuffixedVariant(block, "2", ModelTemplates.CUBE_ALL, TextureMapping::cube);
            bmg.blockStateOutput.accept(MultiVariantGenerator.dispatch(block, BlockModelGenerators.variants(
                    new Variant(identifier1),
                    new Variant(identifier2)
            )));
            bmg.registerSimpleItemModel(block, identifier1);
        }
        public void registerBerryBushBlock(BlockModelGenerators bmg, Block berryBushBlock) {
            bmg.blockStateOutput
                    .accept(
                            MultiVariantGenerator.dispatch(berryBushBlock)
                                    .with(
                                            PropertyDispatch.initial(BlockStateProperties.AGE_3)
                                                    .generate(age -> BlockModelGenerators.plainVariant(
                                                            bmg.createSuffixedVariant(berryBushBlock, "_stage" + age,
                                                                    ModelTemplates.CROSS, TextureMapping::cross)))
                                    )
                    );
        }
        public void createStoneSetModels(BlockModelGenerators bmg, BlockFamily stoneFamily) {
            BlockModelGenerators.BlockFamilyProvider texturePool = bmg.family(stoneFamily.getBaseBlock());
            texturePool.generateFor(stoneFamily);
        }
        public void createWoodSetModels(BlockModelGenerators bmg, @Nullable Block log, @Nullable Block wood,
                                        @Nullable Block strippedLog, @Nullable Block strippedWood, @Nullable Block shelf, BlockFamily woodFamily) {
            if (log != null && wood != null) bmg.woodProvider(log).log(log).wood(wood);
            if (strippedLog != null && strippedWood != null) bmg.woodProvider(strippedLog).log(strippedLog).wood(strippedWood);
            if (shelf != null) bmg.createShelf(shelf, strippedLog != null ? strippedLog : woodFamily.getBaseBlock());
            BlockModelGenerators.BlockFamilyProvider texturePool = bmg.family(woodFamily.getBaseBlock());
            texturePool.generateFor(woodFamily);
        }
    }
    public abstract static class SC_RecipeProvider extends FabricRecipeProvider {
        public SC_RecipeProvider(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registriesFuture) {
            super(output, registriesFuture);
        }
        public void offerMossyVariantRecipes(RecipeProvider recipeProvider, RecipeOutput output, Block mossyBlock, Block baseBlock) {
            recipeProvider.shapeless(RecipeCategory.BUILDING_BLOCKS, Blocks.MOSSY_COBBLESTONE)
                    .requires(baseBlock)
                    .requires(Blocks.VINE)
                    .unlockedBy("has_vine", recipeProvider.has(Blocks.VINE))
                    .save(output, RecipeProvider.getConversionRecipeName(mossyBlock, Blocks.VINE));

            recipeProvider.shapeless(RecipeCategory.BUILDING_BLOCKS, mossyBlock)
                    .requires(baseBlock)
                    .requires(Blocks.MOSS_BLOCK)
                    .unlockedBy("has_moss_block", recipeProvider.has(Blocks.MOSS_BLOCK))
                    .save(output, RecipeProvider.getConversionRecipeName(mossyBlock, Blocks.MOSS_BLOCK));
        }
        public void offerCookingRecipes(RecipeProvider recipeProvider, RecipeOutput output, ItemLike rawItem, ItemLike result,
                                           float experience, int cookingTime, int smokingTime) {
            SimpleCookingRecipeBuilder.smelting(Ingredient.of(rawItem), RecipeCategory.FOOD, CookingBookCategory.FOOD, result, experience, cookingTime)
                    .unlockedBy(RecipeProvider.getHasName(rawItem), recipeProvider.has(rawItem))
                    .save(output);
            SimpleCookingRecipeBuilder.smoking(Ingredient.of(rawItem), RecipeCategory.FOOD, result, experience, smokingTime)
                    .unlockedBy(RecipeProvider.getHasName(rawItem), recipeProvider.has(rawItem))
                    .save(output, RecipeProvider.getItemName(result) + "_from_smoking");
        }
        public void offerCookingRecipes(RecipeProvider recipeProvider, RecipeOutput output, ItemLike rawItem, ItemLike result,
                                           float experience, int cookingTime, int smokingTime, int campfireCookingTime) {
            offerCookingRecipes(recipeProvider, output, rawItem, result, experience, cookingTime, smokingTime);
            SimpleCookingRecipeBuilder.campfireCooking(Ingredient.of(rawItem), RecipeCategory.FOOD, result, experience, campfireCookingTime)
                    .unlockedBy(RecipeProvider.getHasName(rawItem), recipeProvider.has(rawItem))
                    .save(output, RecipeProvider.getItemName(result) + "_from_campfire_cooking");
        }
    }
}
