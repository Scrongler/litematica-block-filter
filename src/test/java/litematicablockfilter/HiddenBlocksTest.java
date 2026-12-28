package litematicablockfilter;

import java.util.List;
import java.util.concurrent.CompletableFuture;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class HiddenBlocksTest
{
	private static BlockState stone;
	private static BlockState dirt;

	@BeforeAll
	static void bootstrap()
	{
		SharedConstants.tryDetectVersion();
		Bootstrap.bootStrap();
		stone = Blocks.STONE.defaultBlockState();
		dirt = Blocks.DIRT.defaultBlockState();
	}

	@AfterEach
	void reset()
	{
		HiddenBlocks.set(List.of());
	}

	@Test
	void emptySetChangesNothing()
	{
		assertSame(stone, HiddenBlocks.filter(stone, stone));
		assertSame(dirt, HiddenBlocks.filter(dirt, stone));
	}

	@Test
	void hiddenInSchematicView()
	{
		HiddenBlocks.set(List.of(Blocks.STONE));

		assertTrue(HiddenBlocks.filter(stone, stone).isAir());
		assertSame(dirt, HiddenBlocks.filter(dirt, dirt));
	}

	@Test
	void hiddenInClientView()
	{
		HiddenBlocks.set(List.of(Blocks.STONE));

		// Decided by the schematic block at the position, not by the block in the client world
		assertTrue(HiddenBlocks.filter(stone, stone).isAir());
		assertTrue(HiddenBlocks.filter(dirt, stone).isAir());
		assertSame(stone, HiddenBlocks.filter(stone, dirt));
	}

	@Test
	void hiddenFromEasyPlaceOnly()
	{
		HiddenBlocks.set(List.of(Blocks.STONE));

		assertSame(stone, HiddenBlocks.filterEasyPlace(stone));
		assertTrue(HiddenBlocks.easyPlace(() -> HiddenBlocks.filterEasyPlace(stone)).isAir());
		assertSame(dirt, HiddenBlocks.easyPlace(() -> HiddenBlocks.filterEasyPlace(dirt)));
		// Other threads (verifier, mesh builders) are not affected, and it ends with the action
		assertSame(stone, HiddenBlocks.easyPlace(() -> CompletableFuture.supplyAsync(() -> HiddenBlocks.filterEasyPlace(stone)).join()));
		assertSame(stone, HiddenBlocks.filterEasyPlace(stone));
	}
}