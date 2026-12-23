package org.violetmoon.quark.content.world.module;

import com.google.common.base.Functions;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.FlowerPotBlock;
import net.minecraft.world.level.block.grower.TreeGrower;
import net.minecraft.world.level.levelgen.GenerationStep.Decoration;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.common.Tags;
import org.violetmoon.quark.base.Quark;
import org.violetmoon.quark.base.handler.WoodSetHandler;
import org.violetmoon.quark.base.handler.WoodSetHandler.WoodSet;
import org.violetmoon.quark.base.util.CompostManager;
import org.violetmoon.quark.base.util.QuarkWorldGenWeights;
import org.violetmoon.quark.content.building.module.MorePottedPlantsModule;
import org.violetmoon.quark.content.world.block.BlossomLeavesBlock;
import org.violetmoon.quark.content.world.config.BigStoneClusterConfig;
import org.violetmoon.quark.content.world.config.BlossomTreeConfig;
import org.violetmoon.quark.content.world.gen.BlossomTreeGenerator;
import org.violetmoon.zeta.block.ZetaSaplingBlock;
import org.violetmoon.zeta.config.Config;
import org.violetmoon.zeta.event.bus.LoadEvent;
import org.violetmoon.zeta.event.load.ZCommonSetup;
import org.violetmoon.zeta.event.load.ZGatherHints;
import org.violetmoon.zeta.event.load.ZRegister;
import org.violetmoon.zeta.module.ZetaLoadModule;
import org.violetmoon.zeta.module.ZetaModule;
import org.violetmoon.zeta.world.WorldGenHandler;

import java.util.*;

@ZetaLoadModule(category = "world", description = "(Trumpet Trees)")
public class BlossomTreesModule extends ZetaModule {

	public static final ResourceKey<ConfiguredFeature<?, ?>> BLUE_BLOSSOM_KEY = registerKey("blue_blossom");
	public static final ResourceKey<ConfiguredFeature<?, ?>> LAVENDER_BLOSSOM_KEY = registerKey("lavender_blossom");
	public static final ResourceKey<ConfiguredFeature<?, ?>> ORANGE_BLOSSOM_KEY = registerKey("orange_blossom");
	public static final ResourceKey<ConfiguredFeature<?, ?>> YELLOW_BLOSSOM_KEY = registerKey("yellow_blossom");
	public static final ResourceKey<ConfiguredFeature<?, ?>> RED_BLOSSOM_KEY = registerKey("red_blossom");

	@Config
	public BlossomTreeConfig blue = new BlossomTreeConfig(200, Tags.Biomes.IS_SNOWY);
	@Config
	public BlossomTreeConfig lavender = new BlossomTreeConfig(100, Tags.Biomes.IS_SWAMP);
	@Config
	public BlossomTreeConfig orange = new BlossomTreeConfig(100, BiomeTags.IS_SAVANNA);
	@Config
	public BlossomTreeConfig yellow = new BlossomTreeConfig(200, Tags.Biomes.IS_PLAINS);
	@Config
	public BlossomTreeConfig red = new BlossomTreeConfig(30, BiomeTags.IS_BADLANDS);

	@Config
	public static boolean dropLeafParticles = true;

	@Config(description = "If true, generate hints for JEI based on the config that shows all possible biomes. These may not be 100% accurate if you have unusual configs")
	public static boolean generateHints = true;

	public static WoodSet woodSet;

	public static final List<BlossomTree> blossomTrees = new ArrayList<>(5);

	public static Map<Block, BlossomTreeConfig> hintsToMake = new HashMap<>();

	public static class BlossomTree {
		public String name;
		public BlossomTreeConfig quarkConfig;

		public BlossomLeavesBlock leaves;

		public ResourceKey<ConfiguredFeature<?, ?>> configuredFeatureKey;
		public TreeGrower grower;
		public ZetaSaplingBlock sapling;
	}

