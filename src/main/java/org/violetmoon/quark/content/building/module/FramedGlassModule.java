package org.violetmoon.quark.content.building.module;

import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import org.violetmoon.quark.content.building.block.StainedFramedGlassBlock;
import org.violetmoon.quark.content.building.block.StainedInheritedPaneBlock;
import org.violetmoon.zeta.block.IZetaBlock;
import org.violetmoon.zeta.block.ZetaGlassBlock;
import org.violetmoon.zeta.block.ZetaInheritedPaneBlock;
import org.violetmoon.zeta.event.bus.LoadEvent;
import org.violetmoon.zeta.event.load.ZConfigChanged;
import org.violetmoon.zeta.event.load.ZRegister;
import org.violetmoon.zeta.module.ZetaLoadModule;
import org.violetmoon.zeta.module.ZetaModule;
import org.violetmoon.zeta.registry.CreativeTabManager;
import org.violetmoon.zeta.util.MiscUtil;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@ZetaLoadModule(category = "building")
public class FramedGlassModule extends ZetaModule {

	public static List<Block> glassBlocks = new ArrayList<>();

	public static Map<DyeColor, IZetaBlock> blockMap = new HashMap<>(); //datagen only
	public static Map<DyeColor, IZetaBlock> paneMap = new HashMap<>();

	public static ZetaGlassBlock framed_glass;
	public static ZetaInheritedPaneBlock framed_glass_pane;

    public static List<Block> stainedFramedGlass = new ArrayList<>();
    public static List<Block> stainedFramedGlassPanes = new ArrayList<>();

	public static boolean staticEnabled;

	@LoadEvent
	public final void register(ZRegister event) {
		Block.Properties props = Block.Properties.of()
				.strength(3F, 10F)
				.sound(SoundType.GLASS);

		framed_glass = (ZetaGlassBlock) new ZetaGlassBlock("framed_glass", this, false, props).setCreativeTab(CreativeModeTabs.COLORED_BLOCKS, Blocks.GLASS, false);
		framed_glass_pane = (ZetaInheritedPaneBlock) new ZetaInheritedPaneBlock(framed_glass).setCreativeTab(CreativeModeTabs.COLORED_BLOCKS, Blocks.GLASS_PANE, false);
        glassBlocks.add(framed_glass);
        glassBlocks.add(framed_glass_pane);

        CreativeTabManager.startChain(CreativeModeTabs.BUILDING_BLOCKS, false, false, Blocks.PINK_STAINED_GLASS);
        for(DyeColor dye : MiscUtil.CREATIVE_COLOR_ORDER){
			Block block = new StainedFramedGlassBlock(dye, this, props).setCreativeTab(CreativeModeTabs.COLORED_BLOCKS, Blocks.PINK_STAINED_GLASS, false);
			blockMap.put(dye, (IZetaBlock) block);
			glassBlocks.add((Block) blockMap.get(dye));
            stainedFramedGlass.add(block);
		}
		CreativeTabManager.endChain();

        CreativeTabManager.startChain(CreativeModeTabs.BUILDING_BLOCKS, false, false, Blocks.PINK_STAINED_GLASS_PANE);
        for(DyeColor dye : MiscUtil.CREATIVE_COLOR_ORDER){
			Block block = new StainedInheritedPaneBlock(blockMap.get(dye), dye).setCreativeTab(CreativeModeTabs.COLORED_BLOCKS, Blocks.PINK_STAINED_GLASS_PANE, false);
			paneMap.put(dye, (IZetaBlock) block);
			glassBlocks.add(block);
            stainedFramedGlassPanes.add(block);
		}

		CreativeTabManager.endChain();
	}

	@LoadEvent
	public final void configChanged(ZConfigChanged event) {
		staticEnabled = isEnabled();
	}
}
