package org.violetmoon.quark.content.building.block;

import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.BeaconBeamBlock;

import org.jetbrains.annotations.NotNull;

import org.violetmoon.zeta.block.IZetaBlock;
import org.violetmoon.zeta.block.ZetaInheritedPaneBlock;

public class StainedInheritedPaneBlock extends ZetaInheritedPaneBlock implements BeaconBeamBlock {

	private final DyeColor color;

	public StainedInheritedPaneBlock(IZetaBlock parent, DyeColor color) {
		super(parent);
		this.color = color;
	}

	@NotNull
	@Override
	public DyeColor getColor() {
		return color;
	}
}
