package org.violetmoon.quark.content.building.block;

import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.BeaconBeamBlock;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import org.violetmoon.zeta.block.ZetaGlassBlock;
import org.violetmoon.zeta.module.ZetaModule;

public class StainedFramedGlassBlock extends ZetaGlassBlock implements BeaconBeamBlock {

	private final DyeColor color;

	public StainedFramedGlassBlock(DyeColor color, @Nullable ZetaModule module, Properties properties) {
		super(color.getName() + "_framed_glass", module, true, properties);
		this.color = color;
	}

	@NotNull
	@Override
	public DyeColor getColor() {
		return color;
	}
}