	@LoadEvent
	public final void register(ZRegister event) {
		woodSet = WoodSetHandler.addWoodSet(event, this, "blossom", MapColor.COLOR_RED, MapColor.COLOR_BROWN, true);

		blossomTrees.add(make(event, "blue_blossom", MapColor.COLOR_LIGHT_BLUE, blue, BLUE_BLOSSOM_KEY));
		blossomTrees.add(make(event, "lavender_blossom", MapColor.COLOR_PINK, lavender, LAVENDER_BLOSSOM_KEY));
		blossomTrees.add(make(event, "orange_blossom", MapColor.TERRACOTTA_ORANGE, orange, ORANGE_BLOSSOM_KEY));
		blossomTrees.add(make(event, "yellow_blossom", MapColor.COLOR_YELLOW, yellow, YELLOW_BLOSSOM_KEY));
		blossomTrees.add(make(event, "red_blossom", MapColor.COLOR_RED, red, RED_BLOSSOM_KEY));

		if(this.isEnabled()){
			for(BlossomTree bt : blossomTrees) {
				hintsToMake.put(bt.sapling, bt.quarkConfig);
			}
		}
	}

	private BlossomTree make(ZRegister event, String regname, MapColor color, BlossomTreeConfig quarkConfig, ResourceKey<ConfiguredFeature<?, ?>> configuredFeatureKey) {
		BlossomTree tree = new BlossomTree();

		tree.name = regname;
		tree.quarkConfig = quarkConfig;
		tree.leaves = new BlossomLeavesBlock(regname, this, color);

		tree.configuredFeatureKey = configuredFeatureKey;
		tree.grower = new TreeGrower(
				regname,
				Optional.empty(),
				Optional.of(configuredFeatureKey),
				Optional.empty()
		);
		tree.sapling = new ZetaSaplingBlock(regname, this, tree.grower);

		FlowerPotBlock saplingPot = event.getVariantRegistry().addFlowerPot(tree.sapling, this.zeta().registry.getRegistryName(tree.sapling, BuiltInRegistries.BLOCK).getPath(), Functions.identity()); //sure
		MorePottedPlantsModule.addJustForDatagen(saplingPot, tree.sapling);

		return tree;
	}

	@LoadEvent
	public void setup(ZCommonSetup e) {
		e.enqueueWork(() -> {
			for(BlossomTree tree : blossomTrees) {
				WorldGenHandler.addGenerator(this, new BlossomTreeGenerator(tree.quarkConfig, tree.configuredFeatureKey), Decoration.TOP_LAYER_MODIFICATION, QuarkWorldGenWeights.BLOSSOM_TREES);



				Quark.ZETA.fuel.addFuel(tree.sapling, 100);
			}
		});
		if(this.isEnabled()) {
			for (BlossomTree tree : blossomTrees) {
				CompostManager.addChance(tree.leaves.asItem(), 0.3F);
				CompostManager.addChance(tree.sapling.asItem(), 0.3F);
			}
		}
	}

	@LoadEvent
	public void addAdditionalHints(ZGatherHints event) {
		if(isEnabled() && generateHints) {
			for (Block block : hintsToMake.keySet()) {
				String s = block.getDescriptionId().replace("block.quark.", "quark.jei.hint.bt_prefix.");
				Component generated = generateComponentFromConfigAndLang(event.getRegistryAccess(), hintsToMake.get(block), s);
				if (generated != null) {
					event.accept(block.asItem(), generated);
				}
			}
		}
	}

	private static ResourceKey<ConfiguredFeature<?, ?>> registerKey(String name) {
		return Quark.asResourceKey(Registries.CONFIGURED_FEATURE, name);
	}

	//copied from BigStoneClusters. ik ik don't repeat yourself but eh
	public static Component generateComponentFromConfigAndLang(RegistryAccess ra, BlossomTreeConfig config, String langKey){
		if(config.rarity > 0) {
			MutableComponent start = Component.empty();

			//start with hint defined by lang keys
			//this only runs on client so its ok to use this here
			if(I18n.exists(langKey)){
				start.append(Component.translatable(langKey));
			}

			start.append(Component.translatable("quark.jei.hint.blossom_trees"));
			List<String> biomeKeys = new ArrayList<>();
			HolderLookup.RegistryLookup<Biome> biomeRegistry = ra.lookupOrThrow(Registries.BIOME);
			//this iterates through ALL BIOMES, perhaps there is a better way to do this.
			biomeRegistry.listElements().forEach(holder -> {
				//Quark.LOG.info("key " + holder.getKey());
				if (config.biomeConfig.canSpawn(holder)) {
					biomeKeys.add("biome" + "." + holder.getKey().location().getNamespace() + "." + holder.getKey().location().getPath());
				}
			});

			for (String s : biomeKeys) {
				start.append(Component.translatable(s).append(Component.literal("\n")));
			}

			return start;
		}
		return null;
	}

}
