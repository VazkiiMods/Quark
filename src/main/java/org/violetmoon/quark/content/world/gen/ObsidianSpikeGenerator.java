package org.violetmoon.quark.content.world.gen;

import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import org.violetmoon.quark.base.Quark;
import org.violetmoon.quark.content.building.module.CompressedBlocksModule;
import org.violetmoon.quark.content.world.module.NetherObsidianSpikesModule;
import org.violetmoon.zeta.config.type.DimensionConfig;
import org.violetmoon.zeta.util.MiscUtil;
import org.violetmoon.zeta.world.generator.Generator;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.block.entity.SpawnerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;

public class ObsidianSpikeGenerator extends Generator {

	public ObsidianSpikeGenerator(DimensionConfig dimConfig) {
		super(dimConfig);
	}

	@Override
	public void generateChunk(WorldGenRegion world, ChunkGenerator generator, RandomSource rand, BlockPos chunkCorner) {
		int reasonableBottom = Math.max(generator.getSeaLevel() - 10, world.getMinBuildHeight() + 1);

		if(rand.nextFloat() < NetherObsidianSpikesModule.chancePerChunk) {
			for(int i = 0; i < NetherObsidianSpikesModule.triesPerChunk; i++) {
				BlockPos pos = chunkCorner.offset(rand.nextInt(16), generator.getSeaLevel(), rand.nextInt(16));

				while(pos.getY() > reasonableBottom) {
					BlockState state = world.getBlockState(pos);
					if(state.getBlock() == Blocks.LAVA) {
						placeSpikeAt(world, pos, rand);
						break;
					}
					pos = pos.below();
				}
			}
		}
	}

	public static void placeSpikeAt(WorldGenRegion world, BlockPos pos, RandomSource rand) {
		int heightBottom = 3 + rand.nextInt(3);
		int heightMiddle = 2 + rand.nextInt(4);
		int heightTop = 2 + rand.nextInt(3);

		boolean addSpawner = false;
		if(rand.nextFloat() < NetherObsidianSpikesModule.bigSpikeChance) {
			heightBottom += 7;
			heightMiddle += 8;
			heightTop += 4;
			addSpawner = NetherObsidianSpikesModule.bigSpikeSpawners;
		}

		if (!checkIfValidSpot(world, pos, heightBottom, heightMiddle, heightTop)) {
			return;
		}

		createSpikeBottom(world, pos, heightBottom, rand);
		createSpikeMiddle(world, pos, rand, heightMiddle, heightBottom);
		createSpikeTop(world, pos, rand, heightTop, heightBottom + heightMiddle, addSpawner);
	}

	public static boolean checkIfValidSpot(WorldGenRegion world, BlockPos pos, int heightBottom, int heightMiddle, int heightTop) {
		int checkHeight = heightBottom + heightMiddle + heightTop + 2;
		for (int x = 0; x < 5; x++) {
			for (int z = 0; z < 5; z++) {
				for (int y = 0; y < checkHeight; y++) {
					BlockPos checkPos = pos.offset(x - 2, y, z - 2);
					if (!(world.getBlockState(checkPos).canBeReplaced())) {
						return false;
					}
				}
			}
		}

		return true;
	}

	public static void createSpikeTop(WorldGenRegion world, BlockPos pos, RandomSource rand, int heightTop, int topStartHeight, boolean addSpawner) {
		boolean useBlazeLantern = Quark.ZETA.modules.isEnabled(CompressedBlocksModule.class) && CompressedBlocksModule.enableBlazeLantern;
		for (int i = 0; i < heightTop; i++) {
			BlockPos placePos = pos.offset(0, topStartHeight + i, 0);
			world.setBlock(placePos, getObsidian(rand), 0);

			if(addSpawner && i == 0) {
				world.setBlock(placePos, useBlazeLantern ? CompressedBlocksModule.blaze_lantern.defaultBlockState() : Blocks.GLOWSTONE.defaultBlockState(), 0);

				placePos = placePos.below();
				world.setBlock(placePos, Blocks.SPAWNER.defaultBlockState(), 0);

				// passing "null" for the Level parameter to band-aid over a worldgen deadlock that
				// occurs when SpawnerBlockEntity.spawner attempts to send a block update to the client.
				// if the level param is null, everything else works it just doesn't try to sync
				((SpawnerBlockEntity) world.getBlockEntity(placePos)).getSpawner().setEntityId(EntityType.BLAZE, null, rand, pos);

				placePos = placePos.below();
				world.setBlock(placePos, Blocks.CHEST.defaultBlockState(), 0);
				BlockEntity blockEntity = world.getBlockEntity(placePos);
				if (blockEntity instanceof RandomizableContainerBlockEntity container) {
					container.setLootTable(BuiltInLootTables.NETHER_BRIDGE);
				}
			}
		}
	}

	public static void createSpikeMiddle(WorldGenRegion world, BlockPos pos, RandomSource rand, int heightMiddle, int middleStartHeight) {
		for (int i = 0; i < heightMiddle; i++) {
			BlockPos placePos = pos.offset(0, middleStartHeight + i, 0);

			world.setBlock(placePos, getObsidian(rand), 0);
			for (Direction face : MiscUtil.HORIZONTALS) {
				world.setBlock(placePos.relative(face), getObsidian(rand), 0);
			}
		}
	}

	public static void createSpikeBottom(WorldGenRegion world, BlockPos pos, int heightBottom, RandomSource randomSource) {
		int depthInGround = 0;

		// Because we need to check depth, its best to go from the top down.
		for (int y = pos.getY() + heightBottom; y > world.getMinBuildHeight(); y--) {
			boolean foundLava = false;
			for (int x = 0; x < 3; x++) {
				for (int z = 0; z < 3; z++) {
					BlockPos placePos = new BlockPos(pos.getX() + x - 1, y, pos.getZ() + z - 1);
					BlockState state = world.getBlockState(placePos);

					if (!foundLava && (state.canBeReplaced() || world.getBlockState(placePos.below()).canBeReplaced())) {
						foundLava = true;
					}

					// DONT REPLACE THE BEDROCK!!! THAT IS BAD!!!
					if (state.getDestroySpeed(world, placePos) != -1) {
						world.setBlock(placePos, getObsidian(randomSource), 0);
					}
				}
			}

			if (!foundLava) {
				depthInGround++;
			} else {
				depthInGround = 0;
			}

			if (depthInGround >= NetherObsidianSpikesModule.spikeDepth) {
				break;
			}
		}
	}

	public static BlockState getObsidian(RandomSource rand) {
		if (rand.nextFloat() < NetherObsidianSpikesModule.cryingObsidianChance) {
			return Blocks.CRYING_OBSIDIAN.defaultBlockState();
		} else {
			return Blocks.OBSIDIAN.defaultBlockState();
		}
	}

}
