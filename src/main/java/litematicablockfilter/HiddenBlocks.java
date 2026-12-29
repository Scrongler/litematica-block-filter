package litematicablockfilter;

import java.util.Collection;
import java.util.Set;
import java.util.function.Supplier;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/** The global set of hidden block types. Read by the mesh building worker threads. */
public final class HiddenBlocks
{
	private static final BlockState AIR = Blocks.AIR.defaultBlockState();

	/** Immutable snapshot: replaced on change, never mutated. */
	private static volatile Set<Block> hidden = Set.of();

	/** The thread that is inside an easy place action, or null. A thread only ever looks for itself here. */
	private static Thread easyPlaceThread;

	private HiddenBlocks()
	{
	}

	public static Set<Block> get()
	{
		return hidden;
	}

	public static void set(Collection<Block> blocks)
	{
		hidden = Set.copyOf(blocks);
	}

	/**
	 * @param original the state the mesh builder is about to read, from the schematic or the client world
	 * @param schematic the schematic's state at the same position
	 * @return air if the schematic block at this position is hidden, otherwise the original state
	 */
	public static BlockState filter(BlockState original, BlockState schematic)
	{
		return hidden.contains(schematic.getBlock()) ? AIR : original;
	}

	/** Runs an easy place action, during which this thread reads hidden schematic blocks as air. */
	public static <T> T easyPlace(Supplier<T> action)
	{
		Thread previous = easyPlaceThread;
		easyPlaceThread = Thread.currentThread();

		try
		{
			return action.get();
		}
		finally
		{
			easyPlaceThread = previous;
		}
	}

	/** Called for every read of the schematic world or its chunks, so that easy place skips hidden blocks. */
	public static BlockState filterEasyPlace(BlockState state)
	{
		return easyPlaceThread == Thread.currentThread() ? filter(state, state) : state;
	}
}
