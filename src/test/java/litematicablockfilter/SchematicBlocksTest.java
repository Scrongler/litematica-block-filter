package litematicablockfilter;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import net.minecraft.SharedConstants;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;

import fi.dy.masa.litematica.schematic.container.LitematicaBlockStateContainer;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

class SchematicBlocksTest
{
	@BeforeAll
	static void bootstrap()
	{
		SharedConstants.tryDetectVersion();
		Bootstrap.bootStrap();
	}

	private static LitematicaBlockStateContainer region(BlockState... states)
	{
		LitematicaBlockStateContainer region = new LitematicaBlockStateContainer(states.length, 1, 1);

		for (int x = 0; x < states.length; ++x)
		{
			region.set(x, 0, 0, states[x]);
		}

		return region;
	}

	private static Map<Block, Long> count(LitematicaBlockStateContainer region)
	{
		Map<Block, Long> counts = new HashMap<>();
		SchematicBlocks.count(region, counts);
		return counts;
	}

	@Test
	void replacesIntoABlockThatIsAlreadyThereAndUndoes()
	{
		BlockState stone = Blocks.STONE.defaultBlockState();
		BlockState deepslate = Blocks.DEEPSLATE.defaultBlockState();
		LitematicaBlockStateContainer region = region(stone, deepslate, Blocks.AIR.defaultBlockState(), stone);
		long[] ids = region.getBackingLongArray().clone();
		int paletteSize = region.getPalette().getPaletteSize();

		List<BlockState> before = SchematicBlocks.replace(region, Blocks.STONE, Blocks.DEEPSLATE);

		assertEquals(Map.of(Blocks.DEEPSLATE, 3L), count(region));
		assertSame(deepslate, region.get(0, 0, 0));
		assertEquals(paletteSize, region.getPalette().getPaletteSize());
		assertArrayEquals(ids, region.getBackingLongArray());

		// Later edits, such as in rebuild mode, still work with the doubled palette entry
		region.set(2, 0, 0, deepslate);
		region.set(3, 0, 0, stone);
		assertEquals(Map.of(Blocks.DEEPSLATE, 3L, Blocks.STONE, 1L), count(region));

		region = region(stone, deepslate);
		before = SchematicBlocks.replace(region, Blocks.STONE, Blocks.DEEPSLATE);
		region.getPalette().setMapping(before);
		assertSame(stone, region.get(0, 0, 0));
		assertSame(deepslate, region.get(1, 0, 0));
	}

	@Test
	void keepsSharedProperties()
	{
		BlockState oak = Blocks.OAK_STAIRS.defaultBlockState().setValue(StairBlock.FACING, Direction.WEST);
		LitematicaBlockStateContainer region = region(oak);
		SchematicBlocks.replace(region, Blocks.OAK_STAIRS, Blocks.STONE_STAIRS);
		assertSame(Blocks.STONE_STAIRS.defaultBlockState().setValue(StairBlock.FACING, Direction.WEST), region.get(0, 0, 0));
	}

	@Test
	void missingBlockChangesNothing()
	{
		assertNull(SchematicBlocks.replace(region(Blocks.DIRT.defaultBlockState()), Blocks.STONE, Blocks.DEEPSLATE));
	}

	/** More than 16 states use a different palette class. */
	@Test
	void largePalette()
	{
		BlockState[] states = BuiltInRegistries.BLOCK.stream().map(Block::defaultBlockState).filter(state -> state.isAir() == false).limit(120).toArray(BlockState[]::new);
		LitematicaBlockStateContainer region = new LitematicaBlockStateContainer(new Vec3i(states.length, 1, 1), 8, null);

		for (int x = 0; x < states.length; ++x)
		{
			region.set(x, 0, 0, states[x]);
		}

		List<BlockState> before = SchematicBlocks.replace(region, states[5].getBlock(), states[50].getBlock());

		for (int x = 0; x < states.length; ++x)
		{
			assertSame(x == 5 ? states[50] : states[x], region.get(x, 0, 0), "position " + x);
		}

		region.getPalette().setMapping(before);
		assertSame(states[5], region.get(5, 0, 0));
	}
}
